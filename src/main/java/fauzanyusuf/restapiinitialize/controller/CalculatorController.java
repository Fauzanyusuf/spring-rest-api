package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.CalculatorResponse;
import fauzanyusuf.restapiinitialize.service.CalculatorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Calculator")
@RestController
@RequestMapping("/calculator")
public class CalculatorController {

  private final CalculatorService service;

  public CalculatorController(CalculatorService service) {
    this.service = service;
  }

  @PostMapping("/simple")
  CalculatorResponse simpleCalculator(@RequestBody String input) {
    return new CalculatorResponse(service.calculateSimple(input));
  }

  @PostMapping("/math")
  CalculatorResponse mathCalculator(@RequestBody String input) {
    return new CalculatorResponse(service.calculateMath(input));
  }
}
