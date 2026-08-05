package fauzanyusuf.restapiinitialize.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "EmployeeRequest", description = "Data for creating or replacing an employee")
public record EmployeeRequest(
    @Schema(description = "Employee's first name", example = "Fauzan") @NotBlank String firstName,
    @Schema(description = "Employee's last name", example = "Yusuf") @NotBlank String lastName,
    @Schema(description = "Employee position", example = "Developer") @NotBlank String role,
    @Schema(description = "Employee's address", example = "Jl. Merdeka No. 1") String address) {}
