package com.ntloc.userpermission.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
public class PermissionUpdateRequest {

    private List<PermissionCell> permissions = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PermissionCell {
        private Long groupId;
        private Long screenId;
        private boolean canView;
        private boolean canEdit;
    }
}
