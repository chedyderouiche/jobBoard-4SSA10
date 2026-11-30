package com.awd.amendesservice.repository;

import com.awd.amendesservice.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {
    // Spring génère la requête SQL tout seul pour trouver les amendes d'un utilisateur
    List<Fine> findByUserId(Long userId);
}