package com.urlshortener.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "links", indexes = {
        @Index(name = "idx_slug", columnList = "slug", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Link {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Slug is required")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Slug can only contain letters, numbers, underscores, and hyphens")
    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @NotBlank(message = "Target URL is required")
    @Column(nullable = false, length = 2048)
    private String targetUrl;

    @CreationTimestamp
    @Column(nullable = false)
    private OffsetDateTime createdAt;
}

