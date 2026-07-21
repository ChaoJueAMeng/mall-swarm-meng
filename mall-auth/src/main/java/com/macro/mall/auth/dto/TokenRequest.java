package com.macro.mall.auth.dto;

import lombok.Data;

@Data
public class TokenRequest {
    /** password */
    private String grant_type;
    private String username;
    private String password;
    /** admin / portal */
    private String client_id;
}
