package com.gitvet.repository;

import com.gitvet.model.Veterinario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Integer> {
    Optional<Veterinario> findByCrmvIgnoreCase(String crmv);
    boolean existsByCrmvIgnoreCase(String crmv);
}
