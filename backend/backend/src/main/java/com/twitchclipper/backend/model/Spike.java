package com.twitchclipper.backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "spikes")
@Data

public class Spike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long jobId;
    private Integer timeTampSeconds;
    private Integer peakMessagePerMinute;
    private String keywordsFound;
    private Integer durationSeconds;
    private Boolean selected;
    private Double rating;
}
