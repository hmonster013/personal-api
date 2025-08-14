package com.example.personalapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA Configuration
 * Enables JPA auditing and repositories
 */
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.example.personalapi.repository")
public class JpaConfig {
}
