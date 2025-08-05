package com.resumatch.service;

import com.resumatch.dto.RewriteRequestDto;
import com.resumatch.dto.RewriteSuggestionDto;
import com.resumatch.exception.ResourceNotFoundException;
import com.resumatch.model.JobDescription;
import com.resumatch.model.Resume;
import com.resumatch.model.RewriteSuggestion;
import com.resumatch.repository.JobDescriptionRepository;
import com.resumatch.repository.ResumeRepository;
import com.resumatch.repository.RewriteSuggestionRepository;
import com.resumatch.service.ai.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RewriteService {
    
    private final RewriteSuggestionRepository rewriteSuggestionRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final AIService aiService;
    private final ModelMapper modelMapper;
    
    public RewriteSuggestionDto suggestRewrite(RewriteRequestDto request) {
        Resume resume = resumeRepository.findById(request.getResumeId())
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + request.getResumeId()));
        
        String jobDescriptionText = null;
        if (request.getJobDescriptionId() != null) {
            JobDescription jobDescription = jobDescriptionRepository.findById(request.getJobDescriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + request.getJobDescriptionId()));
            jobDescriptionText = jobDescription.getDescriptionText();
        }
        
        // Get AI rewrite suggestion
        String suggestedRewrite = aiService.suggestRewrite(request.getSectionText(), jobDescriptionText);
        
        // Save suggestion
        RewriteSuggestion suggestion = new RewriteSuggestion();
        suggestion.setResume(resume);
        suggestion.setOriginalSection(request.getSectionText());
        suggestion.setSuggestedRewrite(suggestedRewrite);
        
        RewriteSuggestion savedSuggestion = rewriteSuggestionRepository.save(suggestion);
        return modelMapper.map(savedSuggestion, RewriteSuggestionDto.class);
    }
    
    @Transactional(readOnly = true)
    public List<RewriteSuggestionDto> getSuggestionsByResumeId(Long resumeId) {
        List<RewriteSuggestion> suggestions = rewriteSuggestionRepository.findByResumeId(resumeId);
        return suggestions.stream()
            .map(suggestion -> modelMapper.map(suggestion, RewriteSuggestionDto.class))
            .collect(Collectors.toList());
    }
}