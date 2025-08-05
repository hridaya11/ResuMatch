package com.resumatch.service;

import com.resumatch.dto.ResumeScoreDto;
import com.resumatch.dto.ScoreRequestDto;
import com.resumatch.exception.ResourceNotFoundException;
import com.resumatch.model.JobDescription;
import com.resumatch.model.Resume;
import com.resumatch.model.ResumeScore;
import com.resumatch.repository.JobDescriptionRepository;
import com.resumatch.repository.ResumeRepository;
import com.resumatch.repository.ResumeScoreRepository;
import com.resumatch.service.ai.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ScoreService {
    
    private final ResumeScoreRepository resumeScoreRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final AIService aiService;
    private final ModelMapper modelMapper;
    
    public ResumeScoreDto scoreResume(ScoreRequestDto request) {
        Resume resume = resumeRepository.findById(request.getResumeId())
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + request.getResumeId()));
        
        JobDescription jobDescription = jobDescriptionRepository.findById(request.getJobDescriptionId())
            .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + request.getJobDescriptionId()));
        
        // Check if score already exists
        Optional<ResumeScore> existingScore = resumeScoreRepository
            .findByResumeIdAndJobDescriptionId(request.getResumeId(), request.getJobDescriptionId());
        
        if (existingScore.isPresent()) {
            return modelMapper.map(existingScore.get(), ResumeScoreDto.class);
        }
        
        // Get AI scoring
        AIService.ScoringResult result = aiService.scoreResume(resume.getParsedText(), jobDescription.getDescriptionText());
        
        // Save score
        ResumeScore resumeScore = new ResumeScore();
        resumeScore.setResume(resume);
        resumeScore.setJobDescription(jobDescription);
        resumeScore.setScore(result.getScore());
        resumeScore.setSuggestions(result.getSuggestions());
        
        ResumeScore savedScore = resumeScoreRepository.save(resumeScore);
        return modelMapper.map(savedScore, ResumeScoreDto.class);
    }
    
    @Transactional(readOnly = true)
    public List<ResumeScoreDto> getScoresByResumeId(Long resumeId) {
        List<ResumeScore> scores = resumeScoreRepository.findByResumeId(resumeId);
        return scores.stream()
            .map(score -> modelMapper.map(score, ResumeScoreDto.class))
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ResumeScoreDto getScoreById(Long id) {
        ResumeScore score = resumeScoreRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Resume score not found with id: " + id));
        return modelMapper.map(score, ResumeScoreDto.class);
    }
}