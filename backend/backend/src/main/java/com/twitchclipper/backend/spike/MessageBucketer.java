package com.twitchclipper.backend.spike;

import java.util.ArrayList;
import java.util.List;

public class MessageBucketer {
    private final int bucketSizeSeconds;
    private final int rollingWindowBuckets;

    public MessageBucketer(int bucketSizeSeconds, int rollingWindowBuckets) {
        this.bucketSizeSeconds = bucketSizeSeconds;
        this.rollingWindowBuckets = rollingWindowBuckets;
    }

    public int[] bucketCounts(List<ChatMessage> messages, int videoDurationSeconds) {
        int numBuckets = (videoDurationSeconds / bucketSizeSeconds) + 1;
        int[] counts = new int[numBuckets];
        for(ChatMessage message : messages) {
            int idx = message.getTimesTampSeconds() / bucketSizeSeconds;
            if(idx < numBuckets) counts[idx] ++;
        }
        return counts;
    }

    private double computeZScore(int[] counts, int bucketIndex){
        int start = Math.max(0, bucketIndex - rollingWindowBuckets);
        double mean = 0;
        for(int i = start; i < bucketIndex; i++) mean +=counts[i];

        mean /= Math.max(1, bucketIndex - start);

        double variance = 0;
        for(int i = start; i < bucketIndex; i++) variance +=  Math.pow(counts[i] - mean, 2);

        double std = Math.sqrt(variance / Math.max(1, bucketIndex - start));

        return std == 0 ? 0 : (counts[bucketIndex] - mean) / std;
    }

    private int bucketIndexOf(SpikeCandidate candidate) {
        return candidate.getTimesTampSeconds() / bucketSizeSeconds;
    }

    public List<SpikeCandidate> findRisingSpikeCandidates (int[] counts, double sensitivity) {
        List<SpikeCandidate> candidates = new ArrayList<>();
        for(int i = rollingWindowBuckets; i < counts.length; i++) {
            double zScore = computeZScore(counts, i);
            boolean wasRisingAlready = !candidates.isEmpty()
                    && bucketIndexOf(candidates.get(candidates.size() - 1)) >= i - 2;

            if (zScore > sensitivity && !wasRisingAlready) {
                int timestamp = i * bucketSizeSeconds;
                candidates.add(new SpikeCandidate(timestamp, zScore));
            }
        }
        return candidates;
    }

    public int getBucketSizeSeconds() { return bucketSizeSeconds; }
}
