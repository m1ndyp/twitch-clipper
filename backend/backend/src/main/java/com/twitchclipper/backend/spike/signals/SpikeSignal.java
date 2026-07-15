package com.twitchclipper.backend.spike.signals;

import com.twitchclipper.backend.spike.ChatBaseline;
import com.twitchclipper.backend.spike.ChatMessage;

import java.util.List;

public interface SpikeSignal {
    double score(List<ChatMessage> windowMessages, ChatBaseline baseline);
    double getWeight();
    double getNormalizationCeiling();
    String getName();
}
