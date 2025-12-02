package com.oriole.wp.model.dto.user;

import lombok.Data;

@Data
public class ChangePasswordDto {
    private String oldPassword;
    private String newPassword;
    private String token;
}
