package com.twitchclipper.backend.spike.signals;

import com.twitchclipper.backend.spike.ChatBaseline;
import com.twitchclipper.backend.spike.ChatMessage;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UniqueChatterSignal implements SpikeSignal {
    @Override
    public double score(List<ChatMessage> windowMessages, ChatBaseline baseline) {
        if(windowMessages.isEmpty()) return 0;

        Set<String> uniqueUsers = windowMessages.stream()
                .map(ChatMessage::getUsername)
                .collect(Collectors.toSet());
        double windowRatio = (double) uniqueUsers.size() / windowMessages.size();
        return windowRatio - baseline.getAvgUniqueChatterRatio();
    }

    @Override
    public double getWeight() {
        return 0.20;
    }

    @Override
    public double getNormalizationCeiling() {
        return 0.4;
    }

    @Override
    public String getName() {
        return "uniqueChatterBoost";
    }
}
