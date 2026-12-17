package com.foundit.foundit.repository;

import com.foundit.foundit.entity.Signalement;
import com.foundit.foundit.enums.StatutSignalement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SignalementRepository extends JpaRepository<Signalement, Long> {

    List<Signalement> findAllByOrderByDateSignalementDesc();

    List<Signalement> findByStatutOrderByDateSignalementDesc(StatutSignalement statut);

    boolean existsByAnnonceIdAndUtilisateurIdAndStatut(Long annonceId, Long utilisateurId, StatutSignalement statut);

    @Modifying
    @Query("delete from Signalement s where s.annonce.id = :id")
    void deleteByAnnonceId(@Param("id") Long annonceId);

    @Modifying
    @Query("delete from Signalement s where s.utilisateur.id = :id")
    void deleteByUtilisateurId(@Param("id") Long utilisateurId);
}
