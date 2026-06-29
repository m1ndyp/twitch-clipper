package com.twitchclipper.backend.service;

import com.twitchclipper.backend.model.Job;
import com.twitchclipper.backend.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.twitchclipper.backend.model.Spike;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ChatService chatService;

    public Job createJob(String vodUrl, String vodId, Integer sensitivity, List<String> keywords){
        Job job = new Job();
        job.setVodUrl(vodUrl);
        job.setVodId(vodId);
        job.setSensitivity(sensitivity);
        job.setStatus("Pending");
        job.setKeywords(String.join(",", keywords));
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    public Job getJob(Long jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
    }

    public List<Spike> runAnalysis(Long jobId, String chatFilePath, Integer sensitivity, List<String> keywords){
        Job job = getJob(jobId);

        job.setStatus("Analysing");
        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);

        List<Spike> spikes = chatService.analyseChat(jobId, chatFilePath, sensitivity, keywords);

        job.setStatus("Ready");
        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);
        
        return spikes;
    }


}
