package com.twitchclipper.backend.spike.signals;

import com.twitchclipper.backend.spike.ChatBaseline;
import com.twitchclipper.backend.spike.ChatMessage;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Weak-but-useful supporting signal: ratio of mostly-uppercase messages,
 * relative to the stream's own baseline caps ratio (some chats are just
 * caps-heavy by default). Short reactions ("W", "GG") are excluded so they
 * don't inflate the ratio without representing real excitement.
 * Given the lowest weight since caps also spikes during arguments/flaming,
 * not just hype.
 */
public class CapsRatioSignal implements SpikeSignal {

    @Override
    public double score(List<ChatMessage> windowMessages, ChatBaseline baseline) {
        List<ChatMessage> longEnough = windowMessages.stream()
                .filter(m -> m.getText().length() > 4)
                .collect(Collectors.toList());

        if (longEnough.isEmpty()) return 0;

        long capsCount = longEnough.stream().filter(this::isMostlyUppercase).count();
        double windowRatio = (double) capsCount / longEnough.size();

        return windowRatio - baseline.getAvgCapsRatio(); // boost over normal
    }

    private boolean isMostlyUppercase(ChatMessage m) {
        String text = m.getText();
        long letters = text.chars().filter(Character::isLetter).count();
        long uppers = text.chars().filter(Character::isUpperCase).count();
        return letters > 0 && ((double) uppers / letters) > 0.7;
    }

    @Override
    public double getWeight() { return 0.15; }

    @Override
    public double getNormalizationCeiling() { return 0.4; }

    @Override
    public String getName() { return "capsRatioBoost"; }
}