package com.nexacity.app.model;
import java.util.List;
public class StoryPreview {
    public long id, userId;
    public String userName, avatarUrl, userAvatarUrl;
    public boolean isViewed, hasNew;
    public List<StoryModel> stories;
}