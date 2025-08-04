package com.contrat.repository;

import com.contrat.entity.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    
    boolean existsByMatriculeFiscale(String matriculeFiscale);
    
    @Query("SELECT f FROM Fournisseur f WHERE f.raisonSociale LIKE %:search% OR f.matriculeFiscale LIKE %:search% OR f.email LIKE %:search%")
    List<Fournisseur> searchFournisseurs(@Param("search") String search);
    
    List<Fournisseur> findByActif(Boolean actif);
} 