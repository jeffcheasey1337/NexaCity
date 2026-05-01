package com.nexacity.app.games;
public class GameInfo {
    public String name, description, difficulty, fragmentTag;
    public int icon;
    public int[] rewards;
    public GameInfo(String name, String desc, int icon, String diff, int[] rewards, String tag) {
        this.name = name; this.description = desc; this.icon = icon;
        this.difficulty = diff; this.rewards = rewards; this.fragmentTag = tag;
    }
}