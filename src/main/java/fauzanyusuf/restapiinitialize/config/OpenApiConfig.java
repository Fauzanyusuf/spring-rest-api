package fauzanyusuf.restapiinitialize.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info =
        @Info(
            title = "Rest API Initialize",
            version = "0.0.1-SNAPSHOT",
            contact = @Contact(name = "Fauzan Yusuf")),
    tags = {
      @Tag(name = "Employee", description = "CRUD Operations for Employee Data"),
      @Tag(name = "Order", description = "Order Status Management Operations")
    })
public class OpenApiConfig {}
