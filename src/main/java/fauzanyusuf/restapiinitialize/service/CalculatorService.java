package fauzanyusuf.restapiinitialize.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayDeque;
import java.util.Deque;
import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

  public BigDecimal calculateSimple(String input) {
    String[] parts = input.replaceAll("\\s+", "").split("(?<=[+\\-*/])|(?=[+\\-*/])");

    BigDecimal result = new BigDecimal(parts[0]);

    for (int index = 1; index < parts.length; index += 2) {
      result = calculate(result, parts[index].charAt(0), new BigDecimal(parts[index + 1]));
    }

    return result;
  }

  public BigDecimal calculateMath(String input) {
    Deque<BigDecimal> numbers = new ArrayDeque<>();
    Deque<Character> operators = new ArrayDeque<>();

    for (int index = 0; index < input.length(); ) {
      char current = input.charAt(index);

      if (Character.isWhitespace(current)) {
        index++;
      } else if (Character.isDigit(current)) {
        int start = index++;

        while (index < input.length() && Character.isDigit(input.charAt(index))) {
          index++;
        }

        numbers.push(new BigDecimal(input.substring(start, index)));
      } else if (current == '(') {
        operators.push(current);

        index++;
      } else if (current == ')') {
        while (operators.peek() != '(') {
          calculateTop(numbers, operators);
        }

        operators.pop();

        index++;
      } else {
        while (!operators.isEmpty()
            && operators.peek() != '('
            && precedence(operators.peek()) >= precedence(current)) {
          calculateTop(numbers, operators);
        }
        operators.push(current);
        index++;
      }
    }

    while (!operators.isEmpty()) {
      calculateTop(numbers, operators);
    }

    return numbers.pop();
  }

  private BigDecimal calculate(BigDecimal left, char operator, BigDecimal right) {
    if (operator == '+') return left.add(right);
    if (operator == '-') return left.subtract(right);
    if (operator == '*') return left.multiply(right);
    return left.divide(right, MathContext.DECIMAL32);
  }

  private void calculateTop(Deque<BigDecimal> numbers, Deque<Character> operators) {
    BigDecimal right = numbers.pop();
    BigDecimal left = numbers.pop();
    numbers.push(calculate(left, operators.pop(), right));
  }

  private int precedence(char operator) {
    return operator == '+' || operator == '-' ? 1 : 2;
  }
}
