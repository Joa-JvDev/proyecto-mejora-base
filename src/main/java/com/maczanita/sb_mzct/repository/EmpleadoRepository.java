package com.maczanita.sb_mzct.repository;

import com.maczanita.sb_mzct.entity.EmpleadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends JpaRepository<EmpleadoEntity, Long> {

    boolean existsByDni(String dni);

}
