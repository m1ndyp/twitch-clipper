package com.twitchclipper.backend.spike;

public class SpikeCandidate {
    private final int timesTampSeconds;
    private final double messageRateZScore;

    public SpikeCandidate(int timesTampSeconds, double messageRateZScore) {
        this.timesTampSeconds = timesTampSeconds;
        this.messageRateZScore = messageRateZScore;
    }

    public int getTimesTampSeconds() { return timesTampSeconds; }
    public double getMessageRateZScore() { return messageRateZScore; }
}
