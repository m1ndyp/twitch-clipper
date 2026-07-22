package com.twitchclipper.backend.controller;


import com.twitchclipper.backend.dto.AnalyseRequest;
import com.twitchclipper.backend.model.Clip;
import com.twitchclipper.backend.model.Job;
import com.twitchclipper.backend.model.Spike;
import com.twitchclipper.backend.repository.ClipRepository;
import com.twitchclipper.backend.repository.SpikeRepository;
import com.twitchclipper.backend.service.ClipDownloadService;
import com.twitchclipper.backend.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")

public class JobController {
    @Autowired
    private JobService jobService;

    @Autowired
    private ClipDownloadService clipDownloadService;

    @Autowired
    private ClipRepository clipRepository;

    @Autowired
    private SpikeRepository spikeRepository;

    @Value("${app.storage.root-dir}")
    private String rootDir;

    @GetMapping("/{id}")
    public Map<String, Object> getJob(@PathVariable Long id) {
        Job job = jobService.getJob(id);
        List<Spike> spikes = spikeRepository.findByJobId(id);
        return Map.of(
                "job", job,
                "spikes", spikes
        );
    }

    @PostMapping("/analyse")
    public Map<String, Object> analyse(@RequestBody AnalyseRequest request) {

        String vodUrl = request.getVodUrl();
        String vodId = vodUrl.replaceAll(".*/(\\d+).*", "$1");

        Job job = jobService.createJob(
                vodUrl, vodId,
                request.getSensitivity(),
                request.getKeywords());

        String chatFilePath = rootDir + "/" + vodId + "_chat.json";

        jobService.processJobAsync(
                job.getId(), vodId, chatFilePath,
                request.getSensitivity(),
                request.getKeywords());

        return Map.of(
                "jobId", job.getId(),
                "status", "PENDING"
        );
    }

    @PostMapping("/{id}/generate-clips")
    public Map<String, Object> generateClips(@PathVariable Long id){
        Job job = jobService.getJob(id);
        List<Spike> selectedSpikes = spikeRepository.findByJobIdAndSelected(id, true);

        List<Clip> clips = new ArrayList<>();

        for(Spike spike : selectedSpikes)
        {
            Clip clip = new Clip();
            clip.setJobId(id);
            clip.setSpikeId(spike.getId());
            clip.setTimeStampSeconds(spike.getTimeTampSeconds());
            clip.setDurationSeconds(spike.getDurationSeconds());
            clip.setStatus("Processing");
            clip = clipRepository.save(clip);

            clipDownloadService.generateClip(clip, job.getVodUrl());
            clips.add(clip);
        }
        return Map.of("jobId", id, "clipsGenerated", clips.size(), "clips", clips);
    }
}
