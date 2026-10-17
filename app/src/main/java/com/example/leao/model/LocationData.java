package com.example.leao.model;

public class LocationData {
    private final String deviceId;
    private final double latitude;
    private final double longitude;
    private final long timestamp;

    public LocationData(String deviceId, double latitude, double longitude, long timestamp) {
        this.deviceId = deviceId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = timestamp;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
