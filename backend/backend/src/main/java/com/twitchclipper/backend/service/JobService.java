package com.twitchclipper.backend.service;

import com.twitchclipper.backend.model.Job;
import com.twitchclipper.backend.repository.JobRepository;
import com.twitchclipper.backend.repository.SpikeRepository;
import com.twitchclipper.backend.spike.ChatMessage;
import com.twitchclipper.backend.spike.MessageBucketer;
import com.twitchclipper.backend.spike.ScoredSpike;
import com.twitchclipper.backend.spike.SpikeAnalyzer;
import com.twitchclipper.backend.spike.parsing.ChatFileParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.twitchclipper.backend.model.Spike;

import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ChatService chatService;

    @Autowired
    private SpikeRepository spikeRepository;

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

    public List<Spike> runAnalysis(Long jobId, String chatFilePath, String audioFilePath, Integer sensitivity, List<String> keywords) throws IOException {
        Job job = getJob(jobId);

        job.setStatus("Analysing");
        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);

        List<ChatMessage> messages= new ChatFileParser().parse(chatFilePath);
        int videoDurationSeconds = messages.stream()
                .mapToInt(ChatMessage::getTimesTampSeconds)
                .max()
                .orElse(0);

        SpikeAnalyzer analyzer = new SpikeAnalyzer(new MessageBucketer(10, 12), 20);
        List<ScoredSpike> scoredSpikes = analyzer.analyse(messages, videoDurationSeconds, sensitivity);

        List<Spike> spikes = new ArrayList<>();
        for (ScoredSpike scored : scoredSpikes) {
            Spike spike = new Spike();
            spike.setJobId(jobId);
            spike.setTimeTampSeconds(scored.getTimestampSeconds());
            spike.setRating(scored.getRating());
            spike.setDurationSeconds(60);
            spike.setSelected(scored.getRating() > 0.5);
            spikeRepository.save(spike);
            spikes.add(spike);
        }
        job.setStatus("Ready");
        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);

        return spikes;
    }

    @Async
    public void processJobAsync(Long jobId, String vodId, String chatFilePath, Integer sensitivity, List<String> keywords){
        try {
            Job job = getJob(jobId);
            job.setStatus("Downloading");
            job.setUpdatedAt(LocalDateTime.now());
            jobRepository.save(job);

            downloadChat(vodId, chatFilePath, jobId);

            String audioFilePath = chatFilePath.replace(".json", ".mp3");
            String vodUrl = "https://www.twitch.tv/videos/" + vodId;

            downloadAudio(vodUrl, audioFilePath);

            runAnalysis(jobId, chatFilePath, audioFilePath, sensitivity, keywords);
        } catch (Exception e) {
            System.err.println("JOB FAILED: " + e.getMessage());
            e.printStackTrace();

            Job job = getJob(jobId);
            job.setStatus("FAILED");
            job.setUpdatedAt(LocalDateTime.now());
            jobRepository.save(job);
        }
    }

    private void downloadChat(String vodId, String outputPath, Long jobId) {
        try {

            Job job = getJob(jobId);

            java.io.File chatFile = new java.io.File(outputPath);
            if (chatFile.exists()) {
                System.out.println("Chat file already exists at " + outputPath + ". Skipping download!");
                job.setProgressPercent(100);
                jobRepository.save(job);
                return;
            }

            ProcessBuilder pb = new ProcessBuilder(
                    "TwitchDownloaderCLI",
                    "chatdownload",
                    "--id", vodId,
                    "--output", outputPath
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            InputStreamReader inputReader = new InputStreamReader(process.getInputStream());
            StringBuilder currentLine = new StringBuilder();
            int ch;
            int lastSavedPercent = -1;

            while ((ch = inputReader.read()) != -1) {
                char c = (char) ch;

                if (c == '\r' || c == '\n') {
                    String line = currentLine.toString();
                    if (!line.isBlank()) {
                        System.out.println("[TwitchDownloaderCLI] " + line);

                        if (line.contains("Downloading") && line.contains("%")) {
                            String digits = line.replaceAll("[^0-9]", "");
                            if (!digits.isEmpty()) {
                                int percent = Integer.parseInt(digits);
                                if (percent <= 100) {
                                    job.setProgressPercent(percent);
                                    jobRepository.save(job);
                                    lastSavedPercent = percent;
                                }
                            }
                        }
                    }
                    currentLine.setLength(0);
                } else {
                    currentLine.append(c);
                }
            }

            int exitCode = process.waitFor();
        } catch (Exception e) {
            throw new RuntimeException("Failed to download chat: " + e.getMessage());
        }
    }

    private void downloadAudio(String vodUrl, String outputPath) {
        try {
            System.out.println("[Java] Launching yt-dlp to extract lightweight audio track");
            ProcessBuilder pb = new ProcessBuilder(
                    "yt-dlp",
                    "-x",
                    "--audio-format", "mp3",
                    "-o", outputPath,
                    vodUrl
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[yt-dlp] " + line);
                }
            }

            int exitCode = process.waitFor();
            System.out.println("[yt-dlp Audio extraction completed with exit code: " + exitCode);
            if(exitCode != 0) {
                throw new RuntimeException("yt-dlp exited with code" + exitCode);
            }

        } catch(Exception e) {
            throw new RuntimeException("Failed to download audio: " + e.getMessage());
        }
    }
}
