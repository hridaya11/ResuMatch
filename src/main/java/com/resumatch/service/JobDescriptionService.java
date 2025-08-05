package com.resumatch.service;

import com.resumatch.dto.JobDescriptionDto;
import com.resumatch.exception.ResourceNotFoundException;
import com.resumatch.model.JobDescription;
import com.resumatch.model.User;
import com.resumatch.repository.JobDescriptionRepository;
import com.resumatch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class JobDescriptionService {
    
    private final JobDescriptionRepository jobDescriptionRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    
    public JobDescriptionDto createJobDescription(JobDescriptionDto jobDescriptionDto) {
        User user = userRepository.findById(jobDescriptionDto.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + jobDescriptionDto.getUserId()));
        
        JobDescription jobDescription = modelMapper.map(jobDescriptionDto, JobDescription.class);
        jobDescription.setUser(user);
        
        JobDescription savedJobDescription = jobDescriptionRepository.save(jobDescription);
        return modelMapper.map(savedJobDescription, JobDescriptionDto.class);
    }
    
    @Transactional(readOnly = true)
    public JobDescriptionDto getJobDescriptionById(Long id) {
        JobDescription jobDescription = jobDescriptionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + id));
        return modelMapper.map(jobDescription, JobDescriptionDto.class);
    }
    
    @Transactional(readOnly = true)
    public List<JobDescriptionDto> getJobDescriptionsByUserId(Long userId) {
        List<JobDescription> jobDescriptions = jobDescriptionRepository.findByUserId(userId);
        return jobDescriptions.stream()
            .map(jd -> modelMapper.map(jd, JobDescriptionDto.class))
            .collect(Collectors.toList());
    }
}