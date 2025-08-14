package com.example.personalapi.service;

import com.example.personalapi.dto.request.ExperienceCreateRequest;
import com.example.personalapi.dto.request.ExperienceUpdateRequest;
import com.example.personalapi.dto.response.ExperienceDto;
import com.example.personalapi.entity.Experience;
import com.example.personalapi.mapper.ExperienceMapper;
import com.example.personalapi.repository.ExperienceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExperienceService {
    
    private final ExperienceRepository experienceRepository;
    private final ExperienceMapper experienceMapper;
    
    public Page<ExperienceDto> searchExperiences(String keyword, Pageable pageable) {
        Page<Experience> experiences;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            experiences = experienceRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            experiences = experienceRepository.findAll(pageable);
        }
        
        return experiences.map(experienceMapper::toDto);
    }
    
    public Optional<ExperienceDto> getExperienceById(Long id) {
        return experienceRepository.findById(id)
                .map(experienceMapper::toDto);
    }
    
    public List<ExperienceDto> getAllExperiences() {
        List<Experience> experiences = experienceRepository.findAllOrderByJoinDateDesc();
        return experiences.stream()
                .map(experienceMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<ExperienceDto> getExperiencesByCompany(String companyName) {
        List<Experience> experiences = experienceRepository.findByCompanyNameContaining(companyName);
        return experiences.stream()
                .map(experienceMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public Page<ExperienceDto> getAllExperiences(Pageable pageable) {
        Page<Experience> experiences = experienceRepository.findAll(pageable);
        return experiences.map(experienceMapper::toDto);
    }

    @Transactional
    public ExperienceDto createExperience(ExperienceCreateRequest request) {
        Experience experience = new Experience();
        experience.setCompanyName(request.getCompanyName());
        experience.setJobTitle(request.getPosition()); // Entity có field 'jobTitle'
        experience.setDescription(request.getDescription());
        experience.setJoinDate(request.getStartDate()); // Entity có field 'joinDate'
        experience.setLeaveDate(request.getEndDate()); // Entity có field 'leaveDate'
        experience.setWorkingPeriod(request.getLocation()); // Tạm map location vào workingPeriod

        Experience savedExperience = experienceRepository.save(experience);
        log.info("Created experience with ID: {}", savedExperience.getId());
        return experienceMapper.toDto(savedExperience);
    }

    @Transactional
    public Optional<ExperienceDto> updateExperience(Long id, ExperienceUpdateRequest request) {
        return experienceRepository.findById(id)
                .map(experience -> {
                    if (request.getCompanyName() != null) {
                        experience.setCompanyName(request.getCompanyName());
                    }
                    if (request.getPosition() != null) {
                        experience.setJobTitle(request.getPosition()); // Entity có field 'jobTitle'
                    }
                    if (request.getDescription() != null) {
                        experience.setDescription(request.getDescription());
                    }
                    if (request.getStartDate() != null) {
                        experience.setJoinDate(request.getStartDate()); // Entity có field 'joinDate'
                    }
                    if (request.getEndDate() != null) {
                        experience.setLeaveDate(request.getEndDate()); // Entity có field 'leaveDate'
                    }
                    if (request.getLocation() != null) {
                        experience.setWorkingPeriod(request.getLocation()); // Tạm map location vào workingPeriod
                    }

                    Experience savedExperience = experienceRepository.save(experience);
                    log.info("Updated experience with ID: {}", savedExperience.getId());
                    return experienceMapper.toDto(savedExperience);
                });
    }

    @Transactional
    public boolean deleteExperience(Long id) {
        if (experienceRepository.existsById(id)) {
            experienceRepository.deleteById(id);
            log.info("Deleted experience with ID: {}", id);
            return true;
        }
        return false;
    }
}
