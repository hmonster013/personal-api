package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Entity
@Table(name = "projects")
@Getter
@Setter
public class Project extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "descriptions")
    private String descriptions;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "link_github_id")
    private Links linkGithub;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "link_website_id")
    private Links linkWebsite;

    @ManyToMany
    @JoinTable(
            name = "project_skills",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skills> skills;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ProjectImage> images;

    @Override
    public String toString() {
        return name;
    }
}
