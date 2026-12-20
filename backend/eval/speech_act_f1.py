import argparse
import collections
import concurrent.futures
import csv
import hashlib
import json
import math
import os
import random
import re
import sys
import textwrap
import time
import urllib.error
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
DEFAULT_TAGGER = HERE.parent / "src/main/java/com/didimdol/domain/speechact/ai/ClaudeSpeechActTagger.java"

DATA_FILES = {
    "kmi": (
        "kmi/kmi.json",
        "https://raw.githubusercontent.com/hjkim811/KMI/1134c981658ae45b85ab5217d0979965d0f22904/kmi.json",
    ),
    "annomi": (
        "annomi/AnnoMI-full.csv",
        "https://raw.githubusercontent.com/uccollab/AnnoMI/42936645ec3857a9c84ab296a36a3c34b779ef49/AnnoMI-full.csv",
    ),
}

ALL_TYPES = [
    "OPEN_QUESTION",
    "CLOSED_QUESTION",
    "SIMPLE_REFLECTION",
    "COMPLEX_REFLECTION",
    "INFORMATION",
    "AFFIRMATION",
]
VALID_TYPES = set(ALL_TYPES) | {"OTHER"}
DATASET_TYPES = {
    "kmi": ALL_TYPES,
    "annomi": [t for t in ALL_TYPES if t != "AFFIRMATION"],
}
KMI_LABELS = {
    "Open Question": "OPEN_QUESTION",
    "Closed Question": "CLOSED_QUESTION",
    "Simple Reflection": "SIMPLE_REFLECTION",
    "Complex Reflection": "COMPLEX_REFLECTION",
    "Give Information": "INFORMATION",
    "Affirm": "AFFIRMATION",
    "Advise": None,
    "General": None,
}
COMBINED = {
    "REFLECTION (단순+복합)": {"SIMPLE_REFLECTION", "COMPLEX_REFLECTION"},
    "QUESTION (개방+폐쇄)": {"OPEN_QUESTION", "CLOSED_QUESTION"},
}


def read_tagger(path):
    source = Path(path).read_text(encoding="utf-8")
    block = re.search(r'SYSTEM_PROMPT = """\n(.*?)\n[ \t]*""";', source, re.S)
    batch = re.search(r"BATCH_SIZE = (\d+);", source)
    tokens = re.search(r"MAX_TOKENS = (\d+);", source)
    if not (block and batch and tokens):
        sys.exit(f"태깅 코드에서 프롬프트를 읽지 못했습니다: {path}")
    prompt = textwrap.dedent(block.group(1) + "\n")
    return prompt, int(batch.group(1)), int(tokens.group(1))


def ensure_data(name, data_dir):
    relative, url = DATA_FILES[name]
    path = Path(data_dir) / relative
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        print(f"내려받는 중: {url}")
        partial = path.with_suffix(path.suffix + ".part")
        with urllib.request.urlopen(url, timeout=120) as response:
            partial.write_bytes(response.read())
        partial.replace(path)
    return path


def load_kmi(path):
    dialogues = []
    for item in json.loads(Path(path).read_text(encoding="utf-8")):
        utterances = []
        for utterance in item["dialogue"]:
            counselor = utterance["role"] == "Therapist"
            gold = None
            if counselor and utterance.get("label") in KMI_LABELS:
                mapped = KMI_LABELS[utterance["label"]]
                gold = {mapped} if mapped else set()
            utterances.append({"counselor": counselor, "text": utterance["utterance_ko"], "gold": gold})
        dialogues.append({"id": str(item["id"]), "utterances": utterances})
    return dialogues


def row_labels(row):
    labels = set()
    if row["question_exists"] == "True" and row["question_subtype"] in ("open", "closed"):
        labels.add(row["question_subtype"].upper() + "_QUESTION")
    if row["reflection_exists"] == "True" and row["reflection_subtype"] in ("simple", "complex"):
        labels.add(row["reflection_subtype"].upper() + "_REFLECTION")
    if row["therapist_input_exists"] == "True" and row["therapist_input_subtype"] == "information":
        labels.add("INFORMATION")
    return labels


