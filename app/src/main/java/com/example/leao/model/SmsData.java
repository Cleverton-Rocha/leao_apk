package com.example.leao.model;

public class SmsData {
    private final String deviceId;
    private final String sender;
    private final String body;
    private final Long timestamp;

    public SmsData(String deviceId, String sender, String body, Long timestamp) {
        this.deviceId = deviceId;
        this.sender = sender;
        this.body = body;
        this.timestamp = timestamp;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getSender() {
        return sender;
    }

    public String getBody() {
        return body;
    }

    public Long getTimestamp() {
        return timestamp;
    }
}
