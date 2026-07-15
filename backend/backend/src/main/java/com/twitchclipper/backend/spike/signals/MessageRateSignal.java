package com.twitchclipper.backend.spike.signals;

import com.twitchclipper.backend.spike.ChatBaseline;
import com.twitchclipper.backend.spike.ChatMessage;

import java.util.List;

public class MessageRateSignal implements SpikeSignal {
    private final double precomputedZScore;
    public MessageRateSignal(double precomputedZScore){
        this.precomputedZScore = precomputedZScore;
    }
    @Override
    public double score(List<ChatMessage> windowMessages, ChatBaseline baseline) {
        return precomputedZScore;
    }

    @Override
    public double getWeight() {
        return 0.40;
    }

    @Override
    public double getNormalizationCeiling() {
        return 6.0;
    }

    @Override
    public String getName() {
        return "messageRateSignal";
    }
}
