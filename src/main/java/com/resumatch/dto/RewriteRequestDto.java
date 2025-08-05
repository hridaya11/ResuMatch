package com.resumatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewriteRequestDto {
    @NotNull(message = "Resume ID is required")
    private Long resumeId;
    
    @NotBlank(message = "Section text is required")
    private String sectionText;
    
    private Long jobDescriptionId; // Optional: for context-aware rewrites
}