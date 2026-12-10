package kunuz.uz.api.exceptions.handler;

import io.jsonwebtoken.JwtException;
import kunuz.uz.api.exceptions.*;
import kunuz.uz.api.exceptions.category.CategoryExistsException;
import kunuz.uz.api.exceptions.category.CategoryNotFoundException;
import kunuz.uz.api.exceptions.profile.PasswordMismatchException;
import kunuz.uz.api.exceptions.profile.ProfileExistsException;
import kunuz.uz.api.exceptions.profile.ProfileNotFoundException;
import kunuz.uz.api.exceptions.region.RegionExistsException;
import kunuz.uz.api.exceptions.region.RegionNotFoundException;
import kunuz.uz.api.exceptions.section.SectionExistsException;
import kunuz.uz.api.exceptions.section.SectionNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.sql.SQLException;
import java.util.*;

@ControllerAdvice
@Slf4j
public class ExceptionHandlerClass extends ResponseEntityExceptionHandler {
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());

        List<String> errors = new LinkedList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.add(fieldError.getDefaultMessage());
        }
        body.put("errors", errors);
        return new ResponseEntity<>(body, headers, status);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMissingPathVariable(MissingPathVariableException ex,
                                                                         HttpHeaders headers,
                                                                         HttpStatusCode status,
                                                                         WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());
        body.put("errors", ex.getMessage());
        return new ResponseEntity<>(body, headers, status);
    }

    protected @Nullable ResponseEntity<Object> handleNoResourceFoundException( NoResourceFoundException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());
        body.put("errors", ex.getMessage());
        return new ResponseEntity<>(body, headers, status);
    }

    protected @Nullable ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex,
                                                                             HttpHeaders headers,
                                                                             HttpStatusCode status,
                                                                             WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());
        body.put("errors", ex.getMessage());
        return new ResponseEntity<>(body, headers, status);
    }


    @ExceptionHandler(value = IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = EmptyFileException.class)
    public ResponseEntity<Object> handleEmptyFileException(EmptyFileException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = AttachFileNotFoundException.class)
    public ResponseEntity<Object> handleAttachFileNotFoundException(AttachFileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<Object> handleAnyRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<Object> handleAnyException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @ExceptionHandler(value = TooManyRequestException.class)
    public ResponseEntity<Object> handleTooManyRequestException(TooManyRequestException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage());
    }


    @ExceptionHandler(InvalidJwtException.class)
    public ResponseEntity<Object> handleInvalidJwtException(InvalidJwtException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Object> handleJwtException(JwtException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(UsernameNotFoundException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDeniedException(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
    }

    @ExceptionHandler(AppBadException.class)
    public ResponseEntity<String> handleAppBadException(AppBadException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(PasswordMismatchException.class)
    public ResponseEntity<String> handlePasswordMismatchException(PasswordMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(value = UnauthorizedProfileException.class)
    public ResponseEntity<Object> handleUnauthorizedProfileException(UnauthorizedProfileException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
    }

    @ExceptionHandler(value = AccessForbiddenException.class)
    public ResponseEntity<Object> handleAccessForbiddenException(AccessForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(value = ArticleNotFoundException.class)
    public ResponseEntity<Object> handleArticleNotFoundException(ArticleNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = ProfileExistsException.class)
    public ResponseEntity<Object> handleProfileExistsException(ProfileExistsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = ProfileNotFoundException.class)
    public ResponseEntity<Object> handleProfileNotFoundException(ProfileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = CategoryNotFoundException.class)
    public ResponseEntity<Object> handleCategoryNotFoundException(CategoryNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(value = RegionNotFoundException.class)
    public ResponseEntity<Object> handleRegionNotFoundException(RegionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
    @ExceptionHandler(value = SectionNotFoundException.class)
    public ResponseEntity<Object> handleSectionNotFoundException(SectionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
    /*@ExceptionHandler(value = CategoryNotFoundException.class)
    public ResponseEntity<Object> handleCategoryNotFoundException(CategoryNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }*/
    @ExceptionHandler(value = RegionExistsException.class)
    public ResponseEntity<Object> handleRegionExistsException(RegionExistsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
    @ExceptionHandler(value = SectionExistsException.class)
    public ResponseEntity<Object> handleSectionExistsException(SectionExistsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
    @ExceptionHandler(value = CategoryExistsException.class)
    public ResponseEntity<Object> handleCategoryExistsException(CategoryExistsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());

        Class<?> requiredType = ex.getRequiredType();
        String parameter = "param";

        if (ex instanceof MethodArgumentTypeMismatchException) {
            parameter = ((MethodArgumentTypeMismatchException) ex).getName();
        }

        if (requiredType != null && requiredType.equals(UUID.class)) {
            body.put("error", String.format("Invalid UUID parameter was passed %s", parameter));
        } else {
            body.put("error", String.format("Invalid value formate was given for parameter %s", parameter));
        }

        return new ResponseEntity<>(body, headers, status);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", status.value());

        Throwable cause = ex.getCause();

        if (cause instanceof InvalidFormatException) {
            if (((InvalidFormatException) cause).getTargetType().isEnum()) {
                InvalidFormatException exception = (InvalidFormatException) cause;
                StringBuilder error = new StringBuilder(200);
                error.append("Invalid value (")
                        .append(exception.getValue())
                        .append(") values allowed: ");

                Object[] allowedConstants = exception.getTargetType().getEnumConstants();
                error.append(Arrays.toString(allowedConstants));
                body.put("error", error);
                return new ResponseEntity<>(body, headers, status);
            }
        }

        body.put("error", "Malformed or unreadable json body");
        return new ResponseEntity<>(body, headers, status);
    }


    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        Throwable rootCause = ex.getMostSpecificCause();

        if(rootCause instanceof SQLException slqEx){
            String errCode = slqEx.getSQLState();
            log.warn("Data integrity violation exception: {}", errCode);
            return switch (errCode){
                case null -> ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Database connection unavailable"));
                case "23514"-> // check constraint violation
                        ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("timestamp", new Date(),"status", HttpStatus.BAD_REQUEST, "error", "Data integrity error"));
                case "23505"->//unique constraint violation
                        ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("timestamp", new Date(), "status", HttpStatus.INTERNAL_SERVER_ERROR, "error", "Duplicate entry"));
                case "23503"->//foreign key constraint violation
                        ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("timestamp", new Date(), "status", HttpStatus.INTERNAL_SERVER_ERROR, "error", "Data integrity error"));
                default->
                        ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Database error occurred"));
            };
        }
        log.warn("Data integrity violation exception");

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Unexpected error occurred"));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Object> handleDataAccessException(DataAccessException ex) {
        Throwable rootCause = ex.getMostSpecificCause();

        if(rootCause instanceof SQLException slqEx){
            String errCode = slqEx.getSQLState();
            log.warn("Data access violation exception: {}", errCode);
            return switch (errCode){
                case null -> ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Database connection unavailable"));
                case "P0011"-> ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("timestamp", new Date(),"status", HttpStatus.BAD_REQUEST, "error", "Invalid reaction type"));
                case "P0012"->
                    ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                                    .body(Map.of("timestamp", new Date(), "status", HttpStatus.NOT_FOUND, "error", "User or article not found"));
                default->
                    ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                    .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Database error occurred"));
            };
        }

        log.warn("Data access violation exception {}", ex.getMostSpecificCause().getCause().getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("timestamp", new Date(),"status", HttpStatus.INTERNAL_SERVER_ERROR,"error", "Unexpected error occurred"));

    }



}
