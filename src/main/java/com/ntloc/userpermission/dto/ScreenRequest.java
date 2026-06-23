package com.ntloc.userpermission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ScreenRequest {

    @NotBlank(message = "{screen.code.notBlank}")
    @Size(max = 50, message = "{screen.code.tooLong}")
    @Pattern(regexp = "^SCREEN_[A-Z0-9_]+$", message = "{screen.code.pattern}")
    private String screenCode;

    @NotBlank(message = "{screen.name.notBlank}")
    @Size(max = 100, message = "{screen.name.tooLong}")
    private String screenName;

    @Size(max = 255, message = "{screen.description.tooLong}")
    private String description;

    public void setScreenCode(String screenCode) {
        this.screenCode = screenCode == null ? null : screenCode.trim().toUpperCase();
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName == null ? null : screenName.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
    }
}
