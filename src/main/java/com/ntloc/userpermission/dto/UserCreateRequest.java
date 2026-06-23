package com.ntloc.userpermission.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class UserCreateRequest {

    @NotBlank(message = "{user.userId.notBlank}")
    @Size(max = 50, message = "{user.userId.tooLong}")
    private String userId;

    @NotBlank(message = "{user.email.notBlank}")
    @Email(message = "{user.email.invalid}")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$", message = "{user.email.pattern}")
    @Size(max = 150, message = "{user.email.tooLong}")
    private String email;

    @NotBlank(message = "{user.fullName.notBlank}")
    @Size(max = 100, message = "{user.fullName.tooLong}")
    private String fullName;

    @NotBlank(message = "{user.password.notBlank}")
    @Size(min = 6, max = 100, message = "{user.password.size}")
    private String password;

    private boolean active = true;

    private Set<Long> groupIds = new HashSet<>();

    public void setUserId(String userId) {
        this.userId = userId == null ? null : userId.trim();
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public void setFullName(String fullName) {
        this.fullName = fullName == null ? null : fullName.trim();
    }
}
