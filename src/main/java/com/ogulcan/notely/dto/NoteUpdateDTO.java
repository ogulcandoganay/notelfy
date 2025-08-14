package com.ogulcan.notely.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record NoteUpdateDTO(
        @NotBlank String title,
        String content,
        Set<String> tags
) {
}
