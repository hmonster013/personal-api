package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.BlogDto;
import com.example.personalapi.entity.Blog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BlogMapper {
    
    private final FileMapper fileMapper;
    private final SkillsMapper skillsMapper;
    
    public BlogDto toDto(Blog blog) {
        if (blog == null) {
            return null;
        }
        
        return BlogDto.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .content(blog.getContent())
                .description(blog.getDescription())
                .status(blog.getStatus())
                .coverImg(blog.getCoverImg() != null ? fileMapper.toDto(blog.getCoverImg()) : null)
                .skills(blog.getSkills() != null ? 
                    blog.getSkills().stream()
                        .map(skillsMapper::toDto)
                        .collect(Collectors.toList()) : null)
                .build();
    }
}
