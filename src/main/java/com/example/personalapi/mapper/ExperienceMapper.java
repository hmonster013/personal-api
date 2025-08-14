package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.ExperienceDto;
import com.example.personalapi.entity.Experience;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExperienceMapper {
    
    private final FileMapper fileMapper;
    
    public ExperienceDto toDto(Experience experience) {
        if (experience == null) {
            return null;
        }
        
        return ExperienceDto.builder()
                .id(experience.getId())
                .companyImg(experience.getCompanyImg() != null ? fileMapper.toDto(experience.getCompanyImg()) : null)
                .companyName(experience.getCompanyName())
                .jobTitle(experience.getJobTitle())
                .description(experience.getDescription())
                .workingPeriod(experience.getWorkingPeriod())
                .joinDate(experience.getJoinDate())
                .leaveDate(experience.getLeaveDate())
                .build();
    }
}
