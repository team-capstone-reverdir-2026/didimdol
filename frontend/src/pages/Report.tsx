import React, { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeftIcon, ArrowRightIcon } from 'lucide-react';
import {
  Bar,
  BarChart,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { viewSession } from '../api/counsel';
import { viewReport } from '../api/report';
import type { ViewReportResponse } from '../api/report';

type ReportData = ViewReportResponse['data'];

const SPEECH_ACT_META = [
  { key: 'openQuestion' as const, name: '개방형 질문', fill: '#6355E0' },
  { key: 'closedQuestion' as const, name: '폐쇄형 질문', fill: '#B3AAF8' },
  { key: 'complexReflection' as const, name: '복합 반영', fill: '#AFD485' },
  { key: 'simpleReflection' as const, name: '단순 반영', fill: '#7FD6C4' },
  { key: 'information' as const, name: '정보 제공', fill: '#FEEFC5' },
  { key: 'affirmation' as const, name: '인정·지지', fill: '#FFBCE1' },
];

const RESPONSE_TYPE_META: Record<string, { label: string; color: string }> = {
  REFLECTION: { label: '반영', color: '#AFD485' },
  QUESTION: { label: '질문', color: '#6355E0' },
  INFORMATION: { label: '정보 제공', color: '#FEEFC5' },
  AFFIRMATION: { label: '인정·지지', color: '#FFBCE1' },
  OTHER: { label: '기타', color: '#D1D0E0' },
};

const TIMELINE_META: Record<string, { label: string; color: string; row: number }> = {
  QUESTION: { label: '질문', color: '#6355E0', row: 12 },
  REFLECTION: { label: '반영', color: '#BCB4FA', row: 36 },
  SILENCE: { label: '침묵', color: '#D1D0E0', row: 60 },
  INFORMATION: { label: '정보제공', color: '#6FA8FF', row: 84 },
};

function formatDuration(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return s > 0 ? `${m}분 ${s}초` : `${m}분`;
}

export function Report() {
  const { sessionId = '' } = useParams();
  const [reportData, setReportData] = useState<ReportData | null>(null);
  const [counselId, setCounselId] = useState<number | null>(null);

  useEffect(() => {
    if (!sessionId) return;
    viewSession(Number(sessionId)).then(async (sessionRes) => {
      const { reportId, counselId: cid } = sessionRes.data;
      setCounselId(cid);
      const reportRes = await viewReport(reportId);
      setReportData(reportRes.data);
    });
  }, [sessionId]);

  if (!reportData) {
    return (
      <div className="flex h-full items-center justify-center">
        <p className="text-sm text-ink-muted">불러오는 중…</p>
      </div>
    );
  }

  const {
    counselNo, sessionRound, clientName, duration,
    speakerRatio, speechActRatio, resistance, timeline, aiNarrative,
  } = reportData;

  const speechRatioBar = [
    { name: '내담자', value: speakerRatio.clientRatio },
    { name: '상담자', value: speakerRatio.counselorRatio },
  ];

  const speechKinds = SPEECH_ACT_META.map(m => ({
    name: m.name,
    value: speechActRatio[m.key],
    fill: m.fill,
  }));

  const resistanceBar = resistance.counselorResponseDistribution.map(d => ({
    name: (RESPONSE_TYPE_META[d.responseType] ?? RESPONSE_TYPE_META.OTHER).label,
    value: d.ratio,
    color: (RESPONSE_TYPE_META[d.responseType] ?? RESPONSE_TYPE_META.OTHER).color,
  }));

  return (
    <div className="mx-auto w-full max-w-5xl px-8 py-10">
      <Link
        to={`/sessions/${sessionId}`}
        className="inline-flex items-center gap-1.5 text-sm font-semibold text-ink-muted transition-colors duration-150 ease-out hover:text-brand-700">
        <ArrowLeftIcon className="h-4 w-4" />
        회기 기록으로
      </Link>

      <p className="mt-6 text-sm font-semibold text-brand-600">상담 번호 {counselNo}</p>
      <h1 className="mt-1.5 text-2xl font-bold text-ink">
        {clientName}님과의 {sessionRound}회기 상담에 대한 리포트
      </h1>

      <section className="mt-7 rounded-3xl bg-brand-800 p-8 text-white">
        <p className="text-xs font-bold text-brand-200">총 상담 시간</p>
        <p className="mt-1 text-5xl font-black tabular-nums">{formatDuration(duration)}</p>

        <div className="mt-8">
          <div className="flex h-4 overflow-hidden rounded-full bg-white/15">
            {speechRatioBar.map((r) => (
              <div
                key={r.name}
                style={{ width: `${r.value}%`, backgroundColor: r.name === '내담자' ? '#BCB4FA' : '#FFFFFF' }}
                className="h-full"
              />
            ))}
          </div>
          <div className="mt-3 flex gap-6 text-xs font-semibold">
            {speechRatioBar.map((r) => (
              <span key={r.name} className="flex items-center gap-2 text-brand-100">
                <span
                  aria-hidden="true"
                  className="h-2.5 w-2.5 rounded-full"
                  style={{ backgroundColor: r.name === '내담자' ? '#BCB4FA' : '#FFFFFF' }}
                />
                {r.name} {r.value}%
              </span>
            ))}
          </div>
          <p className="mt-5 max-w-2xl text-sm leading-relaxed text-brand-100">
            {aiNarrative.speakerRatioComment}
          </p>
          <p className="mt-2 text-[0.7rem] text-brand-300">
            * 이론적으로는 {speakerRatio.recommendedRatio}이 이상적이에요.
          </p>
        </div>
      </section>

      <ReportSection
        title="발화 종류 분포"
        body={aiNarrative.speechActComment}
        footnote="* 동기강화상담(MI) 연구에서는 깊이 있는 정서 탐색을 위해 '반영-질문 비율 1:1 이상'을 권장합니다."
        chart={
          <div className="relative h-[15rem] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={speechKinds}
                  dataKey="value"
                  nameKey="name"
                  innerRadius="62%"
                  outerRadius="92%"
                  paddingAngle={2}
                  stroke="none">
                  {speechKinds.map((d) => <Cell key={d.name} fill={d.fill} />)}
                </Pie>
                <Tooltip
                  formatter={(v, n) => [`${v}%`, String(n)]}
                  contentStyle={{ borderRadius: 12, border: '1px solid #E7E6F2', fontSize: 12 }}
                />
              </PieChart>
            </ResponsiveContainer>
            <div className="pointer-events-none absolute inset-0 grid place-items-center text-center">
              <div>
                <p className="text-[0.65rem] font-semibold text-ink-muted">반영 : 질문</p>
                <p className="text-2xl font-black text-brand-700">
                  {speechActRatio.reflectionQuestionRatio != null
                    ? `${speechActRatio.reflectionQuestionRatio.toFixed(1)} : 1`
                    : '-'}
                </p>
              </div>
            </div>
          </div>
        }
        legend={speechKinds.map((d) => ({ label: `${d.name} ${d.value}%`, color: d.fill }))}
      />

      <ReportSection
        title="저항 발화에 대한 대응"
        body={aiNarrative.resistanceComment}
        footnote="* 저항 발생 시 즉각적인 설득이나 지시보다는 감정 반영 및 개방형 재질문이 효과적입니다."
        chart={
          <div className="h-[15rem] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart
                data={resistanceBar}
                layout="vertical"
                margin={{ left: 8, right: 24, top: 4, bottom: 4 }}
                barSize={18}>
                <XAxis type="number" hide domain={[0, 100]} />
                <YAxis
                  type="category"
                  dataKey="name"
                  width={72}
                  axisLine={false}
                  tickLine={false}
                  tick={{ fontSize: 12, fill: '#474A68' }}
                />
                <Tooltip
                  formatter={(v) => [`${v}%`, '비율']}
                  contentStyle={{ borderRadius: 12, border: '1px solid #E7E6F2', fontSize: 12 }}
                />
                <Bar dataKey="value" radius={[9, 9, 9, 9]}>
                  {resistanceBar.map((d) => (
                    <Cell key={d.name} fill={d.color} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        }
      />

      <section className="mt-5 rounded-2xl border border-line bg-white p-7 shadow-card">
        <h2 className="text-base font-bold text-ink">세션 전체 흐름</h2>
        <div className="mt-6 rounded-2xl bg-canvas p-6">
          <div className="relative h-24">
            <div className="absolute left-0 right-0 top-1/2 h-px bg-line" />
            {timeline.map((p, i) => {
              const meta = TIMELINE_META[p.markerType];
              if (!meta) return null;
              const pct = duration > 0 ? (p.spokenAt / duration) * 100 : 0;
              return (
                <span
                  key={i}
                  title={meta.label}
                  className="absolute h-2.5 w-2.5 -translate-x-1/2 rounded-full"
                  style={{ left: `${pct}%`, top: meta.row, backgroundColor: meta.color }}
                />
              );
            })}
          </div>
          <div className="mt-2 flex justify-between text-[0.7rem] text-ink-muted">
            <span>00:00</span>
            <span>중반</span>
            <span>{formatDuration(duration)}</span>
          </div>
        </div>
        <Legend items={Object.values(TIMELINE_META).map((m) => ({ label: m.label, color: m.color }))} />
        <p className="mt-5 text-sm leading-relaxed text-ink-soft">
          {aiNarrative.timelineComment}
        </p>
      </section>

      {counselId && (
        <div className="mt-9 flex justify-end">
          <Link
            to={`/cases/${counselId}`}
            className="inline-flex h-12 items-center gap-2 rounded-full bg-brand-600 px-8 text-sm font-bold text-white shadow-glow transition-colors duration-150 ease-out hover:bg-brand-700">
            상담 번호 {counselNo} 전체 리포트 보기
            <ArrowRightIcon className="h-4 w-4" />
          </Link>
        </div>
      )}
    </div>
  );
}

function ReportSection({
  title,
  body,
  footnote,
  chart,
  legend,
}: {
  title: string;
  body: string;
  footnote?: string;
  chart: React.ReactNode;
  legend?: { label: string; color: string }[];
}) {
  return (
    <section className="mt-5 grid gap-8 rounded-2xl border border-line bg-white p-7 shadow-card lg:grid-cols-[22rem_1fr]">
      <div>
        {chart}
        {legend && <Legend items={legend} />}
      </div>
      <div className="flex flex-col justify-center">
        <h2 className="text-base font-bold text-ink">{title}</h2>
        <p className="mt-3 text-[0.95rem] leading-relaxed text-ink-soft">{body}</p>
        {footnote && <p className="mt-4 text-[0.7rem] leading-relaxed text-ink-muted">{footnote}</p>}
      </div>
    </section>
  );
}

function Legend({ items }: { items: { label: string; color: string }[] }) {
  return (
    <ul className="mt-4 flex flex-wrap gap-x-5 gap-y-2">
      {items.map((i) => (
        <li key={i.label} className="flex items-center gap-2 text-xs font-medium text-ink-soft">
          <span aria-hidden="true" className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: i.color }} />
          {i.label}
        </li>
      ))}
    </ul>
  );
}
