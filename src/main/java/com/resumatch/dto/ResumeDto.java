package com.resumatch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumeDto {
    private Long id;
    private Long userId;
    private String filePath;
    private String parsedText;
    private LocalDateTime uploadedAt;
}