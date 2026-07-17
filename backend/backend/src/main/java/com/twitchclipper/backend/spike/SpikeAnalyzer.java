package com.twitchclipper.backend.spike;

import com.twitchclipper.backend.spike.signals.CapsRatioSignal;
import com.twitchclipper.backend.spike.signals.DuplicateMessageSignal;
import com.twitchclipper.backend.spike.signals.MessageRateSignal;
import com.twitchclipper.backend.spike.signals.UniqueChatterSignal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SpikeAnalyzer {

    private final MessageBucketer bucketer;
    private final int scoringWindowSeconds;

    public SpikeAnalyzer(MessageBucketer bucketer, int scoringWindowSeconds) {
        this.bucketer = bucketer;
        this.scoringWindowSeconds = scoringWindowSeconds;
    }

    private List<ChatMessage> messagesInWindow(List<ChatMessage> messages, int centerTimestamp){
        int windowStart = Math.max(0, centerTimestamp - scoringWindowSeconds / 2);
        int windowEnd = centerTimestamp + scoringWindowSeconds / 2;
        return messages.stream()
                .filter(m -> m.getTimesTampSeconds() >= windowStart && m.getTimesTampSeconds() < windowEnd)
                .collect(Collectors.toList());
    }

    public List<ScoredSpike> analyse (List<ChatMessage> messages, int videoDurationSeconds, double sensitivity) {
        int[] bucketCounts = bucketer.bucketCounts(messages, videoDurationSeconds);
        List<SpikeCandidate> candidates = bucketer.findRisingSpikeCandidates(bucketCounts, sensitivity);
        ChatBaseline baseline = ChatBaseline.compute(messages);

        List<ScoredSpike> results = new ArrayList<>();
        for(SpikeCandidate candidate : candidates) {
            List<ChatMessage> windowMessages = messagesInWindow(messages, candidate.getTimesTampSeconds());

            SpikeRatingCalculator calculator = new SpikeRatingCalculator(List.of(
                    new MessageRateSignal(candidate.getMessageRateZScore()),
                    new UniqueChatterSignal(),
                    new DuplicateMessageSignal(),
                    new CapsRatioSignal()
            ));
            SpikeRatingCalculator.RatingResult result = calculator.rate(windowMessages, baseline);

            results.add(new ScoredSpike(candidate.getTimesTampSeconds(), result.rating, result.signalBreakdown));
        }
        return results;
    }
}
