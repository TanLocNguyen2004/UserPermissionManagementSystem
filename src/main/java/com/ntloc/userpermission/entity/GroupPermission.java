package com.ntloc.userpermission.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GroupPermission {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private GroupPermissionId id = new GroupPermissionId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("groupId")
    @JoinColumn(name = "group_id", nullable = false)
    private UserGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("screenId")
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(name = "can_view")
    private boolean canView;

    @Column(name = "can_edit")
    private boolean canEdit;

    public GroupPermission(UserGroup group, Screen screen, boolean canView, boolean canEdit) {
        this.id = new GroupPermissionId(group.getId(), screen.getId());
        this.group = group;
        this.screen = screen;
        this.canView = canView;
        this.canEdit = canEdit;
    }
}
