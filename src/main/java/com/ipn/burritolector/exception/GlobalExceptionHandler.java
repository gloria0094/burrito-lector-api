package com.ipn.burritolector.exception;

import com.ipn.burritolector.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> api(ApiException ex) {
        return construir(ex.getStatus().value(), ex.getMessage(), null);
    }

    @ExceptionHandler(BindException.class) // incluye MethodArgumentNotValidException
    public ResponseEntity<ApiError> validacion(BindException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return construir(400, "Hay errores de validación", errores);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> cuerpoInvalido(HttpMessageNotReadableException ex) {
        return construir(400, "El cuerpo de la solicitud no es válido", null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> archivoGrande(MaxUploadSizeExceededException ex) {
        return construir(413, "El archivo excede el tamaño máximo permitido (5 MB)", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> general(Exception ex) {
        // Excepciones estándar de Spring MVC (404, 405, 415...) ya traen su código HTTP
        if (ex instanceof ErrorResponse er) {
            return construir(er.getStatusCode().value(), String.valueOf(er.getBody().getDetail()), null);
        }
        log.error("Error no controlado", ex);
        return construir(500, "Error interno del servidor", null);
    }

    private ResponseEntity<ApiError> construir(int status, String mensaje, Map<String, String> errores) {
        return ResponseEntity.status(HttpStatus.valueOf(status))
                .body(new ApiError(Instant.now(), status, mensaje, errores));
    }
}
