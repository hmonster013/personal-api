package com.example.personalapi.service;

import com.example.personalapi.dto.request.SkillCreateRequest;
import com.example.personalapi.dto.request.SkillUpdateRequest;
import com.example.personalapi.dto.response.SkillsDto;
import com.example.personalapi.entity.Skills;
import com.example.personalapi.mapper.SkillsMapper;
import com.example.personalapi.repository.SkillsRepository;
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
public class SkillsService {
    
    private final SkillsRepository skillsRepository;
    private final SkillsMapper skillsMapper;
    
    public Page<SkillsDto> searchSkills(String keyword, Pageable pageable) {
        Page<Skills> skills;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            skills = skillsRepository.findByNameContaining(keyword.trim(), pageable);
        } else {
            skills = skillsRepository.findAll(pageable);
        }
        
        return skills.map(skillsMapper::toDto);
    }
    
    public Optional<SkillsDto> getSkillById(Long id) {
        return skillsRepository.findById(id)
                .map(skillsMapper::toDto);
    }
    
    public Optional<SkillsDto> getSkillByName(String name) {
        return skillsRepository.findByName(name)
                .map(skillsMapper::toDto);
    }
    
    public List<SkillsDto> getAllSkills() {
        List<Skills> skills = skillsRepository.findAllOrderByName();
        return skills.stream()
                .map(skillsMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<SkillsDto> searchSkillsByKeyword(String keyword) {
        List<Skills> skills = skillsRepository.findByNameContaining(keyword);
        return skills.stream()
                .map(skillsMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public SkillsDto createSkill(SkillCreateRequest request) {
        Skills skill = new Skills();
        skill.setName(request.getName());
        skill.setIcon(request.getDescription()); // Entity chỉ có 'name' và 'icon'

        Skills savedSkill = skillsRepository.save(skill);
        log.info("Created skill with ID: {}", savedSkill.getId());
        return skillsMapper.toDto(savedSkill);
    }

    @Transactional
    public Optional<SkillsDto> updateSkill(Long id, SkillUpdateRequest request) {
        return skillsRepository.findById(id)
                .map(skill -> {
                    if (request.getName() != null) {
                        skill.setName(request.getName());
                    }
                    if (request.getDescription() != null) {
                        skill.setIcon(request.getDescription()); // Entity chỉ có 'name' và 'icon'
                    }

                    Skills savedSkill = skillsRepository.save(skill);
                    log.info("Updated skill with ID: {}", savedSkill.getId());
                    return skillsMapper.toDto(savedSkill);
                });
    }

    @Transactional
    public boolean deleteSkill(Long id) {
        if (skillsRepository.existsById(id)) {
            skillsRepository.deleteById(id);
            log.info("Deleted skill with ID: {}", id);
            return true;
        }
        return false;
    }
}
