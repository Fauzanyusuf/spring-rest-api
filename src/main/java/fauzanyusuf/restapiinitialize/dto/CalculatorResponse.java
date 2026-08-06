package fauzanyusuf.restapiinitialize.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(name = "CalculatorResponse")
public record CalculatorResponse(@Schema(description = "Calculator Result") BigDecimal result) {}
