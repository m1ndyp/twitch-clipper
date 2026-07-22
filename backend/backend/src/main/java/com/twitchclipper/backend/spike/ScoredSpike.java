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

    public String getFormattedTimestamp() {
        int hours = timestampSeconds / 3600;
        int minutes = (timestampSeconds % 3600) / 60;
        int seconds = timestampSeconds % 60;
        return String.format("%dh%dm%ds", hours, minutes, seconds);
    }

    @Override
    public String toString() {
        return String.format("t=%s | rating=%.2f | %s", getFormattedTimestamp(), rating, signalBreakdown);
    }
}
