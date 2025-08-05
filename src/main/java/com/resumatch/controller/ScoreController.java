package com.resumatch.controller;

import com.resumatch.dto.ResumeScoreDto;
import com.resumatch.dto.ScoreRequestDto;
import com.resumatch.service.ScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ScoreController {
    
    private final ScoreService scoreService;
    
    @PostMapping
    public ResponseEntity<ResumeScoreDto> scoreResume(@Valid @RequestBody ScoreRequestDto request) {
        ResumeScoreDto score = scoreService.scoreResume(request);
        return ResponseEntity.ok(score);
    }
    
    @GetMapping("/resume/{resumeId}")
    public ResponseEntity<List<ResumeScoreDto>> getScoresByResumeId(@PathVariable Long resumeId) {
        List<ResumeScoreDto> scores = scoreService.getScoresByResumeId(resumeId);
        return ResponseEntity.ok(scores);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ResumeScoreDto> getScoreById(@PathVariable Long id) {
        ResumeScoreDto score = scoreService.getScoreById(id);
        return ResponseEntity.ok(score);
    }
}