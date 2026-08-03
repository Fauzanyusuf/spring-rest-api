package fauzanyusuf.restapiinitialize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    @GetMapping("/review")
    public String index() {
        return "Greetings from Review Contoller!";
    }

}
