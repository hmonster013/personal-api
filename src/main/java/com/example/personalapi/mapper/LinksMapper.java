package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.LinksDto;
import com.example.personalapi.entity.Links;
import org.springframework.stereotype.Component;

@Component
public class LinksMapper {
    
    public LinksDto toDto(Links links) {
        if (links == null) {
            return null;
        }
        
        return LinksDto.builder()
                .id(links.getId())
                .name(links.getName())
                .title(links.getTitle())
                .url(links.getUrl())
                .icon(links.getIcon())
                .build();
    }
    
    public Links toEntity(LinksDto dto) {
        if (dto == null) {
            return null;
        }
        
        Links links = new Links();
        links.setId(dto.getId());
        links.setName(dto.getName());
        links.setTitle(dto.getTitle());
        links.setUrl(dto.getUrl());
        links.setIcon(dto.getIcon());
        return links;
    }
}
