package com.twitchclipper.backend.spike;

import java.util.List;

public interface SpikeSignal {
    double score(List<ChatMessage> windowMessages, ChatBaseline baseline);
    double getWeight();
    double getNormalizationCeiling();
    String getName();
}
