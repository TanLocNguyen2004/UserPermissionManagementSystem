package com.ntloc.userpermission.repository;

import com.ntloc.userpermission.entity.GroupPermission;
import com.ntloc.userpermission.entity.GroupPermissionId;
import com.ntloc.userpermission.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GroupPermissionRepository extends JpaRepository<GroupPermission, GroupPermissionId> {

    Optional<GroupPermission> findByGroup_IdAndScreen_Id(Long groupId, Long screenId);

    List<GroupPermission> findByGroup_IdInAndScreen_ScreenCode(Collection<Long> groupIds, String screenCode);

    @Query("""
            select distinct gp.screen
            from GroupPermission gp
            where gp.group.id in :groupIds
              and gp.canView = true
            order by gp.screen.screenCode
            """)
    List<Screen> findAccessibleScreensByGroupIds(@Param("groupIds") Collection<Long> groupIds);
}