def majority(rows):
    votes = [row_labels(row) for row in rows]
    gold = set()
    for label in set().union(*votes):
        count = sum(label in vote for vote in votes)
        if count * 2 == len(votes):
            return None
        if count * 2 > len(votes):
            gold.add(label)
    return gold


def load_annomi(path):
    grouped = collections.defaultdict(lambda: collections.defaultdict(list))
    with open(path, encoding="utf-8-sig", newline="") as handle:
        for row in csv.DictReader(handle):
            grouped[row["transcript_id"]][int(row["utterance_id"])].append(row)
    dialogues = []
    for transcript_id in sorted(grouped, key=int):
        utterances = []
        for utterance_id in sorted(grouped[transcript_id]):
            rows = grouped[transcript_id][utterance_id]
            counselor = rows[0]["interlocutor"] == "therapist"
            utterances.append({
                "counselor": counselor,
                "text": rows[0]["utterance_text"],
                "gold": majority(rows) if counselor else None,
            })
        dialogues.append({"id": transcript_id, "utterances": utterances})
    return dialogues


def split_dialogues(dialogues, split, seed):
    shuffled = list(dialogues)
    random.Random(seed).shuffle(shuffled)
    cut = math.ceil(len(shuffled) * 0.2)
    return shuffled[:cut] if split == "dev" else shuffled[cut:]


def make_batches(dialogue, batch_size):
    messages = [
        {"id": index + 1, "seq": index, **utterance}
        for index, utterance in enumerate(dialogue["utterances"])
        if utterance["text"].strip()
    ]
    counselors = [m for m in messages if m["counselor"]]
    batches = []
    for start in range(0, len(counselors), batch_size):
        end = min(start + batch_size, len(counselors))
        start_seq = 0 if start == 0 else counselors[start]["seq"]
        end_seq = float("inf") if end == len(counselors) else counselors[end]["seq"]
        context = [m for m in messages if m["seq"] < end_seq]
        batches.append({
            "key": f'{dialogue["id"]}:{start // batch_size}',
            "context": context,
            "counselors": counselors[start:end],
            "clients": [m for m in context if not m["counselor"] and m["seq"] >= start_seq],
        })
    return batches


def select_batches(batches, types, target):
    counts = collections.Counter()
    chosen = []
    remaining = list(batches)
    exhausted = set()
    while True:
        needed = [t for t in types if counts[t] < target and t not in exhausted]
        if not needed:
            return chosen, counts
        goal = min(needed, key=lambda t: counts[t])
        for position, batch in enumerate(remaining):
            if any(m["gold"] and goal in m["gold"] for m in batch["counselors"]):
                chosen.append(remaining.pop(position))
                for message in batch["counselors"]:
                    counts.update(message["gold"] or ())
                break
        else:
            exhausted.add(goal)


def build_request(batch):
    return json.dumps({
        "counselorTargetIds": [m["id"] for m in batch["counselors"]],
        "clientTargetIds": [m["id"] for m in batch["clients"]],
        "transcript": [
            {
                "messageId": m["id"],
                "speaker": "COUNSELOR" if m["counselor"] else "CLIENT",
                "content": m["text"],
            }
            for m in batch["context"]
        ],
    }, ensure_ascii=False, separators=(",", ":"))


def locate(content, text, cursor):
    text = (text or "").strip()
    start = content.find(text, cursor) if text else -1
    if start < 0:
        raise ValueError("원문에서 조각을 찾지 못함")
    return start + len(text)


def parse_response(raw, batch):
    start, end = raw.find("{"), raw.rfind("}")
    if start < 0 or end <= start:
        raise ValueError("JSON 없음")
    data = json.loads(raw[start:end + 1])
    if data.get("messages") is None or data.get("resistances") is None:
        raise ValueError("messages 또는 resistances 없음")
    predictions = {}
    for target in batch["counselors"]:
        segments = [
            segment
            for message in data["messages"]
            if message.get("messageId") == target["id"]
            for segment in (message.get("segments") or [])
        ]
        if not segments:
            raise ValueError("태깅이 빠진 발언 있음")
        cursor = 0
        found = set()
        for segment in segments:
            cursor = locate(target["text"], segment.get("text"), cursor)
            label = (segment.get("type") or "").strip().upper()
            if label not in VALID_TYPES:
                raise ValueError(f"알 수 없는 유형: {label}")
            found.add(label)
        predictions[target["id"]] = found - {"OTHER"}
    for target in batch["clients"]:
        cursor = 0
        for resistance in data["resistances"]:
            if resistance.get("messageId") == target["id"]:
                for text in resistance.get("texts") or []:
                    cursor = locate(target["text"], text, cursor)
    return predictions


