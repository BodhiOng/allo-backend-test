package com.allobank.backend.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateGroupRequest(
        @NotBlank(message = "name is required")
        String name,

        @NotEmpty(message = "participants must not be empty")
        List<@NotBlank(message = "participant names must not be blank") String> participants
) {
}
