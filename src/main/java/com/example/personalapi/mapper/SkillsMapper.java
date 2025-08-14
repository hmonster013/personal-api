package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.SkillsDto;
import com.example.personalapi.entity.Skills;
import org.springframework.stereotype.Component;

@Component
public class SkillsMapper {
    
    public SkillsDto toDto(Skills skills) {
        if (skills == null) {
            return null;
        }
        
        return SkillsDto.builder()
                .id(skills.getId())
                .icon(skills.getIcon())
                .name(skills.getName())
                .build();
    }
    
    public Skills toEntity(SkillsDto dto) {
        if (dto == null) {
            return null;
        }
        
        Skills skills = new Skills();
        skills.setId(dto.getId());
        skills.setIcon(dto.getIcon());
        skills.setName(dto.getName());
        return skills;
    }
}
