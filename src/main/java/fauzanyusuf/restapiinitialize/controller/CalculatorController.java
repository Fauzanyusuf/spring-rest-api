package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.CalculatorResponse;
import fauzanyusuf.restapiinitialize.service.CalculatorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Calculator")
@RestController
@RequestMapping("/calculator")
public class CalculatorController {

  private final CalculatorService service;

  public CalculatorController(CalculatorService service) {
    this.service = service;
  }

  @GetMapping("/simple/{input}")
  CalculatorResponse simpleCalculator(@PathVariable String input) {
    return new CalculatorResponse(service.calculateSimple(input));
  }

  @GetMapping("/math/{input}")
  CalculatorResponse mathCalculator(@PathVariable String input) {
    return new CalculatorResponse(service.calculateMath(input));
  }
}
