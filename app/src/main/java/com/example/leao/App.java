package com.example.leao;

import android.app.Application;

import com.example.leao.sync.SyncScheduler;
import com.example.leao.util.DeviceIdManager;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DeviceIdManager.getOrCreate(this);
        SyncScheduler.schedule(this);
    }
}
