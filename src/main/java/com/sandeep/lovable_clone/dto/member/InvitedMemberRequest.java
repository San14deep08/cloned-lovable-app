package com.sandeep.lovable_clone.dto.member;

import com.sandeep.lovable_clone.enums.ProjectRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InvitedMemberRequest(
        @Email @NotBlank String username,
        @NotNull ProjectRole role
) {
}
