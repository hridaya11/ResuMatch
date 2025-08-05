package com.resumatch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewriteSuggestionDto {
    private Long id;
    private Long resumeId;
    
    @NotBlank(message = "Original section is required")
    private String originalSection;
    
    @NotBlank(message = "Suggested rewrite is required")
    private String suggestedRewrite;
    
    private LocalDateTime generatedAt;
}