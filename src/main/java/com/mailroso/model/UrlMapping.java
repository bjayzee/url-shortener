package com.mailroso.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


import java.time.Instant;


@Getter
@Setter
@ToString
@Entity
@Table(name="url_mapping",
        indexes = {
                @Index(name="idx_code", columnList="code", unique=true),
                @Index(name="idx_long_url", columnList="longUrl")
        })
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String code;

    @Column(nullable=false, length=2048, unique = true)
    private String longUrl;

    @Column(nullable=false)
    private Instant createdAt;

    private Instant expiresAt;

    @Column(nullable=false)
    private long hitCount;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
