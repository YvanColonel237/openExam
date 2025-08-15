// In FiliereRepository.java
package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FiliereRepository extends JpaRepository<Filiere, Integer> {
    Optional<Filiere> findByNomFiliere(String nomFiliere);
    Optional<Filiere> findByCodeFiliere(String codeFiliere);
}