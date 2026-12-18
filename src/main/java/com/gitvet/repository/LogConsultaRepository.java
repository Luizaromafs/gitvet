package com.gitvet.repository;

import com.gitvet.model.LogConsulta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogConsultaRepository extends JpaRepository<LogConsulta, Integer> {
    List<LogConsulta> findAllByOrderByDataLogDesc();
}
