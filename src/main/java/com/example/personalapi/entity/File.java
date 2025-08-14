package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "files")
@Getter
@Setter
public class File extends BaseEntity {
    public enum FileType {
        BLOG, EXPERIENCE, PROJECT, SYSTEM, OTHER
    }

    public enum ResourceType {
        IMAGE("image"),
        VIDEO("video"),
        RAW("raw");

        private final String value;

        ResourceType(String value) { this.value = value; }

        public String getValue() { return value; }
    }

    @Column(name = "public_id", nullable = false)
    private String publicId;

    @Column(name = "file_version", length = 20)
    private String fileVersion;

    @Column(name = "format", length = 50, nullable = false)
    private  String format;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false)
    private ResourceType resourceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", nullable = false)
    private FileType fileType;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
