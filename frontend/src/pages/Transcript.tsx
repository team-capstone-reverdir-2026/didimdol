import { useState, useEffect, useRef, useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { AnimatePresence, motion } from 'framer-motion';
import { ArrowLeftIcon, HighlighterIcon, NotebookPenIcon } from 'lucide-react';
import { viewSession, viewMemo } from '../api/counsel';
import { viewTranscript, addHighlight, deleteHighlight } from '../api/transcript';
import type { ViewTranscriptResponse } from '../api/transcript';
import { Modal } from '../components/Modal';

type TranscriptData = ViewTranscriptResponse['data'];
type Message = TranscriptData['messages'][number];
type HighlightItem = Message['highlights'][number];
type MessageHighlights = Record<number, HighlightItem[]>;

type PickerState =
  | { type: 'add'; messageId: number; startIndex: number; endIndex: number; x: number; y: number }
  | { type: 'delete'; highlightId: number; messageId: number; x: number; y: number }
  | null;

const highlightClass: Record<string, string> = {
  YELLOW: 'bg-marker-yellow',
  BLUE: 'bg-marker-blue',
  RED: 'bg-marker-red',
};

const cueLabelMap: Record<string, string> = {
  SILENCE: '침묵',
  CRYING: '울음',
  LAUGHING: '웃음',
  RESISTANCE: '저항',
};

const guide = [
  { key: 'YELLOW', label: '노랑', desc: '아쉬웠던 발언', swatch: '#FFD666' },
  { key: 'BLUE', label: '파랑', desc: '역전이 등 상담자의 감정이 불필요하게 드러난 경우', swatch: '#6FA8FF' },
  { key: 'RED', label: '빨강', desc: 'AI가 감지한 저항 발화 (자동 표시)', swatch: '#FF6E8A' },
];

function formatTime(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

function formatDuration(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return s > 0 ? `${m}분 ${s}초` : `${m}분`;
}

function getCharOffset(container: Node, targetNode: Node, offset: number): number {
  if (container === targetNode) return offset;
  let total = 0;
  for (const child of Array.from(container.childNodes)) {
    if (child === targetNode) return total + offset;
    if (child.contains(targetNode)) return total + getCharOffset(child, targetNode, offset);
    total += child.textContent?.length ?? 0;
  }
  return total + offset;
}

function HighlightedText({
  content,
  highlights,
  onHighlightClick,
  messageId,
}: {
  content: string;
  highlights: HighlightItem[];
  onHighlightClick?: (highlightId: number, messageId: number, x: number, y: number) => void;
  messageId: number;
}) {
  if (highlights.length === 0) return <>{content}</>;

  const priority: Record<string, number> = { YELLOW: 0, BLUE: 1, RED: 2 };
  const sorted = [...highlights].sort((a, b) => (priority[a.color] ?? 0) - (priority[b.color] ?? 0));

  type CharInfo = { color: string; highlightId: number } | null;
  const chars: CharInfo[] = Array.from({ length: content.length }, () => null);
  for (const h of sorted) {
    for (let i = h.startIndex; i < Math.min(h.endIndex, content.length); i++) {
      chars[i] = { color: h.color, highlightId: h.highlightId };
    }
  }

  const segments: { text: string; info: CharInfo }[] = [];
  let i = 0;
  while (i < content.length) {
    const info = chars[i];
    let j = i + 1;
    while (
      j < content.length &&
      chars[j]?.highlightId === info?.highlightId &&
      chars[j]?.color === info?.color
    ) j++;
    segments.push({ text: content.slice(i, j), info });
    i = j;
  }

  return (
    <>
      {segments.map((seg, idx) =>
        seg.info ? (
          <mark
            key={idx}
            className={`${highlightClass[seg.info.color] ?? ''} rounded px-0.5 text-ink${seg.info.color !== 'RED' ? ' cursor-pointer' : ''}`}
            onClick={
              seg.info.color !== 'RED' && onHighlightClick
                ? (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    onHighlightClick(seg.info!.highlightId, messageId, e.clientX, e.clientY);
                  }
                : undefined
            }
          >
            {seg.text}
          </mark>
        ) : (
          <span key={idx}>{seg.text}</span>
        )
      )}
    </>
  );
}

export function Transcript() {
  const { sessionId = '' } = useParams();
  const [transcriptData, setTranscriptData] = useState<TranscriptData | null>(null);
  const [transcriptId, setTranscriptId] = useState<number | null>(null);
  const [messageHighlights, setMessageHighlights] = useState<MessageHighlights>({});
  const [memoLines, setMemoLines] = useState<string[]>([]);
  const [memoOpen, setMemoOpen] = useState(false);
  const [picker, setPicker] = useState<PickerState>(null);
  const pickerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!sessionId) return;
    viewSession(Number(sessionId)).then(async (sessionRes) => {
      const tid = sessionRes.data.transcriptId;
      setTranscriptId(tid);
      const [transcriptRes, memoRes] = await Promise.all([
        viewTranscript(tid),
        viewMemo(Number(sessionId)),
      ]);
      setTranscriptData(transcriptRes.data);
      const hl: MessageHighlights = {};
      for (const msg of transcriptRes.data.messages) {
        hl[msg.messageId] = msg.highlights;
      }
      setMessageHighlights(hl);
      if (memoRes.data.memo) {
        setMemoLines(memoRes.data.memo.split('\n').filter(Boolean));
      }
    });
  }, [sessionId]);

  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (pickerRef.current?.contains(e.target as Node)) return;
      setPicker(null);
    };
    document.addEventListener('mousedown', handler, true);
    return () => document.removeEventListener('mousedown', handler, true);
  }, []);

  const handleAddHighlight = useCallback(async (color: string) => {
    if (!picker || picker.type !== 'add' || !transcriptId) return;
    const { messageId, startIndex, endIndex } = picker;
    setPicker(null);
    window.getSelection()?.removeAllRanges();
    try {
      const res = await addHighlight(transcriptId, { messageId, color, startIndex, endIndex });
      const newHighlight: HighlightItem = { highlightId: res.data.highlightId, color, startIndex, endIndex };
      setMessageHighlights(prev => ({
        ...prev,
        [messageId]: [...(prev[messageId] ?? []), newHighlight],
      }));
    } catch {
      // silent fail
    }
  }, [picker, transcriptId]);

  const handleDeleteHighlight = useCallback(async () => {
    if (!picker || picker.type !== 'delete') return;
    const { highlightId, messageId } = picker;
    setPicker(null);
    try {
      await deleteHighlight(highlightId);
      setMessageHighlights(prev => ({
        ...prev,
        [messageId]: (prev[messageId] ?? []).filter(h => h.highlightId !== highlightId),
      }));
    } catch {
      // silent fail
    }
  }, [picker]);

  const handleHighlightClick = useCallback((highlightId: number, messageId: number, x: number, y: number) => {
    setPicker({ type: 'delete', highlightId, messageId, x, y });
  }, []);

  const handleSelectionMouseUp = useCallback((messageId: number, container: HTMLElement | null) => {
    if (!container) return;
    const sel = window.getSelection();
    if (!sel || sel.isCollapsed) return;
    const range = sel.getRangeAt(0);
    if (!container.contains(range.commonAncestorContainer)) return;
    const start = getCharOffset(container, range.startContainer, range.startOffset);
    const end = getCharOffset(container, range.endContainer, range.endOffset);
    if (start === end) return;
    const rect = range.getBoundingClientRect();
    setPicker({
      type: 'add',
      messageId,
      startIndex: Math.min(start, end),
      endIndex: Math.max(start, end),
      x: rect.left + rect.width / 2,
      y: rect.top,
    });
  }, []);

  if (!transcriptData) {
    return (
      <div className="flex h-full items-center justify-center">
        <p className="text-sm text-ink-muted">불러오는 중…</p>
      </div>
    );
  }

  const { counselNo, sessionRound, clientName, duration, messages } = transcriptData;

  return (
    <div className="mx-auto w-full max-w-4xl px-8 py-10">
      <Link
        to={`/sessions/${sessionId}`}
        className="inline-flex items-center gap-1.5 text-sm font-semibold text-ink-muted transition-colors duration-150 ease-out hover:text-brand-700">
        <ArrowLeftIcon className="h-4 w-4" />
        회기 기록으로
      </Link>

      <div className="mt-6 flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-brand-600">상담 번호 {counselNo}</p>
          <h1 className="mt-1.5 text-2xl font-bold text-ink">축어록</h1>
          <p className="mt-1.5 text-sm text-ink-muted">
            {clientName} · {sessionRound}회기 · {formatDuration(duration)}
          </p>
        </div>
        <button
          type="button"
          onClick={() => setMemoOpen(true)}
          className="inline-flex h-11 items-center gap-2 rounded-full border border-line bg-white px-5 text-sm font-semibold text-ink-soft transition-colors duration-150 ease-out hover:border-brand-300 hover:text-brand-700">
          <NotebookPenIcon className="h-4 w-4" />
          상담 메모
        </button>
      </div>

      <section className="mt-7 rounded-2xl border border-line bg-white p-6 shadow-card">
        <div className="flex items-center gap-2">
          <HighlighterIcon className="h-4 w-4 text-brand-600" />
          <h2 className="text-sm font-bold text-ink">형광펜 사용법</h2>
        </div>
        <p className="mt-2 text-sm leading-relaxed text-ink-soft">
          상담자 발화에서 텍스트를 드래그하면 노랑 / 파랑 형광펜을 선택할 수 있습니다. 빨강은 AI가
          감지한 내담자의 저항 발화에 자동으로 표시됩니다.
        </p>
        <ul className="mt-5 grid gap-3 sm:grid-cols-3">
          {guide.map((g) => (
            <li key={g.key} className="rounded-xl bg-canvas p-4">
              <span className="flex items-center gap-2">
                <span aria-hidden="true" className="h-3.5 w-3.5 rounded-[4px]" style={{ backgroundColor: g.swatch }} />
                <span className="text-sm font-bold text-ink">{g.label}</span>
              </span>
              <span className="mt-1.5 block text-xs leading-relaxed text-ink-muted">{g.desc}</span>
            </li>
          ))}
        </ul>
      </section>

      <ol className="mt-8 space-y-6">
        {messages.map((msg, index) => (
          <li key={msg.messageId}>
            <Row
              msg={msg}
              index={index + 1}
              clientName={clientName}
              highlights={messageHighlights[msg.messageId] ?? []}
              onSelectionMouseUp={handleSelectionMouseUp}
              onHighlightClick={handleHighlightClick}
            />
          </li>
        ))}
      </ol>

      <AnimatePresence>
        {picker && (
          <motion.div
            ref={pickerRef}
            initial={{ opacity: 0, y: 6, scale: 0.97 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: 4, scale: 0.98 }}
            transition={{ duration: 0.16, ease: [0.23, 1, 0.32, 1] }}
            style={{
              position: 'fixed',
              left: picker.x,
              top: picker.y - 8,
              transform: 'translate(-50%, -100%)',
              zIndex: 50,
            }}
            className="flex items-center gap-1 rounded-full border border-line bg-white p-1.5 shadow-pop">
            {picker.type === 'add' ? (
              <>
                <PickerButton color="#FFD666" label="노랑" onClick={() => handleAddHighlight('YELLOW')} />
                <PickerButton color="#6FA8FF" label="파랑" onClick={() => handleAddHighlight('BLUE')} />
              </>
            ) : (
              <button
                type="button"
                onClick={handleDeleteHighlight}
                className="rounded-full px-2.5 py-1 text-xs font-semibold text-ink-muted transition-colors duration-150 ease-out hover:text-brand-700">
                지우기
              </button>
            )}
          </motion.div>
        )}
      </AnimatePresence>

      <Modal open={memoOpen} onClose={() => setMemoOpen(false)} labelledBy="t-memo-title">
        <h2 id="t-memo-title" className="text-lg font-bold text-ink">
          상담 메모
        </h2>
        <ul className="mt-5 space-y-2.5 rounded-2xl bg-canvas p-5">
          {memoLines.map((line) => (
            <li key={line} className="flex gap-2.5 text-sm leading-relaxed text-ink-soft">
              <span aria-hidden="true" className="mt-[0.45rem] h-1.5 w-1.5 shrink-0 rounded-full bg-brand-400" />
              {line}
            </li>
          ))}
        </ul>
      </Modal>
    </div>
  );
}

