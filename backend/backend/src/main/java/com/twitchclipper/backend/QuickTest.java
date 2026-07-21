package com.twitchclipper.backend;

import com.twitchclipper.backend.spike.ChatMessage;
import com.twitchclipper.backend.spike.MessageBucketer;
import com.twitchclipper.backend.spike.ScoredSpike;
import com.twitchclipper.backend.spike.SpikeAnalyzer;
import com.twitchclipper.backend.spike.parsing.ChatFileParser;

import java.util.List;

public class QuickTest {
    public static void main(String[] args) throws Exception {
        List<ChatMessage> messages = new ChatFileParser().parse("C:/Users/Egor/Desktop/chat.json");
        System.out.println("Parsed " + messages.size() + " messages");

        int videoDurationSeconds = messages.stream()
                .mapToInt(ChatMessage::getTimesTampSeconds)
                .max()
                .orElse(0);
        System.out.println("Video duration: " + videoDurationSeconds + "s");

        SpikeAnalyzer analyzer = new SpikeAnalyzer(new MessageBucketer(10, 12), 20);
        List<ScoredSpike> results = analyzer.analyse(messages, videoDurationSeconds, 3.0); // try sensitivity=3 first

        for (ScoredSpike spike : results) {
            System.out.println(spike);
        }
    }
}