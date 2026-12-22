package az.iktex.organization.structure.testders.exception;

import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.logging.TraceIdFilter;
import az.iktex.organization.structure.testders.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    // NotFound, AlreadyExists, Business, InvalidRequest
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBase(BaseException ex, HttpServletRequest request) {
        return build(request, ex, ex.getErrorCode(), Map.of(), ex.getArgs());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        // bir sahədə bir neçə xəta ola bilər, birincisini saxlayırıq
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return build(request, ex, ErrorCode.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<ErrorResponse> handleMalformed(Exception ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.MALFORMED_REQUEST, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        return build(request, ex, ErrorCode.TYPE_MISMATCH, Map.of(), ex.getName(), String.valueOf(ex.getValue()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex,
                                                                HttpServletRequest request) {
        return build(request, ex, ErrorCode.MISSING_PARAMETER, Map.of(), ex.getParameterName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        return build(request, ex, ErrorCode.METHOD_NOT_SUPPORTED, Map.of(), ex.getMethod());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleUrlNotFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.URL_NOT_FOUND, Map.of(), request.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex,
                                                             HttpServletRequest request) {
        return build(request, ex, ErrorCode.DATA_INTEGRITY_VIOLATION, Map.of());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyFailureException ex,
                                                           HttpServletRequest request) {
        return build(request, ex, ErrorCode.CONCURRENT_MODIFICATION, Map.of());
    }

    // SERIALIZABLE xətası COMMIT-də gələndə
    @ExceptionHandler({JpaSystemException.class, TransactionSystemException.class})
    public ResponseEntity<ErrorResponse> handleCommitFailure(Exception ex, HttpServletRequest request) {
        ErrorCode errorCode = SerializationFailure.matches(ex)
                ? ErrorCode.CONCURRENT_MODIFICATION
                : ErrorCode.INTERNAL_ERROR;
        return build(request, ex, errorCode, Map.of());
    }

    @ExceptionHandler(IllegalTransactionStateException.class)
    public ResponseEntity<ErrorResponse> handleNoTransaction(IllegalTransactionStateException ex,
                                                             HttpServletRequest request) {
        return build(request, ex, ErrorCode.TRANSACTION_REQUIRED, Map.of());
    }

    // Login: istifadəçi yoxdursa da, şifrə səhvdirsə də eyni cavab, mövcud username-ləri tapmaq olmasın
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_BAD_CREDENTIALS, Map.of());
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(DisabledException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCOUNT_DISABLED, Map.of());
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLocked(LockedException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCOUNT_LOCKED, Map.of());
    }

    // @PreAuthorize-in atdığı AuthorizationDeniedException da bura düşür
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCESS_DENIED, Map.of());
    }

    // Qalan hər şey. Detallar yalnız loga yazılır
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.INTERNAL_ERROR, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpServletRequest request, Exception ex, ErrorCode errorCode,
                                                Map<String, String> errors, Object... args) {
        HttpStatus status = errorCode.getStatus();
        logError(request, ex, errorCode, errors, args);

        String key = errorCode.getMessageKey();
        // Security filter-indən gələn xətada DispatcherServlet hələ işləməyib və LocaleContextHolder boşdur,
        // ona görə dili sorğudan özümüz götürürük
        String message = messageSource.getMessage(key, args, key, localeResolver.resolveLocale(request));
        return ResponseEntity.status(status).body(new ErrorResponse(
                status.value(), errorCode.getCode(), message, errors, MDC.get(TraceIdFilter.MDC_KEY), LocalDateTime.now()));
    }

    // 4xx - WARN, stack trace-siz. 5xx - ERROR, stack trace ilə
    private void logError(HttpServletRequest request, Exception ex, ErrorCode errorCode,
                          Map<String, String> errors, Object... args) {
        String text = "Request failed: %s %s -> %d %s (%s) [%s] args=%s errors=%s".formatted(
                request.getMethod(), request.getRequestURI(), errorCode.getStatus().value(), errorCode.getCode(),
                errorCode.getMessageKey(), ex.getClass().getSimpleName(), Arrays.toString(args), errors);
        if (errorCode.getStatus().is5xxServerError()) {
            log.error("{}", text, ex);
        } else {
            log.warn("{}", text);
        }
    }
}
