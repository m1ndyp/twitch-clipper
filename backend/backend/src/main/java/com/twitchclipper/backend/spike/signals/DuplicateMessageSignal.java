package com.twitchclipper.backend.spike.signals;

import com.twitchclipper.backend.spike.ChatBaseline;
import com.twitchclipper.backend.spike.ChatMessage;

import java.util.*;

public class DuplicateMessageSignal implements SpikeSignal {
    @Override
    public double score(List<ChatMessage> windowMessages, ChatBaseline baseline) {
        if(windowMessages.isEmpty()) return 0;
        Map<String, Set<String>> normalizedTextToUsers = new HashMap<>();
        for(ChatMessage m : windowMessages) {
            String normalized = normalize(m.getText());
            normalizedTextToUsers
                    .computeIfAbsent(normalized, k -> new HashSet())
                    .add(m.getUsername());
        }

        int maxUniqueUsersOnSameText = normalizedTextToUsers.values().stream()
                .mapToInt(Set::size)
                .max()
                .orElse(0);

        long totalUniqueUsers = windowMessages.stream()
                .map(ChatMessage::getUsername)
                .distinct()
                .count();

        if (totalUniqueUsers == 0) return 0;
        return (double) maxUniqueUsersOnSameText / totalUniqueUsers;
    }

    private String normalize(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9\\s]", "").trim();
    }

    @Override
    public double getWeight() {
        return 0.25;
    }

    @Override
    public double getNormalizationCeiling() {
        return 0.9;
    }

    @Override
    public String getName() {
        return "duplicateMessageBoost";
    }
}
