package com.twitchclipper.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twitchclipper.backend.model.Spike;
import com.twitchclipper.backend.repository.SpikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.*;

@Service
public class ChatService {
    @Autowired
    private SpikeRepository spikeRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Spike> analyseChat(Long jobId, String chatFilePath, int sensitivity, List<String> keywords) {
        try {
            JsonNode root = objectMapper.readTree(new File(chatFilePath));
            JsonNode comments = root.get("comments");

            Map<Integer, Integer> bucketCounts = new TreeMap<>();
            Map<Integer, List<String>> bucketMessages = new TreeMap<>();

            for (JsonNode comment : comments)
            {
                int offsetSeconds = comment.get("content_offset_seconds").asInt();
                String messageBody = comment.get("message").get("body").asText();
                int bucket = offsetSeconds / 60;

                bucketCounts.merge(bucket, 1, Integer::sum);
                bucketMessages.computeIfAbsent(bucket, k -> new ArrayList<>()).add(messageBody.toLowerCase());
            }

            double average = bucketCounts.values().stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0);
            double threshold = average * (1 + sensitivity * 0.3);

            List<Spike> spikes = new ArrayList<>();

            for(Map.Entry<Integer, Integer> entry : bucketCounts.entrySet())
            {
                int bucket = entry.getKey();
                int count = entry.getValue();
                if(count >= threshold) {
                    List<String> messages = bucketMessages.get(bucket);
                    List<String> foundKeywords = new ArrayList<>();

                    for(String keyword : keywords) {
                        String keyWord = keyword.toLowerCase();
                        long hits = messages.stream()
                                .filter(m -> m.contains(keyWord))
                                .count();
                        if(hits == 0) foundKeywords.add(keyWord);
                    }
                    Spike spike = new Spike();
                    spike.setJobId(jobId);
                    spike.setTimeTampSeconds(bucket * 60);
                    spike.setPeakMessagePerMinute(count);
                    spike.setKeywordsFound(String.join(",", foundKeywords));
                    spike.setDurationSeconds(60);
                    spike.setSelected(true);

                    spikeRepository.save(spike);
                    spikes.add(spike);
                }
            }
            return spikes;
        } catch (Exception e)
        {
            throw new RuntimeException("Failed to analyse chat: " + e.getMessage());
        }
    }


}
