package com.yourname.redditclone.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
  // ===== Auth =====
  EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email đã được sử dụng"),
  INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng"),
  USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "Username đã được sử dụng"),

  // ===== Post =====
  POST_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy bài viết"),

  // ===== Vote =====
  DUPLICATE_VOTE(HttpStatus.CONFLICT, "Bạn đã vote bài viết này");

  private final HttpStatus status;
  private final String message;

  ErrorCode(HttpStatus status, String message) {
    this.status = status;
    this.message = message;
  }

  public HttpStatus getStatus() { // ← getter
    return status;
  }

  public String getMessage() {
    return message;
  }
}
