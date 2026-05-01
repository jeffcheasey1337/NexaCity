package com.nexacity.app.model;
public class FirebaseAuthRequest {
    public String idToken, provider;
    public FirebaseAuthRequest() {}
    public FirebaseAuthRequest(String idToken, String provider) {
        this.idToken = idToken;
        this.provider = provider;
    }
}