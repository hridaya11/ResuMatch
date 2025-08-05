package com.resumatch.controller;

import com.resumatch.dto.JobDescriptionDto;
import com.resumatch.service.JobDescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobdescriptions")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class JobDescriptionController {
    
    private final JobDescriptionService jobDescriptionService;
    
    @PostMapping
    public ResponseEntity<JobDescriptionDto> createJobDescription(@Valid @RequestBody JobDescriptionDto jobDescriptionDto) {
        JobDescriptionDto createdJobDescription = jobDescriptionService.createJobDescription(jobDescriptionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdJobDescription);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<JobDescriptionDto> getJobDescriptionById(@PathVariable Long id) {
        JobDescriptionDto jobDescription = jobDescriptionService.getJobDescriptionById(id);
        return ResponseEntity.ok(jobDescription);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<JobDescriptionDto>> getJobDescriptionsByUserId(@PathVariable Long userId) {
        List<JobDescriptionDto> jobDescriptions = jobDescriptionService.getJobDescriptionsByUserId(userId);
        return ResponseEntity.ok(jobDescriptions);
    }
}