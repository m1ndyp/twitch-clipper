package com.twitchclipper.backend.spike;

import java.util.List;

public class SpikeAnalyzer {

    private final MessageBucketer bucketer;
    private final int scoringWindowSeconds;

    public SpikeAnalyzer(MessageBucketer bucketer, int scoringWindowSeconds) {
        this.bucketer = bucketer;
        this.scoringWindowSeconds = scoringWindowSeconds;
    }

    public List<ScoredSpike> analyse (List<ChatMessage> messages, int videoDurationSeconds, double sensitivity) {
        int[] bucketCounts = bucketer.bucketCounts(messages, videoDurationSeconds);
        List<SpikeCandidate> candidates = bucketer.findRisingSpikeCandidates(bucketCounts, sensitivity);
        ChatBaseline baseline = ChatBaseline.compute(messages);
    }
}
