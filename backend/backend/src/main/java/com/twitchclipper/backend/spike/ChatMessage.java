package com.twitchclipper.backend.spike;

public class ChatMessage {
    private final int timesTampSeconds;
    private final String username;
    private final String text;
    public ChatMessage(int timesTampSeconds, String username, String text) {
        this.timesTampSeconds = timesTampSeconds;
        this.username = username;
        this.text = text;
    }
    public int getTimesTampSeconds() {return timesTampSeconds;}
    public String getUsername() {return username;}
    public String getText() {return text;}
}
