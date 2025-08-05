package com.resumatch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "rewrite_suggestions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewriteSuggestion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Resume is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;
    
    @NotBlank(message = "Original section is required")
    @Column(name = "original_section", nullable = false, columnDefinition = "TEXT")
    private String originalSection;
    
    @NotBlank(message = "Suggested rewrite is required")
    @Column(name = "suggested_rewrite", nullable = false, columnDefinition = "TEXT")
    private String suggestedRewrite;
    
    @CreationTimestamp
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;
}