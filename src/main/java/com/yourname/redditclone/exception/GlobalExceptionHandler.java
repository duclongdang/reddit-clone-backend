package com.yourname.redditclone.exception;

import com.yourname.redditclone.dto.response.ApiResponse;
import com.yourname.redditclone.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private static final Map<String, Integer> CONSTRAINT_PRIORITY =
      Map.of(
          "NotNull",
          0,
          "NotBlank",
          0,
          "NotEmpty",
          0,
          "Size",
          1,
          "Min",
          1,
          "Max",
          1,
          "Email",
          2,
          "Pattern",
          3);

  @ExceptionHandler(BusinessException.class)
  ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex, HttpServletRequest req) {
    ErrorCode code = ex.getErrorCode();
    log.warn("Business error {} at {} {}", code, req.getMethod(), req.getRequestURI());
    ErrorResponse err = new ErrorResponse(code.name(), code.getMessage());
    return ResponseEntity.status(code.getStatus()).body(ApiResponse.error(err));
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<ApiResponse<Void>> handleNotFound(
      ResourceNotFoundException ex, HttpServletRequest req) {
    ErrorResponse err = new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(err));
  }

  @ExceptionHandler(DuplicateVoteException.class)
  ResponseEntity<ApiResponse<Void>> handleDuplicateVote(
      DuplicateVoteException ex, HttpServletRequest req) {
    ErrorResponse err = new ErrorResponse("DUPLICATE_VOTE", ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(err));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex, HttpServletRequest req) {
    log.error("Unhandled error at {} {}", req.getMethod(), req.getRequestURI(), ex);
    ErrorResponse err = new ErrorResponse("INTERNAL_ERROR", "Unexpected error");
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(err));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiResponse<Void>> handleValidationForm(MethodArgumentNotValidException ex) {

    Map<String, String> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.groupingBy(
                    FieldError::getField,
                    LinkedHashMap::new,
                    Collectors.collectingAndThen(
                        Collectors.minBy(
                            Comparator.comparingInt(
                                e -> CONSTRAINT_PRIORITY.getOrDefault(e.getCode(), 99))),
                        e -> e.map(FieldError::getDefaultMessage).orElse("Không hợp lệ"))));

    log.debug("Validation failed : {}", fieldErrors);

    ErrorResponse err = new ErrorResponse("VALIDATION_ERROR", "Dữ liệu không hợp lệ", fieldErrors);
    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(err));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException ex) {
    log.debug("Malformed request body {} ", ex.getMessage());
    ErrorResponse err = new ErrorResponse("MALFORMED_REQUEST", "Request body không hợp lệ");
    return ResponseEntity.badRequest().body(ApiResponse.error(err));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<ApiResponse<Void>> handleDataIntegrity(
      DataIntegrityViolationException ex, HttpServletRequest req) {
    log.warn(
        "Data integrity violation at {} {} :{}",
        req.getMethod(),
        req.getRequestURI(),
        ex.getMostSpecificCause().getMessage());
    ErrorResponse err = new ErrorResponse("CONFLICT", "Dữ liệu bị trùng hoặc không hợp lệ");
    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(err));
  }

  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<ApiResponse<Void>> handleResponseStatus(ResponseStatusException ex) {
    HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
    ErrorResponse err = new ErrorResponse(status.name(), ex.getReason());
    return ResponseEntity.status(status).body(ApiResponse.error(err));
  }
}
