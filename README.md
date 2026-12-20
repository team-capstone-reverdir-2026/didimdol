
# 디딤돌 (Didimdol)

<p align="center">
  <img src="https://github.com/user-attachments/assets/5e143be3-6791-40c1-afc1-ca2bb2585924" alt="디딤돌 로고" width="240" />
</p>

<p align="center">
  AI 내담자와 여러 회기에 걸쳐 상담을 연습하고,<br/>
  발화 분석을 통해 자신의 상담 역량을 돌아보는 상담 수련생용 AI 상담 시뮬레이터
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL_16-336791?style=for-the-badge&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=jsonwebtokens" />
  <img src="https://img.shields.io/badge/Claude_API-D97757?style=for-the-badge&logo=anthropic&logoColor=white" />
  <br/>
  <img src="https://img.shields.io/badge/React_19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" />
  <img src="https://img.shields.io/badge/TypeScript_6-3178C6?style=for-the-badge&logo=typescript&logoColor=white" />
  <img src="https://img.shields.io/badge/Vite_8-646CFF?style=for-the-badge&logo=vite&logoColor=white" />
  <img src="https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white" />
  <br/>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" />
  <img src="https://img.shields.io/badge/Render-46E3B7?style=for-the-badge&logo=render&logoColor=black" />
  <img src="https://img.shields.io/badge/Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white" />
  <img src="https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white" />
</p>

<br/>

<p align="center">
  🚀 <b>서비스 바로가기</b> :
  <a href="https://didimdol-frontend.vercel.app/home">디딤돌 웹 서비스</a>
</p>

<br/>

---

<br/>

## 1. Project Overview

> 실제 내담자를 만나기 전, AI 내담자와 충분히 상담을 연습하고 자신의 상담을 객관적으로 돌아볼 수 있도록 돕는 상담 수련생을 위한 AI 상담 시뮬레이터입니다.

<br/>

### 문제 정의

상담 수요가 증가하면서 전문 상담 인력의 양성 역시 중요해지고 있습니다. 그러나 상담 수련생은 충분한 상담 경험과 역량을 갖추기 전에 실제 내담자를 대상으로 실습을 진행해야 하는 경우가 있습니다.

이 과정에서 상담 수련생은 자신의 상담 역량에 대한 불안과 무력감을 경험할 수 있으며, 내담자 역시 상담자의 경험 부족이나 공감 능력의 미숙함으로 인해 만족스럽지 못한 상담을 경험할 수 있습니다.

상담 역량을 향상하기 위해서는 다양한 내담자를 만나고, 상담을 반복하며, 자신의 상담 과정을 객관적으로 돌아보는 과정이 필요합니다.

하지만 실제 내담자를 대상으로 충분한 연습 기회를 확보하기는 어렵고, 슈퍼비전 역시 횟수와 시간에 한계가 있습니다.

<br/>

### 기존 서비스와의 차별점

기존 유사 서비스들은 특정 상황에서의 발화를 평가하고 개선점을 제시하는 방식에 초점을 두고 있습니다.

이러한 방식은 개별적인 상담 기술을 연습하는 데에는 도움이 될 수 있지만, 실제 상담에서 중요한 라포 형성, 대화의 흐름 유지, 내담자의 반응에 따른 상담 방향 조정 등 연속적인 상담 과정을 경험하기에는 한계가 있습니다.

디딤돌은 이러한 한계를 보완하기 위해 **단편적인 상황 연습이 아닌, 실제 상담과 유사한 다회기 상담 경험**을 제공하는 것을 목표로 합니다.

<br/>

### 주요 기능

디딤돌은 상담 수련생이 다양한 유형의 AI 내담자와 실제 상담에 가까운 대화를 진행하고, 상담이 끝난 후 자신의 상담을 기록과 데이터로 돌아볼 수 있도록 지원하는 웹 플랫폼입니다.

- **유형별 AI 내담자**: 서로 다른 성격과 반응 특성을 가진 AI 내담자와 상담하며 다양한 상담 상황을 경험합니다.
- **다회기 상담**: 이전 회기의 상담 내용과 관계 형성 과정을 기억하는 AI 내담자와 최대 3회기에 걸쳐 상담을 진행합니다.
- **축어록 및 분석 리포트**: 상담 종료 후 대화 기록과 발화 유형 분석 결과를 제공하여 자신의 상담 습관과 개선점을 확인합니다.

