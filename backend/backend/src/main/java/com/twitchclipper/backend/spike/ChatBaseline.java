package com.twitchclipper.backend.spike;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ChatBaseline {
    private final double avgUniqueChatterRatio;
    private final double avgCapsRatio;

    public ChatBaseline(double avgUniqueChatterRatio, double avgCapsRatio) {
        this.avgUniqueChatterRatio = avgUniqueChatterRatio;
        this.avgCapsRatio = avgCapsRatio;
    }

    private static double computeUniqueChatterRatio(List<ChatMessage> messages){
        if(messages.isEmpty()) return 0;
        Set<String> uniqueUsers = messages.stream()
                .map(ChatMessage::getUsername)
                .collect(Collectors.toSet());
        return (double) uniqueUsers.size() / (double) messages.size();
    }

    private static boolean isMostlyUpperCase(ChatMessage m) {
        String text = m.getText();
        long letters = text.chars().filter(Character::isLetter).count();
        long uppers = text.chars().filter(Character::isUpperCase).count();
        return letters > 0 && ((double) (uppers /  letters)) > 0.7;
    }

    private static double computeCapsRatio(List<ChatMessage> messages) {
        if(messages.isEmpty()) return 0;
        List<ChatMessage> longEnough = messages.stream()
                .filter(m->m.getText().length() > 4)
                .collect(Collectors.toList());
        if(longEnough.isEmpty()) return 0;

        long capsCount = longEnough.stream()
                .filter(ChatBaseline::isMostlyUpperCase)
                .count();
        return (double) capsCount / (double) longEnough.size();
    }

    public static ChatBaseline compute(List<ChatMessage> allMessages) {
        double uniqueRatio = computeUniqueChatterRatio(allMessages);
        double capsRatio = computeCapsRatio(allMessages);
        return new ChatBaseline(uniqueRatio, capsRatio);
    }
    
    public double getAvgUniqueChatterRatio() { return avgUniqueChatterRatio; }
    public double getAvgCapsRatio() { return avgCapsRatio; }
}
