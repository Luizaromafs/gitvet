package com.gitvet.repository;

import com.gitvet.model.Consulta;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConsultaRepository extends JpaRepository<Consulta, Integer> {

    List<Consulta> findByAnimalIdAnimalOrderByDataConsultaDesc(Integer idAnimal);

    List<Consulta> findAllByOrderByDataConsultaDesc();

    boolean existsByVeterinarioIdVeterinario(Integer idVeterinario);

    @Query("SELECT COUNT(c) FROM Consulta c")
    long contarConsultas();

    @Query("SELECT COALESCE(SUM(c.valorTotal), 0) FROM Consulta c")
    BigDecimal somarValoresConsultas();

    @Query("SELECT COALESCE(AVG(c.valorTotal), 0) FROM Consulta c")
    Double mediaValoresConsultas();

    @Query("SELECT COALESCE(MAX(c.valorTotal), 0) FROM Consulta c")
    BigDecimal maiorValorConsulta();

    @Query("SELECT COALESCE(MIN(c.valorTotal), 0) FROM Consulta c")
    BigDecimal menorValorConsulta();
}
