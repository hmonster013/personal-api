package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "skills")
@Getter
@Setter
public class Skills extends BaseEntity {

    @Lob
    @Column(name = "icon", columnDefinition = "TEXT")
    private String icon;

    @Column(name = "name", nullable = false)
    private String name;
}
