package com.example.personalapi.service;

import com.example.personalapi.dto.request.LinksCreateRequest;
import com.example.personalapi.dto.request.LinksUpdateRequest;
import com.example.personalapi.dto.response.LinksDto;
import com.example.personalapi.entity.Links;
import com.example.personalapi.mapper.LinksMapper;
import com.example.personalapi.repository.LinksRepository;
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
public class LinksService {
    
    private final LinksRepository linksRepository;
    private final LinksMapper linksMapper;
    
    public Page<LinksDto> searchLinks(String keyword, Pageable pageable) {
        Page<Links> links;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            links = linksRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            links = linksRepository.findAll(pageable);
        }
        
        return links.map(linksMapper::toDto);
    }
    
    public Optional<LinksDto> getLinkById(Long id) {
        return linksRepository.findById(id)
                .map(linksMapper::toDto);
    }
    
    public Optional<LinksDto> getLinkByName(String name) {
        return linksRepository.findByName(name)
                .map(linksMapper::toDto);
    }
    
    public List<LinksDto> getAllLinks() {
        List<Links> links = linksRepository.findAll();
        return links.stream()
                .map(linksMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<LinksDto> getValidLinks() {
        List<Links> links = linksRepository.findAllWithValidUrl();
        return links.stream()
                .map(linksMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<LinksDto> searchLinksByKeyword(String keyword) {
        List<Links> links = linksRepository.findByKeyword(keyword);
        return links.stream()
                .map(linksMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public LinksDto createLink(LinksCreateRequest request) {
        Links link = new Links();
        link.setName(request.getTitle()); // Entity có field 'name'
        link.setTitle(request.getTitle());
        link.setUrl(request.getUrl());
        link.setIcon(request.getIconUrl()); // Entity có field 'icon'

        Links savedLink = linksRepository.save(link);
        log.info("Created link with ID: {}", savedLink.getId());
        return linksMapper.toDto(savedLink);
    }

    @Transactional
    public Optional<LinksDto> updateLink(Long id, LinksUpdateRequest request) {
        return linksRepository.findById(id)
                .map(link -> {
                    if (request.getTitle() != null) {
                        link.setName(request.getTitle()); // Entity có field 'name'
                        link.setTitle(request.getTitle());
                    }
                    if (request.getUrl() != null) {
                        link.setUrl(request.getUrl());
                    }
                    if (request.getIconUrl() != null) {
                        link.setIcon(request.getIconUrl()); // Entity có field 'icon'
                    }

                    Links savedLink = linksRepository.save(link);
                    log.info("Updated link with ID: {}", savedLink.getId());
                    return linksMapper.toDto(savedLink);
                });
    }

    @Transactional
    public boolean deleteLink(Long id) {
        if (linksRepository.existsById(id)) {
            linksRepository.deleteById(id);
            log.info("Deleted link with ID: {}", id);
            return true;
        }
        return false;
    }
}
