package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "blogs")
@Getter
@Setter
public class Blog extends BaseEntity {
    @Column(name = "title", nullable = false)
    private String title;

    @Lob
    @Column(name = "content", columnDefinition = "TEXT")
    private  String content;

    @Column(name = "description")
    private  String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.DRAFT;

    public enum Status {
        DRAFT, PUBLISHED, ARCHIVED
    }

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "cover_img_id")
    private File coverImg;

    @ManyToMany
    @JoinTable(
            name = "blog_skills",
            joinColumns = @JoinColumn(name = "blog_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skills> skills;

    @Override
    public String toString() {
        return title;
    }
}
