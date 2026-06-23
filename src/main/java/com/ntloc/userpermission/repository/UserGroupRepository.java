package com.ntloc.userpermission.repository;

import com.ntloc.userpermission.entity.UserGroup;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {

    Optional<UserGroup> findByGroupCode(String groupCode);

    List<UserGroup> findAllByOrderByGroupCodeAsc();

    @EntityGraph(attributePaths = "users")
    @Query("select g from UserGroup g where g.id = :id")
    Optional<UserGroup> findByIdWithUsers(@Param("id") Long id);

    @Query("""
            select g
            from UserGroup g
            where :keyword is null
               or lower(g.groupCode) like lower(concat('%', :keyword, '%'))
               or lower(g.groupName) like lower(concat('%', :keyword, '%'))
               or lower(g.description) like lower(concat('%', :keyword, '%'))
            order by g.groupCode
            """)
    List<UserGroup> search(@Param("keyword") String keyword);

    boolean existsByGroupCode(String groupCode);

    boolean existsByGroupCodeAndIdNot(String groupCode, Long id);
}
