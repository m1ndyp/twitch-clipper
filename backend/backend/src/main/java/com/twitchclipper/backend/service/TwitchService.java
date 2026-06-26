package com.twitchclipper.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class TwitchService {
    @Value("${twitch.client-id}")
    private String clientId;
    @Value("${twitch.client-secret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private String accessToken;

    public void authenticate()
    {
        String url = "https://id.twitch.tv/oauth2/token"
                        +"?client_id=" + clientId
                        +"&client_secret=" + clientSecret
                        +"&grant_type=client_credentials";
        ResponseEntity<Map> response = restTemplate.postForEntity(url, null, Map.class);
        this.accessToken = (String) response.getBody().get("access_token");
        System.out.println("Twitch access token obtained " + accessToken);
    }
}
