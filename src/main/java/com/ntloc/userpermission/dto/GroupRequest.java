package com.ntloc.userpermission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GroupRequest {

    @NotBlank(message = "{group.code.notBlank}")
    @Size(max = 50, message = "{group.code.tooLong}")
    @Pattern(regexp = "^ROLE_[A-Z0-9_]+$", message = "{group.code.pattern}")
    private String groupCode;

    @NotBlank(message = "{group.name.notBlank}")
    @Size(max = 100, message = "{group.name.tooLong}")
    private String groupName;

    @Size(max = 255, message = "{group.description.tooLong}")
    private String description;

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode == null ? null : groupCode.trim().toUpperCase();
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName == null ? null : groupName.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
    }
}