def call_api(config, prompt, request, max_tokens):
    body = json.dumps({
        "model": config["model"],
        "max_tokens": max_tokens,
        "system": prompt,
        "messages": [{"role": "user", "content": request}],
        "stream": False,
    }).encode("utf-8")
    for attempt in range(6):
        http = urllib.request.Request(
            config["base_url"].rstrip("/") + "/v1/messages",
            data=body,
            headers={
                "x-api-key": config["api_key"],
                "anthropic-version": "2023-06-01",
                "content-type": "application/json",
                "accept": "application/json",
            },
        )
        try:
            with urllib.request.urlopen(http, timeout=120) as response:
                payload = json.load(response)
            text = "".join(b.get("text") or "" for b in payload.get("content") or [] if b.get("type") == "text")
            return text, payload.get("usage") or {}
        except urllib.error.HTTPError as error:
            detail = error.read().decode("utf-8", "replace")[:500]
            if error.code not in (429, 500, 502, 503, 529) or attempt == 5:
                raise RuntimeError(f"API 오류 {error.code}: {detail}") from None
        except (urllib.error.URLError, TimeoutError) as error:
            if attempt == 5:
                raise RuntimeError(f"API 연결 실패: {error}") from None
        time.sleep(2 ** attempt)


def run_batch(batch, config, prompt, max_tokens, cache_dir):
    request = build_request(batch)
    digest = hashlib.sha256("\n".join([config["model"], prompt, request]).encode("utf-8")).hexdigest()
    cache = cache_dir / f"{digest}.json"
    if cache.exists():
        saved = json.loads(cache.read_text(encoding="utf-8"))
    else:
        saved = {"predictions": None, "errors": [], "usage": collections.Counter()}
        for _ in range(2):
            raw, usage = call_api(config, prompt, request, max_tokens)
            saved["usage"].update({k: v for k, v in usage.items() if k in ("input_tokens", "output_tokens")})
            try:
                found = parse_response(raw, batch)
                saved["predictions"] = {str(k): sorted(v) for k, v in found.items()}
                break
            except (ValueError, KeyError, AttributeError, TypeError) as error:
                saved["errors"].append(str(error))
        cache.write_text(json.dumps(saved, ensure_ascii=False), encoding="utf-8")
    return batch, saved


def prf(tp, fp, fn):
    precision = tp / (tp + fp) if tp + fp else 0.0
    recall = tp / (tp + fn) if tp + fn else 0.0
    f1 = 2 * precision * recall / (precision + recall) if precision + recall else 0.0
    return precision, recall, f1


def score(pairs, groups):
    table = []
    for name, members in groups:
        tp = sum(bool(g & members) and bool(p & members) for g, p in pairs)
        fp = sum(not g & members and bool(p & members) for g, p in pairs)
        fn = sum(bool(g & members) and not p & members for g, p in pairs)
        table.append((name, *prf(tp, fp, fn), tp + fn))
    return table


def markdown(table):
    lines = ["| 유형 | 정밀도 | 재현율 | F1 | 정답 수 |", "|---|---|---|---|---|"]
    lines += [f"| {n} | {p:.2f} | {r:.2f} | {f:.2f} | {s} |" for n, p, r, f, s in table]
    return "\n".join(lines)


