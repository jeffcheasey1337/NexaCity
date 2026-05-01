package com.nexacity.server.dto.response;

import lombok.Data;

@Data
public class UserDto {
    public long   id;
    public String name;
    public String email;
    public String role;
    public String avatarUrl;
    public int    nexaCoins;
    public int    level;
    public int    xpPoints;
}