<br/>

### 기대 효과

- 실제 내담자에게 부담을 주지 않으면서 다양한 유형의 내담자를 대상으로 반복적인 상담 연습이 가능합니다.
- 여러 회기에 걸친 상담을 경험하며 단편적인 상담 기술뿐만 아니라 상담의 연속성과 대화 진행 능력을 기를 수 있습니다.
- 정량적인 발화 분석과 상담 기록을 통해 자신의 상담 방식을 객관적으로 파악하고 자기 주도적으로 역량을 발전시킬 수 있습니다.
- 실제 상담 현장에 투입되기 전 충분한 연습 기회를 제공하여 상담 수련생의 초기 상담에 대한 부담을 줄이고, 내담자의 상담 경험을 보호하는 데 기여합니다.

<br/>

---

<br/>

## 2. Key Features

### 1. 유형별 AI 내담자

서로 다른 성격과 상담 반응 특성을 가진 AI 내담자와 실제 상담에 가까운 대화를 진행할 수 있습니다.

- 침묵 저항형 이준호, 인정 요구형 박서연
- 내담자의 반응 규칙을 정의하는 유형(Persona)과 개인적인 사연을 정의하는 사례(Client)를 분리한 2계층 설계
- 동일한 상담자 발화에도 내담자 유형에 따라 서로 다른 반응 생성
- 응답마다 감정(중립·기쁨·슬픔·화남)과 비언어적 단서(침묵·울음·웃음) 제공

<br/>

### 2. 이어지는 3회기 상담

이전 상담의 맥락을 기억하는 AI 내담자와 최대 3회기에 걸친 연속적인 상담을 진행할 수 있습니다.

- SSE(Server-Sent Events)를 활용한 실시간 AI 응답 스트리밍
- 회기 종료 후 주요 대화 내용, 내담자가 공개한 정보, 상담자에 대한 인상 등을 구조화하여 기억으로 저장
- 이전 회기의 기억을 다음 회기 프롬프트에 반영하여 상담의 연속성 유지
- 회기당 30분 제한 및 자동 종료
- 연결이 끊어진 경우 놓친 응답 재전송 및 중복 전송 방지

<br/>

### 3. 상담 축어록

상담이 종료되면 전체 대화를 발화 단위로 정리하여 자신의 상담 과정을 다시 살펴볼 수 있습니다.

- 발화별 내용과 시각 기록
- 내담자의 감정 및 비언어적 단서 표시
- 내담자의 저항 구간 표시
- 상담자 발화 중 아쉬운 발언 및 불필요한 감정 전이 구간 표시
- 회기별 메모 기능을 통한 자기 성찰 지원

<br/>

### 4. 정량적 피드백 리포트

상담자의 발화를 자동으로 분류하고, 상담의 흐름을 다양한 지표로 시각화합니다.

- 상담자 발화 6가지 유형 자동 분류
  - 개방형 질문
  - 폐쇄형 질문
  - 단순 반영
  - 복합 반영
  - 정보 제공
  - 인정
- 상담자 발화 유형별 비율 분석
- 반영 대 질문 비율 분석
- 내담자 저항 이후 상담자 대응 유형 분석
- 상담 흐름을 확인할 수 있는 타임라인 제공
- 회기별 분석 결과와 3회기 전체 피드백 제공

<br/>

---

<br/>

## 3. Service Flow

```text
로그인
  ↓
AI 내담자 선택 및 사례 확인
  ↓
1회기 상담
  ├─ 실시간 채팅
  └─ 30분 제한
  ↓
회기 종료
  ├─ 내담자 기억 생성 및 저장
  └─ 상담자 발화 분석
  ↓
축어록 및 분석 리포트 확인
  └─ 회기별 메모 작성
  ↓
2회기 상담
  └─ 이전 회기의 기억을 반영한 상담
  ↓
축어록 및 분석 리포트 확인
  ↓
3회기 상담
  ↓
3회기 전체 피드백 확인
```

