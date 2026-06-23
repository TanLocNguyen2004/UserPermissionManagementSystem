package com.ntloc.userpermission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {

    @NotBlank(message = "{password.current.notBlank}")
    private String currentPassword;

    @NotBlank(message = "{password.new.notBlank}")
    @Size(min = 6, max = 100, message = "{password.new.size}")
    private String newPassword;

    @NotBlank(message = "{password.confirm.notBlank}")
    private String confirmPassword;
}
