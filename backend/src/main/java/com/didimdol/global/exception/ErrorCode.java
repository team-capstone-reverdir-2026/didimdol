package com.didimdol.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증 정보가 유효하지 않습니다."),
    DUPLICATE_USERNAME(HttpStatus.CONFLICT, "이미 존재하는 아이디입니다."),
    INVALID_CREDENTIALS(HttpStatus.BAD_REQUEST, "아이디 또는 비밀번호가 올바르지 않습니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "리프레시 토큰이 유효하지 않습니다."),
    CLIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "내담자를 찾을 수 없습니다."),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청 값입니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "권한이 없습니다."),
    COUNSEL_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 상담을 찾을 수 없습니다."),
    COUNSEL_NOT_COMPLETED(HttpStatus.CONFLICT, "아직 모든 회기가 종료되지 않은 상담입니다."),
    COUNSEL_ANALYZING(HttpStatus.CONFLICT, "아직 분석 중인 상담입니다. 잠시 후 다시 확인해 주세요."),
    COUNSEL_ALREADY_COMPLETED(HttpStatus.CONFLICT, "이미 모든 회기가 종료된 상담입니다."),
    PREVIOUS_SESSION_NOT_COMPLETED(HttpStatus.CONFLICT, "이전 회기가 아직 종료되지 않았습니다."),
    SESSION_NOT_IN_PROGRESS(HttpStatus.CONFLICT, "이미 종료된 회기입니다."),
    CLIENT_RESPONDING(HttpStatus.CONFLICT, "내담자가 응답 중입니다. 잠시 후 다시 시도해주세요."),
    SESSION_TIME_EXCEEDED(HttpStatus.CONFLICT, "상담 시간(30분)이 종료되었습니다."),
    DUPLICATE_REQUEST(HttpStatus.CONFLICT, "동일한 요청이 동시에 처리되었습니다. 다시 시도해주세요."),
    MESSAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 메시지를 찾을 수 없습니다."),
    HIGHLIGHT_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 하이라이트를 찾을 수 없습니다."),
    AI_HIGHLIGHT_NOT_DELETABLE(HttpStatus.CONFLICT, "AI가 표시한 하이라이트는 삭제할 수 없습니다."),
    TRANSCRIPT_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 축어록을 찾을 수 없습니다."),
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 리포트를 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String message;
}
