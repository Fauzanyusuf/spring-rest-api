package fauzanyusuf.restapiinitialize.dto;

import jakarta.validation.constraints.NotBlank;

public record OrderRequest(@NotBlank String description) {
}
