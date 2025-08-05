package com.resumatch.controller;

import com.resumatch.dto.RewriteRequestDto;
import com.resumatch.dto.RewriteSuggestionDto;
import com.resumatch.service.RewriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suggest-rewrite")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class RewriteController {
    
    private final RewriteService rewriteService;
    
    @PostMapping
    public ResponseEntity<RewriteSuggestionDto> suggestRewrite(@Valid @RequestBody RewriteRequestDto request) {
        RewriteSuggestionDto suggestion = rewriteService.suggestRewrite(request);
        return ResponseEntity.ok(suggestion);
    }
    
    @GetMapping("/resume/{resumeId}")
    public ResponseEntity<List<RewriteSuggestionDto>> getSuggestionsByResumeId(@PathVariable Long resumeId) {
        List<RewriteSuggestionDto> suggestions = rewriteService.getSuggestionsByResumeId(resumeId);
        return ResponseEntity.ok(suggestions);
    }
}