package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "project_images")
@Getter
@Setter
public class ProjectImage extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne
    @JoinColumn(name = "image_id")
    private File image;

    @Override
    public String toString() {
        return "Image for " + (project != null ? project.getName() : "Unknown Project");
    }
}
