package com.resumatch.service;

import com.resumatch.dto.ResumeDto;
import com.resumatch.exception.ResourceNotFoundException;
import com.resumatch.exception.FileProcessingException;
import com.resumatch.model.Resume;
import com.resumatch.model.User;
import com.resumatch.repository.ResumeRepository;
import com.resumatch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ResumeService {
    
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    public ResumeDto uploadResume(Long userId, MultipartFile file) {
        // Validate user exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Validate file
        validateFile(file);
        
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadPath.resolve(uniqueFilename);
            
            // Save file
            Files.copy(file.getInputStream(), filePath);
            
            // Parse PDF content
            String parsedText = parsePdfContent(filePath.toFile());
            
            // Create resume entity
            Resume resume = new Resume();
            resume.setUser(user);
            resume.setFilePath(filePath.toString());
            resume.setParsedText(parsedText);
            
            Resume savedResume = resumeRepository.save(resume);
            return modelMapper.map(savedResume, ResumeDto.class);
            
        } catch (IOException e) {
            log.error("Error uploading resume file", e);
            throw new FileProcessingException("Failed to upload resume file");
        }
    }
    
    @Transactional(readOnly = true)
    public ResumeDto getResumeById(Long id) {
        Resume resume = resumeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + id));
        return modelMapper.map(resume, ResumeDto.class);
    }
    
    @Transactional(readOnly = true)
    public List<ResumeDto> getResumesByUserId(Long userId) {
        List<Resume> resumes = resumeRepository.findByUserId(userId);
        return resumes.stream()
            .map(resume -> modelMapper.map(resume, ResumeDto.class))
            .collect(Collectors.toList());
    }
    
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileProcessingException("File is empty");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new FileProcessingException("Only PDF files are allowed");
        }
        
        // Check file size (200MB limit)
        if (file.getSize() > 200 * 1024 * 1024) {
            throw new FileProcessingException("File size exceeds 200MB limit");
        }
    }
    
    private String parsePdfContent(File pdfFile) {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            log.error("Error parsing PDF content", e);
            throw new FileProcessingException("Failed to parse PDF content");
        }
    }
}