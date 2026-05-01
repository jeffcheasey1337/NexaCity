package com.nexacity.app.smarthome;
import java.util.HashMap;
import java.util.Map;
public class DeviceCommand {
    public String type;
    public boolean on;
    public int brightness, r, g, b, curtainPosition;
    public float temperature;
    public boolean locked;
    public Map<String, Object> params = new HashMap<>();
    public static DeviceCommand toggle(boolean on) {
        DeviceCommand c = new DeviceCommand(); c.type = "ON_OFF"; c.on = on; return c;
    }
    public static DeviceCommand turnOn()  { return toggle(true);  }
    public static DeviceCommand turnOff() { return toggle(false); }
    public static DeviceCommand brightness(int val) {
        DeviceCommand c = new DeviceCommand(); c.type = "BRIGHTNESS"; c.brightness = val; return c;
    }
    public static DeviceCommand color(int r, int g, int b) {
        DeviceCommand c = new DeviceCommand(); c.type = "COLOR"; c.r = r; c.g = g; c.b = b; return c;
    }
    public static DeviceCommand temperature(double temp) {
        DeviceCommand c = new DeviceCommand(); c.type = "TEMPERATURE"; c.temperature = (float)temp; return c;
    }
    public static DeviceCommand lock(boolean locked) {
        DeviceCommand c = new DeviceCommand(); c.type = "LOCK"; c.locked = locked; return c;
    }
    public static DeviceCommand curtain(int position) {
        DeviceCommand c = new DeviceCommand(); c.type = "CURTAIN"; c.curtainPosition = position; return c;
    }
}