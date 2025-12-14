package th.or.bdi.fund.exception;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.RequiredArgsConstructor;

import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseExceptionResponse;
import th.or.bdi.fund.exception.base.BaseForbiddenException;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.exception.base.BaseUnauthorizedException;

@RestControllerAdvice
@RequiredArgsConstructor
public class ControllerAdvice {

    private final MessageSource messageSource;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseExceptionResponse> handlerException(Exception ex) {
        ex.printStackTrace();

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (ex instanceof BaseBadRequestException) {
            status = HttpStatus.BAD_REQUEST;
        } else if (ex instanceof BaseNotFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof BaseUnauthorizedException) {
            status = HttpStatus.UNAUTHORIZED;
        } else if (ex instanceof BaseForbiddenException) {
            status = HttpStatus.FORBIDDEN;
        } else if (ex instanceof BadCredentialsException) {
            status = HttpStatus.UNAUTHORIZED;
        } else if (ex instanceof org.springframework.security.authentication.AccountStatusException) {
            status = HttpStatus.UNAUTHORIZED;
        }
        Locale locale = LocaleContextHolder.getLocale();
        BaseExceptionResponse response = BaseExceptionResponse.builder()
                .errorCode(status.value())
                .message(status.name())
                .errors(Arrays.asList(resolveExceptionError(ex, locale)))
                .build();

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex) {
        ex.printStackTrace();
        BindingResult bindingResult = ex.getBindingResult();
        List<String> errorMessages = new ArrayList<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errorMessages.add(error.getDefaultMessage());
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;

        Locale locale = LocaleContextHolder.getLocale();
        List<String> localizedErrors = new ArrayList<>();
        for (String err : errorMessages) {
            localizedErrors.add(resolveErrorMessage(err, locale));
        }
        BaseExceptionResponse response = BaseExceptionResponse.builder()
                .errorCode(status.value())
                .message("Validation Errors")
                .errors(localizedErrors)
                .build();
        return ResponseEntity.status(status).body(response);
    }

    private String resolveErrorMessage(String codeOrMessage, Locale locale) {
        if (codeOrMessage == null || codeOrMessage.isBlank()) {
            return null;
        }
        return messageSource.getMessage(codeOrMessage, null, codeOrMessage, locale);
    }

    private String resolveExceptionError(Exception ex, Locale locale) {
        if (ex instanceof BaseNotFoundException) {
            BaseNotFoundException bnf = (BaseNotFoundException) ex;
            String code = bnf.getMessage();
            Object[] args = bnf.getArgs();
            if (args != null && args.length > 0) {
                String[] asStrings = new String[args.length];
                for (int i = 0; i < args.length; i++) {
                    asStrings[i] = String.valueOf(args[i]);
                }
                return messageSource.getMessage(code, asStrings, code, locale);
            }
            return messageSource.getMessage(code, null, code, locale);
        } else if (ex instanceof BaseBadRequestException) {
            BaseBadRequestException bre = (BaseBadRequestException) ex;
            String code = bre.getMessage();
            Object[] args = bre.getArgs();
            if (args != null && args.length > 0) {
                String[] asStrings = new String[args.length];
                for (int i = 0; i < args.length; i++) {
                    asStrings[i] = String.valueOf(args[i]);
                }
                return messageSource.getMessage(code, asStrings, code, locale);
            }
            return messageSource.getMessage(code, null, code, locale);
        } else if (ex instanceof BaseUnauthorizedException) {
            BaseUnauthorizedException ue = (BaseUnauthorizedException) ex;
            String code = ue.getMessage();
            Object[] args = ue.getArgs();
            if (args != null && args.length > 0) {
                String[] asStrings = new String[args.length];
                for (int i = 0; i < args.length; i++) {
                    asStrings[i] = String.valueOf(args[i]);
                }
                return messageSource.getMessage(code, asStrings, code, locale);
            }
            return messageSource.getMessage(code, null, code, locale);
        } else if (ex instanceof BaseForbiddenException) {
            BaseForbiddenException fe = (BaseForbiddenException) ex;
            String code = fe.getMessage();
            Object[] args = fe.getArgs();
            if (args != null && args.length > 0) {
                String[] asStrings = new String[args.length];
                for (int i = 0; i < args.length; i++) {
                    asStrings[i] = String.valueOf(args[i]);
                }
                return messageSource.getMessage(code, asStrings, code, locale);
            }
            return messageSource.getMessage(code, null, code, locale);
        } else if (ex instanceof BaseInternalServerErrorException) {
            BaseInternalServerErrorException ise = (BaseInternalServerErrorException) ex;
            String code = ise.getMessage();
            Object[] args = ise.getArgs();
            if (args != null && args.length > 0) {
                String[] asStrings = new String[args.length];
                for (int i = 0; i < args.length; i++) {
                    asStrings[i] = String.valueOf(args[i]);
                }
                return messageSource.getMessage(code, asStrings, code, locale);
            }
            return messageSource.getMessage(code, null, code, locale);
        }
        return resolveErrorMessage(ex.getMessage(), locale);
    }

}