interface RowProps {
  msg: Message;
  index: number;
  clientName: string;
  highlights: HighlightItem[];
  onSelectionMouseUp: (messageId: number, container: HTMLElement | null) => void;
  onHighlightClick: (highlightId: number, messageId: number, x: number, y: number) => void;
}

function Row({ msg, index, clientName, highlights, onSelectionMouseUp, onHighlightClick }: RowProps) {
  const isCounselor = msg.speaker === 'COUNSELOR';
  const containerRef = useRef<HTMLDivElement>(null);

  return (
    <div className="grid grid-cols-[3.25rem_1fr_4.5rem] items-start gap-4">
      <div className="pt-6 text-right">
        <p className="text-sm font-bold text-ink">{index}</p>
        <p className="text-xs tabular-nums text-ink-muted">{formatTime(msg.spokenAt)}</p>
      </div>

      <div className="relative min-w-0">
        <p className="mb-2 text-xs font-bold text-ink-muted">
          {isCounselor ? '상담자' : `${clientName} (내담자)`}
        </p>

        {isCounselor ? (
          <div
            ref={containerRef}
            onMouseUp={() => onSelectionMouseUp(msg.messageId, containerRef.current)}
            className="select-text w-full rounded-2xl rounded-tl-md bg-brand-600 px-5 py-4 text-[0.95rem] leading-relaxed text-white">
            <HighlightedText
              content={msg.content}
              highlights={highlights}
              onHighlightClick={onHighlightClick}
              messageId={msg.messageId}
            />
          </div>
        ) : (
          <div className="rounded-2xl rounded-tl-md border border-line bg-white px-5 py-4 text-[0.95rem] leading-relaxed text-ink">
            <HighlightedText
              content={msg.content}
              highlights={highlights}
              messageId={msg.messageId}
            />
          </div>
        )}
      </div>

      <div className="pt-8">
        {msg.notableCue && (
          <span className="rounded-full bg-brand-50 px-2.5 py-1 text-xs font-semibold text-brand-700">
            {cueLabelMap[msg.notableCue] ?? msg.notableCue}
          </span>
        )}
      </div>
    </div>
  );
}

function PickerButton({ color, label, onClick }: { color: string; label: string; onClick: () => void }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex items-center gap-1.5 rounded-full px-2 py-1 text-xs font-semibold text-ink-soft transition-colors duration-150 ease-out hover:bg-brand-50">
      <span aria-hidden="true" className="h-3.5 w-3.5 rounded-[4px]" style={{ backgroundColor: color }} />
      {label}
    </button>
  );
}
