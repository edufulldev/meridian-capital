package edu.dev.portfolioservice.presentation.exception;

import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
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

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(
            ResourceNotFoundException exception
    ) {

        return createProblem(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                exception.getMessage()
        );
    }

    @ExceptionHandler(ValidationException.class)
    public ProblemDetail handleValidation(
            ValidationException exception
    ) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                exception.getMessage()
        );
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(
            ConflictException exception
    ) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de negócio",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidRequest(
            MethodArgumentNotValidException exception
    ) {

        var errors = new LinkedHashMap<String, String>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        var problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Existem campos inválidos na requisição"
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Valor inválido para: " + exception.getName()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(
            HttpMessageNotReadableException exception
    ) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "JSON inválido",
                "Não foi possível interpretar a requisição"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(
            DataIntegrityViolationException exception
    ) {
        log.warn("Violação de integridade no Portfolio Service");

        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de integridade",
                "A operação viola uma restrição do banco de dados"
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(
            OptimisticLockingFailureException exception
    ) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Conflito de concorrência",
                "O recurso foi alterado por outra operação"
        );
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ProblemDetail handleServiceUnavailable(
            ResourceAccessException exception
    ) {
        log.warn("Falha de comunicação com serviço externo");

        return createProblem(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Serviço indisponível",
                "Não foi possível acessar um serviço dependente"
        );
    }

    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleRestClient(
            RestClientException exception
    ) {
        log.warn("Erro na integração REST");

        return createProblem(
                HttpStatus.BAD_GATEWAY,
                "Erro de integração",
                "Falha na comunicação com um serviço externo"
        );
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            String title,
            String detail
    ) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty(
                "timestamp",
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        return problem;
    }
}
