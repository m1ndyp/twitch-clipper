package com.twitchclipper.backend.spike.parsing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twitchclipper.backend.spike.ChatMessage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ChatFileParser {

    public List<ChatMessage> parse(String chatFilePath) throws IOException {
        if(chatFilePath == null) return new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode root = objectMapper.readTree(new File(chatFilePath));
        JsonNode commentsNode = root.get("comments");
        if (commentsNode == null) return new ArrayList<>();

        List<ChatMessage> messages = new ArrayList<>();
        for(JsonNode commentNode : commentsNode) {
            try {
                int timestampSeconds = (int) commentNode.get("content_offset_seconds").asDouble();
                String username = commentNode.get("commenter").get("display_name").asText();
                String text = commentNode.get("message").get("body").asText();
                ChatMessage message = new ChatMessage(timestampSeconds, username, text);
                messages.add(message);
            } catch(Exception e) {
                System.out.println(e.getMessage());
            }
        }
        return messages;
    }

}
