
package com.shg.shg_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record CreateUserRequest(

        @NotBlank(message = "Username is required")
        @Size(min = 4, max = 100, message = "Username must be 4 to 100 characters")
        @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message = "Username can contain letters, numbers, dots, underscores and hyphens only"
        )
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 72, message = "Password must be 12 to 72 characters")
        String password

) {
}
