package com.resumatch.repository;

import com.resumatch.model.ResumeScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeScoreRepository extends JpaRepository<ResumeScore, Long> {
    List<ResumeScore> findByResumeId(Long resumeId);
    List<ResumeScore> findByJobDescriptionId(Long jobDescriptionId);
    Optional<ResumeScore> findByResumeIdAndJobDescriptionId(Long resumeId, Long jobDescriptionId);
}