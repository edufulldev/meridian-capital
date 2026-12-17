package edu.dev.orderservice.presentation.exception;

import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import edu.dev.orderservice.domain.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(
            ResourceNotFoundException ex) {

        return createProblem(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                ex.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public ProblemDetail handleValidation(
            ValidationException ex) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(
            ConflictException ex) {

        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de negócio",
                ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidArguments(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()));

        ProblemDetail problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                "Existem campos inválidos na solicitação");

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Valor inválido para o parâmetro: "
                        + ex.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleInvalidJson(
            HttpMessageNotReadableException ex) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                "JSON inválido",
                "Não foi possível interpretar a solicitação");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(
            DataIntegrityViolationException ex) {

        log.warn("Violação de integridade de dados", ex);

        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de integridade",
                "A operação viola uma restrição de dados");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLocking(
            OptimisticLockingFailureException ex) {

        log.warn("Conflito de atualização concorrente", ex);

        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de concorrência",
                "A ordem foi modificada por outra operação");
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ProblemDetail handleResourceAccess(
            ResourceAccessException ex) {

        log.error("Falha de comunicação externa", ex);

        return createProblem(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Serviço indisponível",
                "Não foi possível concluir a comunicação "
                        + "com um serviço externo");
    }

    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleRestClient(
            RestClientException ex) {

        log.error("Erro na integração entre microsserviços", ex);

        return createProblem(
                HttpStatus.BAD_GATEWAY,
                "Erro de integração",
                "Falha na comunicação com um serviço externo");
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            String title,
            String detail) {

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);

        problem.setProperty(
                "timestamp",
                OffsetDateTime.now(ZoneOffset.UTC));

        return problem;
    }
}