<br/>

---

<br/>

## 4. System Architecture

```text
React
   │  발화 전송                ▲  내담자 응답 (SSE 스트리밍)
   ▼                          │
Spring Boot 
   ├─ 상담·회기 관리자 ─ 프롬프트 조립기 ─ AI 호출부 ──▶ Claude API
   ├─ 스트림 전송기 (SSE, 재연결·하트비트)
   ├─ [회기 종료 후 비동기] 회기 기억 생성기 / 발화 분석기 ──▶ Claude API
   └─ 리포트 계산기 (조회 시 계산)
   │
   ▼
PostgreSQL
```

<br/>

### 주요 처리 구조

- **상담 진행**: 프론트엔드에서 REST API로 발화를 전송하고, 백엔드에서 Claude API를 호출하여 생성한 응답을 SSE로 실시간 전달합니다.
- **회기 종료**: 회기 종료 후 비동기 작업으로 내담자의 상담 기억을 생성하고 상담자 발화를 분석합니다.
- **리포트 조회**: 저장된 발화 분석 결과를 바탕으로 회기별 및 전체 상담 지표를 계산하여 제공합니다.

<br/>

---

<br/>

## 5. Tech Stack

### Frontend

- React 19.2, React Router 7.18
- TypeScript 6.0, Vite 8.3
- Tailwind CSS 4.3, Recharts 3.11, Framer Motion 14
- axios 1.20

### Backend

- Java 21
- Spring Boot 4.1.0
- Spring Data JPA, Spring Security, JWT
- SSE

### Database

- PostgreSQL 16

### Data & Evaluation

- Python
- pandas

### Deployment

- Docker
- Render (Backend, Database)
- Vercel (Frontend)

<br/>

---

<br/>

## 6. External Services & APIs

### Anthropic Claude API

`claude-opus-4-7`

AI 상담 시뮬레이션과 상담 분석을 위해 Anthropic Claude API를 활용합니다.

- **AI 내담자 응답 생성**: 내담자 유형과 사례, 이전 회기의 기억을 바탕으로 실시간 상담 응답 생성
- **회기 기억 생성**: 회기 종료 후 주요 대화 내용과 내담자의 정보 공개 단계, 상담자에 대한 인상 등을 구조화된 JSON으로 요약
- **상담자 발화 분류**: 상담자의 발화를 6가지 유형으로 분류
- **내담자 저항 구간 판정**: 상담 과정에서 내담자의 저항이 나타나는 구간을 분석

<br/>

---

<br/>

## 7. AI 내담자 설계 및 평가

### 내담자 설계 근거

실제 상담과 유사한 반응을 구현하기 위해 공개 상담 대화 데이터셋을 분석하여 AI 내담자의 반응 규칙을 설계했습니다.

- **AnnoMI**: 전문가 라벨이 포함된 상담 대화 133개
- **ESConv**: 정서 지지 대화 1,300개

두 데이터셋을 분석하여 상담 과정에서 나타나는 내담자의 반응 특성과 대화 패턴을 파악하고, 이를 AI 내담자의 유형별 반응 규칙 설계에 활용했습니다.

데이터 분석 스크립트와 데이터 출처 및 라이선스 정보는 [`persona-research/`](./persona-research)에서 확인할 수 있습니다.

<br/>

### 상담자 발화 분류 성능

상담자 발화 자동 분류 기능의 성능을 확인하기 위해 평가 데이터셋을 구성하고 유형별 F1 Score를 측정했습니다.

| 데이터셋 | 유형 평균 F1 | 평가 데이터 |
|---|---:|---|
| KMI (한국어) | **0.79** | 동기강화상담 이론 기반 합성 대화, 210개 발화 |
| AnnoMI (영어) | 0.60 | 전문가 라벨, 175개 발화, 인정 유형 제외 |

<br/>

- 평가 스크립트: [`backend/eval/speech_act_f1.py`](./backend/eval/speech_act_f1.py)

<br/>

---

<br/>

## 8. Team & Roles

