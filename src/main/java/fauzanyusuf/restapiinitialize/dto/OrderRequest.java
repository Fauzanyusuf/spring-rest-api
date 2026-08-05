package fauzanyusuf.restapiinitialize.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "OrderRequest", description = "Information needed to place a new order")
public record OrderRequest(
    @Schema(description = "Order Description", example = "MacBook Pro") @NotBlank
        String description) {}
