import { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowRightIcon, InfoIcon } from 'lucide-react';
import { counselFeedback } from '../api/counsel';
import type { CounselFeedbackResponse } from '../api/counsel';
import { Tag } from '../components/Tag';
import { formatTag } from '../utils/tags';
import manFace from '../assets/ljh/man_face.png';
import womanFace from '../assets/psy/woman_face.png';

type FeedbackData = CounselFeedbackResponse['data'];

function getClientFace(clientId: number): string {
  if (clientId === 1) return manFace;
  if (clientId === 2) return womanFace;
  return '';
}

function formatDuration(seconds: number): string {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = seconds % 60;
  if (h > 0) return `${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  return s > 0 ? `${m}분 ${s}초` : `${m}분`;
}

export function CaseReport() {
  const { counselId = '' } = useParams();
  const [feedbackData, setFeedbackData] = useState<FeedbackData | null>(null);

  useEffect(() => {
    if (!counselId) return;
    counselFeedback(Number(counselId)).then(res => setFeedbackData(res.data));
  }, [counselId]);

  if (!feedbackData) {
    return (
      <div className="flex h-full items-center justify-center">
        <p className="text-sm text-ink-muted">불러오는 중…</p>
      </div>
    );
  }

  const { counselNo, client, totalDuration, sessions } = feedbackData;

  return (
    <div className="mx-auto w-full max-w-4xl px-8 py-10">
      <p className="text-sm font-semibold text-brand-600">상담 번호 {counselNo}</p>
      <h1 className="mt-1.5 text-2xl font-bold text-ink">
        {client.clientName}님과의 전체 상담은 이렇게 진행되었어요.
      </h1>

      <section className="mt-7 rounded-2xl border border-line bg-white p-7 shadow-card">
        <div className="flex flex-wrap items-center gap-6">
          <div className="h-14 w-14 shrink-0 overflow-hidden rounded-full bg-brand-50">
            <img src={getClientFace(client.clientId)} alt="" className="h-full w-full object-cover" />
          </div>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <p className="text-lg font-bold text-ink">{client.clientName}</p>
              {client.tags.map((t) => <Tag key={t}>{formatTag(t)}</Tag>)}
            </div>
            <p className="mt-1 text-sm text-ink-muted">총 {sessions.length}회기</p>
          </div>
          <div className="ml-auto text-right">
            <p className="text-xs font-semibold text-ink-muted">총 상담 진행 시간</p>
            <p className="text-3xl font-black tabular-nums text-brand-700">{formatDuration(totalDuration)}</p>
          </div>
        </div>

        <ol className="mt-8 border-l border-line pl-6">
          {sessions.map((s) => (
            <li key={s.sessionId} className="relative pb-6 last:pb-0">
              <span
                aria-hidden="true"
                className="absolute -left-[1.85rem] top-1.5 h-3 w-3 rounded-full border-2 border-white bg-brand-500"
              />
              <div className="flex flex-wrap items-center justify-between gap-3">
                <p className="text-sm font-semibold text-ink">
                  {s.sessionRound}회기
                  <span className="ml-3 font-normal tabular-nums text-ink-muted">
                    진행 시간 {formatDuration(s.duration)}
                  </span>
                </p>
                <Link
                  to={`/sessions/${s.sessionId}`}
                  className="inline-flex items-center gap-1.5 text-sm font-semibold text-brand-600 transition-colors duration-150 ease-out hover:text-brand-700">
                  다시 보러 가기
                  <ArrowRightIcon className="h-4 w-4" />
                </Link>
              </div>
            </li>
          ))}
        </ol>
      </section>

      <p className="mt-4 flex gap-2.5 rounded-2xl bg-brand-50 p-5 text-xs leading-relaxed text-brand-800">
        <InfoIcon className="mt-0.5 h-4 w-4 shrink-0" />
        {sessions.length}회의 세션은 경향을 살펴보기에 제한적인 표본입니다. 이 리포트는 확정적 평가가
        아닌, 스스로 돌아보기 위한 관찰 기록입니다.
      </p>

      <h2 className="mt-10 text-lg font-bold text-ink">회기별 기록</h2>
      <ul className="mt-4 space-y-3">
        {sessions.map((s) => (
          <li key={s.sessionId} className="rounded-2xl border border-line bg-white p-6 shadow-card">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <p className="text-sm font-bold text-ink">{s.sessionRound}회기</p>
              <span className="text-sm font-semibold tabular-nums text-brand-700">
                {formatDuration(s.duration)}
              </span>
            </div>
            <Link
              to={`/sessions/${s.sessionId}`}
              className="mt-4 inline-flex items-center gap-1.5 text-sm font-semibold text-brand-600 transition-colors duration-150 ease-out hover:text-brand-700">
              회기 기록 보기
              <ArrowRightIcon className="h-4 w-4" />
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
