package fauzanyusuf.restapiinitialize.service;

import fauzanyusuf.restapiinitialize.exception.InvalidExpressionException;
import fauzanyusuf.restapiinitialize.model.MathToken;
import fauzanyusuf.restapiinitialize.model.MathTokenType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MathExpressionParser {

  public List<MathToken> parse(String input) {
    List<MathToken> tokens = new ArrayList<>();
    boolean expectsOperand = true;
    boolean unaryMinus = false;
    int parenDepth = 0;

    for (int index = 0; index < input.length(); ) {
      char current = input.charAt(index);

      if (Character.isWhitespace(current)) {
        index++;
      } else if (Character.isDigit(current) || current == '.') {
        int start = index;
        boolean hasDigit = false;
        boolean hasDecimalPoint = false;

        while (index < input.length()
            && (Character.isDigit(input.charAt(index)) || input.charAt(index) == '.')) {
          if (input.charAt(index) == '.') {
            if (hasDecimalPoint) {
              throw new InvalidExpressionException("invalid number: multiple decimal points");
            }
            hasDecimalPoint = true;
          } else {
            hasDigit = true;
          }
          index++;
        }

        if (!hasDigit) {
          throw new InvalidExpressionException("invalid number: missing digits");
        }

        BigDecimal number = new BigDecimal(input.substring(start, index));

        if (unaryMinus) {
          number = number.negate();
          unaryMinus = false;
        }

        tokens.add(new MathToken(MathTokenType.NUMBER, number.toPlainString()));
        expectsOperand = false;
      } else if (current == '(') {
        if (unaryMinus) {
          throw new InvalidExpressionException("unary '-' is only allowed before a number");
        }
        tokens.add(new MathToken(MathTokenType.LEFT_PAREN, "("));
        expectsOperand = true;
        parenDepth++;
        index++;
      } else if (current == ')') {
        if (unaryMinus || parenDepth == 0) {
          throw new InvalidExpressionException("unbalanced parentheses");
        }
        tokens.add(new MathToken(MathTokenType.RIGHT_PAREN, ")"));
        expectsOperand = false;
        parenDepth--;
        index++;
      } else if (current == '-' || current == '+' || current == '*' || current == '/') {
        if (expectsOperand) {
          if (current == '+') {
            throw new InvalidExpressionException("unary '+' is not supported");
          }
          if (unaryMinus) {
            throw new InvalidExpressionException("multiple unary '-' are not supported");
          }
          unaryMinus = true;
        } else {
          tokens.add(new MathToken(MathTokenType.OPERATOR, String.valueOf(current)));
          expectsOperand = true;
        }
        index++;
      } else {
        throw new InvalidExpressionException("unexpected character '" + current + "'");
      }
    }

    if (unaryMinus || parenDepth > 0) {
      throw new InvalidExpressionException("expression is incomplete");
    }

    return tokens;
  }
}
