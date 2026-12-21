
package com.shg.shg_api.dto;

public record UserResponse(
        Long id,
        String username,
        String role,
        boolean enabled
) {
}
