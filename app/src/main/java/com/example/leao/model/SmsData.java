package com.example.leao.model;

public class SmsData {
    private String sender;
    private String body;
    private Long timestamp;

    public SmsData(String sender, String body, Long timestamp) {
        this.sender = sender;
        this.body = body;
        this.timestamp = timestamp;
    }
}
