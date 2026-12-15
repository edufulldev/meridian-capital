package edu.dev.marketservice.presentation.exception;

import edu.dev.marketservice.domain.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler({AssetNotFoundException.class, QuoteNotFoundException.class})
    public ProblemDetail handleNotFound(DomainException exception) {

        return createProblem(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                exception.getMessage()
        );
    }

    @ExceptionHandler({DuplicateAssetException.class, DuplicateQuoteException.class})
    public ProblemDetail handleDuplicate(DomainException exception) {

        return createProblem(
                HttpStatus.CONFLICT,
                "Registro duplicado",
                exception.getMessage()
        );
    }

    @ExceptionHandler({
            InvalidAssetException.class,
            InvalidQuoteException.class
    })
    public ProblemDetail handleInvalidData(DomainException exception) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidAssetStatusException.class)
    public ProblemDetail handleInvalidStatus(InvalidAssetStatusException exception) {

        return createProblem(
                HttpStatus.CONFLICT,
                "Status inválido",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                                error.getField(), error.getDefaultMessage())
                );

        ProblemDetail problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Um ou mais campos possuem valores inválidos"
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Valor inválido para o parâmetro: "
                        + exception.getName()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException exception) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "O corpo da requisição contém dados inválidos"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException exception) {

        log.warn("Violação de integridade de dados no Market Service");

        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de integridade",
                "A operação viola uma restrição de integridade dos dados"
        );
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            String title,
            String detail) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setProperty("timestamp", OffsetDateTime.now(ZoneOffset.UTC));

        return problem;
    }
}
