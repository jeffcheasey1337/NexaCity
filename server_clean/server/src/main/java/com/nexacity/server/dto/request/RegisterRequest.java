package com.nexacity.server.dto.request;

import lombok.Data;

@Data
public class RegisterRequest {
    public String name;
    public String email;
    public String password;
}
