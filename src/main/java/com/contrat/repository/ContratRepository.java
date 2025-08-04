package com.contrat.repository;

import com.contrat.entity.Contrat;
import com.contrat.entity.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findByReference(String reference);
    boolean existsByReference(String reference);
    
    List<Contrat> findByFournisseur(Fournisseur fournisseur);
    
    List<Contrat> findByStatut(String statut);
    
    List<Contrat> findByType(String type);
    
    @Query("SELECT c FROM Contrat c WHERE c.dateFin BETWEEN :startDate AND :endDate AND c.statut = 'ACTIF'")
    List<Contrat> findContratsExpirantEntre(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
    
    @Query("SELECT c FROM Contrat c WHERE c.dateFin <= :date AND c.statut = 'ACTIF'")
    List<Contrat> findContratsExpirantAvant(@Param("date") LocalDate date);
    
    @Query("SELECT c FROM Contrat c WHERE c.reference LIKE %:search% OR c.objet LIKE %:search% OR c.fournisseur.raisonSociale LIKE %:search%")
    List<Contrat> searchContrats(@Param("search") String search);
} 