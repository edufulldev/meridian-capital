package edu.fulldev.meridian_capital.presentation.exception;

import edu.fulldev.meridian_capital.domain.exception.DuplicateInvestorException;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorException;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorStatusException;
import edu.fulldev.meridian_capital.domain.exception.InvestorNotFoundException;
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
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(InvestorNotFoundException.class)
    public ProblemDetail handleNotFound(InvestorNotFoundException ex) {

        return buildProblem(
                HttpStatus.NOT_FOUND,
                "Investidor não encontrado",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateInvestorException.class)
    public ProblemDetail handleDuplicate(DuplicateInvestorException ex) {

        return buildProblem(
                HttpStatus.CONFLICT,
                "Investidor duplicado",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidInvestorException.class)
    public ProblemDetail handleInvalidInvestor(InvalidInvestorException ex) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Investidor inválido",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidInvestorStatusException.class)
    public ProblemDetail handleInvalidStatus(InvalidInvestorStatusException ex) {

        return buildProblem(
                HttpStatus.CONFLICT,
                "Transição de status inválida",
                ex.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));
        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Existem campos inválidos na requisição");

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Valor inválido para o parâmetro: " + ex.getName()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleInvalidJson(HttpMessageNotReadableException ex) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "JSON malformado ou valor incompatível"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {

        log.warn("Violação de integridade na persistência");

        return buildProblem(
                HttpStatus.CONFLICT,
                "Conflito de integridade",
                "A operação viola uma restrição do banco de dados"
        );
    }

    private ProblemDetail buildProblem(HttpStatus status, String title, String detail) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setProperty("timestamp", OffsetDateTime.now());

        return problem;

    }
}
