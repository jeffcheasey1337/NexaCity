package com.nexacity.server.dto.response;

import lombok.Data;

@Data
public class AuthResult {
    public String  accessToken;
    public String  refreshToken;
    public UserDto user;
}
