package com.example.personalapi.dto.response;

import com.example.personalapi.entity.Blog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogDto {
    private Long id;
    private String title;
    private String content;
    private String description;
    private Blog.Status status;
    private FileDto coverImg;
    private List<SkillsDto> skills;
}
