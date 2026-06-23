package com.ntloc.userpermission.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupPermissionId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "group_id")
    private Long groupId;

    @Column(name = "screen_id")
    private Long screenId;
}
