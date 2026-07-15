package com.twitchclipper.backend.spike;

import com.twitchclipper.backend.spike.signals.SpikeSignal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SpikeRatingCalculator {
    private final List<SpikeSignal> signals;

    public SpikeRatingCalculator(List<SpikeSignal> signals){
        this.signals = signals;
    }

    public static class RatingResult { //rating result, ktory patri triede
        public final double rating;
        public final Map<String, Double> signalBreakdown;

        public RatingResult(double rating, Map<String, Double> signalBreakdown) {
            this.rating = rating;
            this.signalBreakdown = signalBreakdown;
        }
    }

    private double normalize(double value, double ceiling) {
        return Math.min(1.0, Math.max(0.0, value / ceiling));
    }

    public RatingResult rate(List<ChatMessage> windowMessages, ChatBaseline baseline){
        double total = 0;
        Map<String, Double> breakdown = new LinkedHashMap<>();

        for(SpikeSignal signal : signals){
            double raw = signal.score(windowMessages, baseline);
            double normalized = normalize(raw, signal.getNormalizationCeiling());
            double contribution = signal.getWeight() * normalized;

            total += contribution;
            breakdown.put(signal.getName(), raw);
        }
        return new RatingResult(total, breakdown);
    }
}
