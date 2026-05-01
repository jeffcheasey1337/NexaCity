package com.nexacity.app.smarthome.providers;
import android.content.Context;
import com.nexacity.app.smarthome.*;
import java.util.List;
import java.util.function.Consumer;
public class HomeAssistantProvider implements SmartHomeProvider {
    public HomeAssistantProvider(Context ctx) {}
    @Override public String getName() { return "HomeAssistantProvider"; }
    @Override public void connect(Consumer<Boolean> cb) { cb.accept(false); }
    @Override public void getDevices(Consumer<List<SmartDevice>> cb) { cb.accept(new java.util.ArrayList<>()); }
    @Override public void toggle(String id, boolean on, Consumer<Boolean> done) { if (done!=null) done.accept(false); }
    @Override public void execute(String id, DeviceCommand cmd, Consumer<Boolean> done) { if (done!=null) done.accept(false); }
    @Override public void disconnect() {}
}