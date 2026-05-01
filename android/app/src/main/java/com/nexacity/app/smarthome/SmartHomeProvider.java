package com.nexacity.app.smarthome;
import java.util.List;
import java.util.function.Consumer;
public interface SmartHomeProvider {
    String getName();
    void connect(Consumer<Boolean> onResult);
    void getDevices(Consumer<List<SmartDevice>> onResult);
    void toggle(String deviceId, boolean on, Consumer<Boolean> onDone);
    void execute(String deviceId, DeviceCommand cmd, Consumer<Boolean> onDone);
    void disconnect();
}