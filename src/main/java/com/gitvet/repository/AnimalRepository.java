package com.gitvet.repository;

import com.gitvet.model.Animal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    List<Animal> findByTutorIdTutor(Integer idTutor);
    long countByTutorIdTutor(Integer idTutor);
}
