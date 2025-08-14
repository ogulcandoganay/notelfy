package com.ogulcan.notely.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record NoteDTO(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long userId,
        Set<String> tags
) {
}
