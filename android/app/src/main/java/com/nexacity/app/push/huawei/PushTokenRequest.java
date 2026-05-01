package com.nexacity.app.push.huawei;
public class PushTokenRequest {
    public String token, platform;
    public PushTokenRequest(String token) { this.token = token; this.platform = "HMS"; }
    public PushTokenRequest(String token, String platform) { this.token = token; this.platform = platform; }
}