package com.ntloc.userpermission.repository;

import com.ntloc.userpermission.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserId(String userId);

    @EntityGraph(attributePaths = "groups")
    @Query("select u from User u where u.userId = :userId")
    Optional<User> findByUserIdWithGroups(@Param("userId") String userId);

    @EntityGraph(attributePaths = "groups")
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdWithGroups(@Param("id") Long id);

    @EntityGraph(attributePaths = "groups")
    @Query("""
            select distinct u
            from User u
            left join u.groups g
            where :keyword is null
               or lower(u.userId) like lower(concat('%', :keyword, '%'))
               or lower(u.email) like lower(concat('%', :keyword, '%'))
               or lower(u.fullName) like lower(concat('%', :keyword, '%'))
            order by u.userId
            """)
    List<User> search(@Param("keyword") String keyword);

    List<User> findByGroups_IdOrderByUserIdAsc(Long groupId);

    @Query("""
            select count(distinct u)
            from User u
            join u.groups g
            where u.active = true
              and g.groupCode = :groupCode
            """)
    long countActiveUsersByGroupCode(@Param("groupCode") String groupCode);

    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);

    boolean existsByUserIdAndIdNot(String userId, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);
}
