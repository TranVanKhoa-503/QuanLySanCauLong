package org.example.baitap.dto;

import lombok.Data;

@Data
public class ChatMessage {
    private String sender;
    private String content;
    private String type; // Ví dụ: "CHAT" hoặc "JOIN"
}