| 이름 | 역할 |
|---|---|
| 이은효 | Frontend |
| Lyu Dongying | Frontend |
| 전채연 | Backend |

<br/>

---

<br/>

## 9. Project Structure

```text
didimdol/
├── backend/
│   ├── src/main/java/com/didimdol/
│   │   ├── domain/
│   │   │   ├── auth/          # 회원가입 / 로그인 / JWT
│   │   │   ├── member/        # 회원
│   │   │   ├── persona/       # 내담자 유형
│   │   │   ├── client/        # 내담자 사례
│   │   │   ├── counsel/       # 상담
│   │   │   ├── session/       # 회기, SSE 스트림, 회기 기억
│   │   │   ├── message/       # 메시지, AI 응답 생성, 태그 파싱
│   │   │   ├── speechact/     # 상담자 발화 분류
│   │   │   ├── highlight/     # 형광펜
│   │   │   ├── transcript/    # 축어록
│   │   │   └── report/        # 리포트, 전체 피드백
│   │   └── global/            # AI 클라이언트, SSE, 보안, 설정, 시드 데이터
│   ├── eval/                  # 발화 분류 F1 평가 스크립트
│   ├── docker-compose.yml     # 로컬 PostgreSQL
│   └── DEPLOY.md              # Render 배포 가이드
│
├── frontend/
│   └── src/
│       ├── pages/             # 홈, 내담자 선택, 상담, 축어록, 리포트, 기록
│       ├── components/
│       ├── hooks/             # SSE 스트림 등
│       └── api/
│
├── persona-research/          # 내담자 설계용 데이터 분석 스크립트
├── meeting-log.md             # 회의록
└── README.md
```

<br/>

---

<br/>

## 10. Environment Variables

### Backend (`backend/.env`)

```env
POSTGRES_DB=didimdol
POSTGRES_USER=didimdol
POSTGRES_PASSWORD=didimdol
ANTHROPIC_API_KEY=***
ANTHROPIC_MODEL=claude-opus-4-7
```

로컬 실행 시 DB 접속 정보(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)와 `JWT_SECRET`은 기본값이 설정되어 있어 별도 설정 없이 실행할 수 있습니다.

<br/>

### Frontend (`frontend/.env`)

```env
VITE_API_BASE_URL=http://localhost:8080
```

<br/>

---

<br/>

## 11. How to Run

### 0. 실행 환경 준비

- JDK 21
- Node.js
- Docker
- Anthropic API Key

<br/>

### 1. 프로젝트 클론

```bash
git clone https://github.com/team-capstone-reverdir-2026/didimdol.git
cd didimdol
```

<br/>

### 2. Backend 실행

```bash
cd backend
cp .env.example .env
```

`.env` 파일에 Anthropic API Key와 사용할 모델을 설정합니다.

```env
ANTHROPIC_API_KEY=***
ANTHROPIC_MODEL=claude-opus-4-7
```

PostgreSQL 실행 및 Spring Boot 서버 실행:

```bash
docker compose up -d postgres
./gradlew bootRun
```

Backend 서버는 `http://localhost:8080`에서 실행됩니다.

처음 실행하면 내담자 유형과 사례 시드 데이터가 자동으로 등록됩니다.

<br/>

### 3. Frontend 실행

새 터미널에서 다음 명령어를 실행합니다.

```bash
cd frontend
npm install
npm run dev
```

Frontend 개발 서버는 `http://localhost:5173`에서 실행됩니다.

<br/>

### 4. 발화 분류 성능 평가 (선택)

```bash
export ANTHROPIC_API_KEY=***
export ANTHROPIC_MODEL=claude-opus-4-7

python backend/eval/speech_act_f1.py --split dev
```

평가 데이터(KMI, AnnoMI)는 최초 실행 시 자동으로 다운로드됩니다.

`--dry-run` 옵션을 사용하면 API 호출 없이 평가 표본만 확인할 수 있습니다.

<br/>

---

<br/>

## 12. Documentation

- [회의록 (meeting-log.md)](./meeting-log.md)

<br/>

---

<br/>

<p align="center">
  <b>디딤돌</b><br/>
  상담 수련생의 첫 상담을 위한 연습의 시작
</p>
