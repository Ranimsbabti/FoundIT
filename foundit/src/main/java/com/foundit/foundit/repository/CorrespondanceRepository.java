package com.foundit.foundit.repository;

import com.foundit.foundit.entity.Correspondance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CorrespondanceRepository extends JpaRepository<Correspondance, Long> {

    boolean existsByAnnoncePerdueIdAndAnnonceTrouveeId(Long perdueId, Long trouveeId);

    @Query("""
        select c from Correspondance c
        where c.annoncePerdue.id = :id or c.annonceTrouvee.id = :id
        order by c.score desc
        """)
    List<Correspondance> findByAnnonceId(@Param("id") Long id);

    @Modifying
    @Query("""
        delete from Correspondance c
        where c.annoncePerdue.id = :id or c.annonceTrouvee.id = :id
        """)
    void deleteByAnnonceId(@Param("id") Long id);
}
