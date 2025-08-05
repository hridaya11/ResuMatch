package com.resumatch.controller;

import com.resumatch.dto.ResumeDto;
import com.resumatch.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ResumeController {
    
    private final ResumeService resumeService;
    
    @PostMapping("/upload")
    public ResponseEntity<ResumeDto> uploadResume(
            @RequestParam("userId") Long userId,
            @RequestParam("file") MultipartFile file) {
        ResumeDto resume = resumeService.uploadResume(userId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(resume);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ResumeDto> getResumeById(@PathVariable Long id) {
        ResumeDto resume = resumeService.getResumeById(id);
        return ResponseEntity.ok(resume);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ResumeDto>> getResumesByUserId(@PathVariable Long userId) {
        List<ResumeDto> resumes = resumeService.getResumesByUserId(userId);
        return ResponseEntity.ok(resumes);
    }
}