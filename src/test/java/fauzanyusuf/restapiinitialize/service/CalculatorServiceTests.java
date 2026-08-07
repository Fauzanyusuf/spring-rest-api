package fauzanyusuf.restapiinitialize.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fauzanyusuf.restapiinitialize.exception.DivisionByZeroException;
import fauzanyusuf.restapiinitialize.exception.InvalidExpressionException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CalculatorServiceTests {

  private CalculatorService service;

  @BeforeEach
  void setUp() {
    service = new CalculatorService(new MathExpressionParser());
  }

  @Test
  void mathAppliesOperatorPrecedence() {
    assertEquals(new BigDecimal("14"), service.calculateMath("2 + 3 * 4"));
  }

  @Test
  void mathEvaluatesLeftToRightInsideParentheses() {
    assertEquals(new BigDecimal("20"), service.calculateMath("(2 + 3) * 4"));
  }

  @Test
  void mathHandlesDecimalInput() {
    assertEquals(new BigDecimal("4.25"), service.calculateMath("2.5 + 1.75"));
  }

  @Test
  void mathHandlesDecimalWithoutLeadingDigit() {
    assertEquals(new BigDecimal("0.75"), service.calculateMath(".5 + .25"));
  }

  @Test
  void mathHandlesLeadingUnaryMinus() {
    assertEquals(new BigDecimal("1"), service.calculateMath("-2 + 3"));
  }

  @Test
  void mathHandlesUnaryMinusAfterOperator() {
    assertEquals(new BigDecimal("-6"), service.calculateMath("2 * -3"));
  }

  @Test
  void mathHandlesSubtractingNegativeNumber() {
    assertEquals(new BigDecimal("5"), service.calculateMath("2 - -3"));
  }

  @Test
  void mathHandlesUnaryMinusInsideParentheses() {
    assertEquals(new BigDecimal("-6"), service.calculateMath("(-2) * 3"));
  }

  @Test
  void mathRejectsDivisionByZero() {
    assertThrows(DivisionByZeroException.class, () -> service.calculateMath("10 / 0"));
  }

  @Test
  void mathRejectsMultipleUnaryMinus() {
    assertThrows(InvalidExpressionException.class, () -> service.calculateMath("--2"));
  }

  @Test
  void mathRejectsTrailingOperator() {
    assertThrows(InvalidExpressionException.class, () -> service.calculateMath("2 +"));
  }

  @Test
  void mathRejectsUnbalancedParentheses() {
    assertThrows(InvalidExpressionException.class, () -> service.calculateMath("(2 + 3"));
  }

  @Test
  void mathRejectsUnknownCharacter() {
    assertThrows(InvalidExpressionException.class, () -> service.calculateMath("2 + abc"));
  }

  @Test
  void mathRejectsEmptyExpression() {
    assertThrows(InvalidExpressionException.class, () -> service.calculateMath(""));
  }
}
