package com.example.leao.model;

public class DeviceInfo {
    private final String deviceId;
    private final String manufacturer;
    private final String model;
    private final String androidVersion;
    private final int sdkVersion;
    private final long timestamp;

    public DeviceInfo(String deviceId, String manufacturer, String model, String androidVersion, int sdkVersion, long timestamp) {
        this.deviceId = deviceId;
        this.manufacturer = manufacturer;
        this.model = model;
        this.androidVersion = androidVersion;
        this.sdkVersion = sdkVersion;
        this.timestamp = timestamp;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModel() {
        return model;
    }

    public String getAndroidVersion() {
        return androidVersion;
    }

    public int getSdkVersion() {
        return sdkVersion;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
