package com.twitchclipper.backend.controller;


import com.twitchclipper.backend.dto.AnalyseRequest;
import com.twitchclipper.backend.model.Job;
import com.twitchclipper.backend.model.Spike;
import com.twitchclipper.backend.repository.SpikeRepository;
import com.twitchclipper.backend.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")

public class JobController {
    @Autowired
    private JobService jobService;

    @Autowired
    private SpikeRepository spikeRepository;

    private void downloadChat(String vodId, String outputPath, Long jobId){
        try{
            ProcessBuilder pb = new ProcessBuilder(
                    "TwitchDownloaderCLI",
                    "chatdownload",
                    "--id", vodId,
                    "--output", outputPath
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if(exitCode != 0) {
                throw new RuntimeException("TwitchDownloaderCLI failed with exit code " + exitCode);
            }
        } catch(Exception e){
            throw new RuntimeException("Failed to download chat: " + e.getMessage());

        }
    }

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
    public Map<String, Object> analyse(@RequestBody AnalyseRequest request){
        String vodUrl = request.getVodUrl();
        String vodId = vodUrl.replaceAll(".*/(\\d+).*", "$1");

        Job job = jobService.createJob(vodUrl, vodId, request.getSensitivity(), request.getKeywords());

        String chatFilePath = "C:/Users/Egor/Desktop/" + vodId + "_chat.json";
        downloadChat(vodId, chatFilePath, job.getId());

        List<Spike> spikes = jobService.runAnalysis(
                job.getId(), chatFilePath,
                request.getSensitivity(), request.getKeywords());

        return Map.of(
                "jobId", +job.getId(),
                "status", "Ready",
                "spikesFound", spikes.size(),
                "spikes", spikes
        );
    }
}
