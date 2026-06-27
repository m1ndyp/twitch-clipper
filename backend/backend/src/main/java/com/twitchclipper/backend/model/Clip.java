package com.twitchclipper.backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "clips")
@Data

public class Clip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Long jobId;
    private Long spikeId;
    private Integer timeStampSeconds;
    private Integer durationSeconds;
    private String fileName;
    private String filePath;
    private String status;
    private Long fileSizeBytes;
}