def report(name, model, split, results, types, out_dir):
    pairs = []
    errors = []
    failed = 0
    usage = collections.Counter()
    for batch, saved in results:
        usage.update(saved["usage"])
        if saved["predictions"] is None:
            failed += 1
            continue
        for message in batch["counselors"]:
            if message["gold"] is None:
                continue
            gold = message["gold"] & set(types)
            predicted = set(saved["predictions"][str(message["id"])]) & set(types)
            pairs.append((gold, predicted))
            if gold != predicted:
                errors.append({
                    "batch": batch["key"],
                    "text": message["text"],
                    "gold": sorted(gold),
                    "predicted": sorted(predicted),
                })
    per_type = score(pairs, [(t, {t}) for t in types])
    combined = score(pairs, list(COMBINED.items()))
    macro = sum(row[3] for row in per_type) / len(per_type)
    text = "\n\n".join([
        f"# 발언 태깅 F1: {name.upper()} ({split})",
        f"- 모델: {model}\n- 평가 발언: {len(pairs)}개\n- 호출 묶음: {len(results)}개, 형식 검증 실패: {failed}개"
        f"\n- 토큰: 입력 {usage['input_tokens']}, 출력 {usage['output_tokens']}\n- 유형 평균 F1(macro): {macro:.2f}",
        "## 유형별",
        markdown(per_type),
        "## 합산",
        markdown(combined),
    ]) + "\n"
    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / f"{name}_{split}.md").write_text(text, encoding="utf-8")
    (out_dir / f"{name}_{split}_errors.jsonl").write_text(
        "".join(json.dumps(e, ensure_ascii=False) + "\n" for e in errors), encoding="utf-8")
    print("\n" + text)


def main():
    parser = argparse.ArgumentParser(description="발언 태깅 F1 평가")
    parser.add_argument("--dataset", choices=["kmi", "annomi", "all"], default="all")
    parser.add_argument("--split", choices=["dev", "test"], default="dev", help="dev: 프롬프트 조정용, test: 최종 평가용")
    parser.add_argument("--per-type", type=int, help="유형당 최소 정답 수 (기본 dev 20, test 50)")
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--workers", type=int, default=4)
    parser.add_argument("--dry-run", action="store_true", help="API 호출 없이 표본과 호출 수만 확인")
    parser.add_argument("--tagger", default=str(DEFAULT_TAGGER))
    parser.add_argument("--data", default=str(HERE / "data"))
    parser.add_argument("--out", default=str(HERE / "results"))
    args = parser.parse_args()

    prompt, batch_size, max_tokens = read_tagger(args.tagger)
    target = args.per_type or (20 if args.split == "dev" else 50)
    config = {
        "api_key": os.environ.get("ANTHROPIC_API_KEY", ""),
        "base_url": os.environ.get("ANTHROPIC_BASE_URL") or "https://api.anthropic.com",
        "model": os.environ.get("ANTHROPIC_MODEL", ""),
    }
    if not args.dry_run and not (config["api_key"] and config["model"]):
        sys.exit("환경변수 ANTHROPIC_API_KEY 와 ANTHROPIC_MODEL 을 설정해 주세요.")

    names = ["kmi", "annomi"] if args.dataset == "all" else [args.dataset]
    cache_dir = Path(args.out) / "cache"
    for name in names:
        path = ensure_data(name, args.data)
        dialogues = load_kmi(path) if name == "kmi" else load_annomi(path)
        batches = [b for d in split_dialogues(dialogues, args.split, args.seed) for b in make_batches(d, batch_size)]
        types = DATASET_TYPES[name]
        chosen, counts = select_batches(batches, types, target)
        characters = sum(len(prompt) + len(build_request(b)) for b in chosen)
        print(f"\n[{name}/{args.split}] 호출 {len(chosen)}회, "
              f"발언 {sum(len(b['counselors']) for b in chosen)}개, 입력 약 {characters:,}자")
        print("  " + ", ".join(f"{t} {counts[t]}" for t in types))
        if args.dry_run:
            continue
        cache_dir.mkdir(parents=True, exist_ok=True)
        results = []
        with concurrent.futures.ThreadPoolExecutor(max_workers=args.workers) as pool:
            futures = [pool.submit(run_batch, b, config, prompt, max_tokens, cache_dir) for b in chosen]
            try:
                for done in concurrent.futures.as_completed(futures):
                    results.append(done.result())
                    print(f"\r  진행 {len(results)}/{len(chosen)}", end="", flush=True)
            except RuntimeError as error:
                for future in futures:
                    future.cancel()
                sys.exit(f"\n{error}")
        results.sort(key=lambda item: item[0]["key"])
        report(name, config["model"], args.split, results, types, Path(args.out))


if __name__ == "__main__":
    main()
