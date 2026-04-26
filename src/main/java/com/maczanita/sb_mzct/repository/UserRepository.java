package com.maczanita.sb_mzct.repository;

import com.maczanita.sb_mzct.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    @Query("""
        SELECT u FROM UserEntity u 
        LEFT JOIN FETCH u.rol r 
        LEFT JOIN FETCH r.permisos 
        LEFT JOIN FETCH u.sucursal 
        WHERE u.username = :username
    """)
    Optional<UserEntity> findByUsernameWithRolAndPermisos(@Param("username") String username);
}
