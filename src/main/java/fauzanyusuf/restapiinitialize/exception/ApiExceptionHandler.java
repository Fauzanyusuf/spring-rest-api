package fauzanyusuf.restapiinitialize.exception;

import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

  @SuppressWarnings("unused")
  @ExceptionHandler(EmployeeNotFoundException.class)
  ProblemDetail handleEmployeeNotFound(EmployeeNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(OrderNotFoundException.class)
  ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(OrderConflictException.class)
  ProblemDetail handleOrderConflict(OrderConflictException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(UnsupportedSortPropertyException.class)
  ProblemDetail handleUnsupportedSortProperty(UnsupportedSortPropertyException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(DivisionByZeroException.class)
  ProblemDetail handleDivisionByZero(DivisionByZeroException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(InvalidExpressionException.class)
  ProblemDetail handleInvalidExpression(InvalidExpressionException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(PropertyReferenceException.class)
  ProblemDetail handlePropertyReference(PropertyReferenceException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @SuppressWarnings("unused")
  @ExceptionHandler(InvalidDataAccessApiUsageException.class)
  ProblemDetail handleInvalidDataAccessApiUsage(InvalidDataAccessApiUsageException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }
}
