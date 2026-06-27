package com.twitchclipper.backend.repository;

import com.twitchclipper.backend.model.Spike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

public interface SpikeRepository extends JpaRepository<Spike, Long> {
    List<Spike> findByJobId(Long jobId);
    List<Spike> findByJobIdAndSelected(Long jobId, Boolean selected);
 }
