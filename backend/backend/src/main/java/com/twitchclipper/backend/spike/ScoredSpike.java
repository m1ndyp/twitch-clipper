package com.twitchclipper.backend.spike;

import java.util.Map;

public class ScoredSpike {
    private final int timestampSeconds;
    private final double rating;
    private final Map<String, Double> signalBreakdown;

    public ScoredSpike(int timestampSeconds, double rating, Map<String, Double> signalBreakdown){
        this.timestampSeconds = timestampSeconds;
        this.rating = rating;
        this.signalBreakdown = signalBreakdown;
    }

    public int getTimestampSeconds() { return timestampSeconds; }
    public double getRating() { return rating; }
    public Map<String, Double> getSignalBreakdown() { return signalBreakdown; }

    @Override
    public String toString() {
        return String.format("t=%ds | rating=%.2f | %s", timestampSeconds, rating, signalBreakdown);
    }
}
