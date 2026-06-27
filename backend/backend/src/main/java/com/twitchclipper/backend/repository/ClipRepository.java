package com.twitchclipper.backend.repository;

import com.twitchclipper.backend.model.Clip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClipRepository extends JpaRepository<Clip, Long> {
    List<Clip> findByJobId(Long jobId);
    List<Clip> findByJobIdAndStatus(Long jobId, String status);
}