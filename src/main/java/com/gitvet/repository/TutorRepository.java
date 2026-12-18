package com.gitvet.repository;

import com.gitvet.model.Tutor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, Integer> {
    Optional<Tutor> findByCpf(String cpf);
    Optional<Tutor> findByEmailIgnoreCase(String email);
    boolean existsByCpf(String cpf);
    boolean existsByEmailIgnoreCase(String email);
}
