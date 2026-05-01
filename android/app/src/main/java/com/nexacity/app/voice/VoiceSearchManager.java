package com.nexacity.app.voice;
import android.content.Context;
public class VoiceSearchManager {
    public interface OnResult { void onResult(String text); void onError(String msg); }
    private final Context ctx;
    public VoiceSearchManager(Context ctx) { this.ctx = ctx; }
    public void startListening(OnResult cb) { cb.onError("Voice not implemented"); }
    public void stopListening() {}
    public boolean isListening() { return false; }
}