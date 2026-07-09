package com.twitchclipper.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twitchclipper.backend.model.Spike;
import com.twitchclipper.backend.repository.SpikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.*;

@Service
public class ChatService {
    @Autowired
    private SpikeRepository spikeRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final String PYTHON_AI_URL = "http://localhost:8000/api/analyse";
    public List<Spike> analyseChat(Long jobId, String chatFilePath, String audioFilePath, int sensitivity, List<String> keywords) {
        try {
            System.out.println("[Java] Sending media parameters over to Python AI Service ");

            Map<String, Object> requestPayload = new HashMap<>();
            requestPayload.put("jobId", jobId);
            requestPayload.put("chatFilePath", chatFilePath);
            requestPayload.put("audioFilePath", audioFilePath);
            requestPayload.put("sensitivity", sensitivity);
            requestPayload.put("keywords", keywords);

            String requestBodyJson = objectMapper.writeValueAsString(requestPayload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(PYTHON_AI_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBodyJson))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if(response.statusCode() != 200) {
                throw new RuntimeException("Python AI Service responded with status code: " + response.statusCode());
            }

            List<Spike> spikes = objectMapper.readValue(
                    response.body(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Spike.class)
            );

            for (Spike spike : spikes) {
                spikeRepository.save(spike);
            }
            System.out.println("[Java] Successfully imported " + spikes.size() + " spikes from Python brain.");
            return spikes;
        } catch (Exception e)
        {
            throw new RuntimeException("Failed to analyse chat: " + e.getMessage());
        }
    }


}
