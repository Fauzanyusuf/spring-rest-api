package fauzanyusuf.restapiinitialize.service;

import fauzanyusuf.restapiinitialize.exception.DivisionByZeroException;
import fauzanyusuf.restapiinitialize.exception.InvalidExpressionException;
import fauzanyusuf.restapiinitialize.model.MathToken;
import fauzanyusuf.restapiinitialize.model.MathTokenType;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

  private final MathExpressionParser parser;

  public CalculatorService(MathExpressionParser parser) {
    this.parser = parser;
  }

  public BigDecimal calculateSimple(String input) {
    String[] tokens = input.replaceAll("\\s+", "").split("(?<=[+\\-*/])|(?=[+\\-*/])");

    BigDecimal result = new BigDecimal(tokens[0]);

    for (int index = 1; index < tokens.length; index += 2) {
      result = calculate(result, tokens[index].charAt(0), new BigDecimal(tokens[index + 1]));
    }

    return result;
  }

  public BigDecimal calculateMath(String input) {
    List<MathToken> tokens = parser.parse(input);
    return evaluate(tokens);
  }

  private BigDecimal evaluate(List<MathToken> tokens) {
    Deque<BigDecimal> numbers = new ArrayDeque<>();
    Deque<MathToken> operators = new ArrayDeque<>();

    for (MathToken token : tokens) {
      switch (token.type()) {
        case NUMBER -> numbers.push(new BigDecimal(token.value()));
        case LEFT_PAREN -> operators.push(token);
        case RIGHT_PAREN -> {
          while (operators.peek().type() != MathTokenType.LEFT_PAREN) {
            applyTopOperator(numbers, operators);
          }
          operators.pop();
        }
        case OPERATOR -> {
          while (!operators.isEmpty()
              && operators.peek().type() == MathTokenType.OPERATOR
              && precedence(operators.peek().value().charAt(0))
                  >= precedence(token.value().charAt(0))) {
            applyTopOperator(numbers, operators);
          }
          operators.push(token);
        }
      }
    }

    while (!operators.isEmpty()) {
      applyTopOperator(numbers, operators);
    }

    if (numbers.size() != 1) {
      throw new InvalidExpressionException("expression is incomplete");
    }

    return numbers.pop();
  }

  private void applyTopOperator(Deque<BigDecimal> numbers, Deque<MathToken> operators) {
    if (numbers.size() < 2 || operators.isEmpty()) {
      throw new InvalidExpressionException("expression is incomplete");
    }

    BigDecimal right = numbers.pop();
    BigDecimal left = numbers.pop();
    MathToken operator = operators.pop();
    numbers.push(calculate(left, operator.value().charAt(0), right));
  }

  private BigDecimal calculate(BigDecimal left, char operator, BigDecimal right) {
    if (operator == '+') return left.add(right);
    if (operator == '-') return left.subtract(right);
    if (operator == '*') return left.multiply(right);
    if (operator == '/') {
      if (right.signum() == 0) {
        throw new DivisionByZeroException("division by zero is not allowed");
      }
      return left.divide(right, MathContext.DECIMAL32);
    }

    throw new InvalidExpressionException("operator not yet implemented");
  }

  private int precedence(char operator) {
    return operator == '+' || operator == '-' ? 1 : 2;
  }
}
