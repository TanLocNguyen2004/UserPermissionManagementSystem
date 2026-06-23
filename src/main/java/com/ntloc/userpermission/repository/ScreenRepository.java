package com.ntloc.userpermission.repository;

import com.ntloc.userpermission.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

    Optional<Screen> findByScreenCode(String screenCode);

    List<Screen> findAllByOrderByScreenCodeAsc();

    @Query("""
            select s
            from Screen s
            where :keyword is null
               or lower(s.screenCode) like lower(concat('%', :keyword, '%'))
               or lower(s.screenName) like lower(concat('%', :keyword, '%'))
               or lower(s.description) like lower(concat('%', :keyword, '%'))
            order by s.screenCode
            """)
    List<Screen> search(@Param("keyword") String keyword);

    boolean existsByScreenCode(String screenCode);

    boolean existsByScreenCodeAndIdNot(String screenCode, Long id);
}
