package com.twitchclipper.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "jobs")

public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vodId;
    private String vodUrl;
    private String status;
    private Integer sensitivity;
    private String keywords;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer progressPercent;
}
