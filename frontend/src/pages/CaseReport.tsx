import React, { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowRightIcon, InfoIcon } from 'lucide-react';
import {
  Bar, BarChart, ReferenceLine,
  ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts';
import { counselFeedback } from '../api/counsel';
import type { CounselFeedbackResponse } from '../api/counsel';
import { Tag } from '../components/Tag';
import { formatTag } from '../utils/tags';
import manFace from '../assets/ljh/man_face.png';
import womanFace from '../assets/psy/woman_face.png';

type FeedbackData = CounselFeedbackResponse['data'];

const SPEECH_ACT_TREND = [
  { key: 'openQuestion' as const, name: '개방형 질문', fill: '#6355E0' },
  { key: 'closedQuestion' as const, name: '폐쇄형 질문', fill: '#B3AAF8' },
  { key: 'complexReflection' as const, name: '복합 반영', fill: '#AFD485' },
  { key: 'simpleReflection' as const, name: '단순 반영', fill: '#7FD6C4' },
  { key: 'information' as const, name: '정보 제공', fill: '#FEEFC5' },
  { key: 'affirmation' as const, name: '인정·지지', fill: '#FFBCE1' },
];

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

  const { counselNo, client, totalDuration, sessions, speakerRatioTrend, speechTypeTrend, reflectionQuestionRatioTrend } = feedbackData;

  const speakerTrendData = speakerRatioTrend.map(s => ({
    name: `${s.sessionRound}회기`,
    '내담자': s.clientRatio,
    '상담자': s.counselorRatio,
  }));

  const speechTrendData = speechTypeTrend.map(s => ({
    name: `${s.sessionRound}회기`,
    ...SPEECH_ACT_TREND.reduce((acc, m) => ({ ...acc, [m.name]: s[m.key] }), {}),
  }));

  const reflectionTrendData = reflectionQuestionRatioTrend.map(r => ({
    name: `${r.sessionRound}회기`,
    value: r.ratio,
  }));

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

      <h2 className="mt-10 text-lg font-bold text-ink">회기별 성장 추이</h2>

      <div className="mt-4 space-y-4">
        <TrendCard title="발화 비율 변화" footnote="내담자가 충분히 말할 수 있는 흐름이 유지되었는지 확인하세요.">
          <ResponsiveContainer width="100%" height={160}>
            <BarChart data={speakerTrendData} barSize={36}>
              <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#8B8FA8' }} />
              <YAxis domain={[0, 100]} hide />
              <Tooltip formatter={(v) => [`${v}%`, '']} contentStyle={{ borderRadius: 12, border: '1px solid #E7E6F2', fontSize: 12 }} />
              <Bar dataKey="내담자" stackId="a" fill="#BCB4FA" radius={[0, 0, 0, 0]} />
              <Bar dataKey="상담자" stackId="a" fill="#6355E0" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
          <ColorLegend items={[{ label: '내담자', color: '#BCB4FA' }, { label: '상담자', color: '#6355E0' }]} />
        </TrendCard>

        <TrendCard title="발화 종류 변화" footnote="반영과 개방형 질문의 비중 변화를 중심으로 살펴보세요.">
          <ResponsiveContainer width="100%" height={160}>
            <BarChart data={speechTrendData} barSize={36}>
              <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#8B8FA8' }} />
              <YAxis domain={[0, 100]} hide />
              <Tooltip formatter={(v) => [`${v}%`, '']} contentStyle={{ borderRadius: 12, border: '1px solid #E7E6F2', fontSize: 12 }} />
              {SPEECH_ACT_TREND.map((m, i) => (
                <Bar
                  key={m.key}
                  dataKey={m.name}
                  stackId="a"
                  fill={m.fill}
                  radius={i === SPEECH_ACT_TREND.length - 1 ? [6, 6, 0, 0] : [0, 0, 0, 0]}
                />
              ))}
            </BarChart>
          </ResponsiveContainer>
          <ColorLegend items={SPEECH_ACT_TREND.map(m => ({ label: m.name, color: m.fill }))} />
        </TrendCard>

        <TrendCard title="반영-질문 비율 변화" footnote="* 1.0 이상이면 질문보다 반영이 많은 상태로, MI에서 권장하는 수준입니다.">
          <ResponsiveContainer width="100%" height={160}>
            <BarChart data={reflectionTrendData} barSize={36}>
              <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#8B8FA8' }} />
              <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 11, fill: '#8B8FA8' }} width={28} />
              <Tooltip formatter={(v) => [`${Number(v).toFixed(1)} : 1`, '반영-질문']} contentStyle={{ borderRadius: 12, border: '1px solid #E7E6F2', fontSize: 12 }} />
              <ReferenceLine y={1} stroke="#E7E6F2" strokeDasharray="4 2" />
              <Bar dataKey="value" fill="#6355E0" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </TrendCard>
      </div>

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

function TrendCard({ title, footnote, children }: { title: string; footnote?: string; children: React.ReactNode }) {
  return (
    <section className="rounded-2xl border border-line bg-white p-6 shadow-card">
      <h3 className="text-sm font-bold text-ink">{title}</h3>
      <div className="mt-4">{children}</div>
      {footnote && <p className="mt-3 text-[0.7rem] leading-relaxed text-ink-muted">{footnote}</p>}
    </section>
  );
}

function ColorLegend({ items }: { items: { label: string; color: string }[] }) {
  return (
    <ul className="mt-3 flex flex-wrap gap-x-5 gap-y-1.5">
      {items.map((i) => (
        <li key={i.label} className="flex items-center gap-1.5 text-xs font-medium text-ink-soft">
          <span aria-hidden="true" className="h-2.5 w-2.5 rounded-[3px]" style={{ backgroundColor: i.color }} />
          {i.label}
        </li>
      ))}
    </ul>
  );
}
