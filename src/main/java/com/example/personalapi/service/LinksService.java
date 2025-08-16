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
        // Validate required fields
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (request.getUrl() == null || request.getUrl().trim().isEmpty()) {
            throw new IllegalArgumentException("URL is required");
        }

        // Check if link with same name already exists
        String linkName = request.getName().trim();
        if (linksRepository.findByName(linkName).isPresent()) {
            throw new IllegalArgumentException("Link with name '" + linkName + "' already exists");
        }

        Links link = new Links();

        // Map all fields with validation
        link.setName(linkName);
        link.setTitle(request.getTitle().trim());
        link.setUrl(request.getUrl().trim());

        // Set icon (can be null)
        if (request.getIcon() != null && !request.getIcon().trim().isEmpty()) {
            link.setIcon(request.getIcon().trim());
        }

        Links savedLink = linksRepository.save(link);
        log.info("Created link with ID: {}, name: {} and title: {}", savedLink.getId(), savedLink.getName(), savedLink.getTitle());
        return linksMapper.toDto(savedLink);
    }

    @Transactional
    public Optional<LinksDto> updateLink(Long id, LinksUpdateRequest request) {
        return linksRepository.findById(id)
                .map(link -> {
                    boolean hasChanges = false;

                    // Update name
                    if (request.getName() != null && !request.getName().trim().isEmpty()) {
                        String newName = request.getName().trim();

                        // Check if another link with same name exists (excluding current link)
                        Optional<Links> existingLink = linksRepository.findByName(newName);
                        if (existingLink.isPresent() && !existingLink.get().getId().equals(id)) {
                            throw new IllegalArgumentException("Link with name '" + newName + "' already exists");
                        }

                        link.setName(newName);
                        hasChanges = true;
                    }

                    // Update title
                    if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
                        link.setTitle(request.getTitle().trim());
                        hasChanges = true;
                    }

                    // Update URL
                    if (request.getUrl() != null && !request.getUrl().trim().isEmpty()) {
                        link.setUrl(request.getUrl().trim());
                        hasChanges = true;
                    }

                    // Update icon
                    if (request.getIcon() != null) {
                        String icon = request.getIcon().trim();
                        link.setIcon(icon.isEmpty() ? null : icon);
                        hasChanges = true;
                    }

                    if (!hasChanges) {
                        log.info("No changes detected for link with ID: {}", id);
                    }

                    Links savedLink = linksRepository.save(link);
                    log.info("Updated link with ID: {}, name: {} and title: {}", savedLink.getId(), savedLink.getName(), savedLink.getTitle());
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
