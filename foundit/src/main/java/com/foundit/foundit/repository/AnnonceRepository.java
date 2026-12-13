package com.foundit.foundit.repository;

import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    
    List<Annonce> findAllByOrderByDatePublicationDesc();

    // mes annonces  
    List<Annonce> findByUtilisateurIdOrderByDatePublicationDesc(Long utilisateurId);

    // filtres pour la consultation
    List<Annonce> findByTypeOrderByDatePublicationDesc(TypeAnnonce type);

    List<Annonce> findByStatutOrderByDatePublicationDesc(StatutAnnonce statut);

    List<Annonce> findByCategorieOrderByDatePublicationDesc(Categorie categorie);

    // recherche par mot cle dans le titre
    List<Annonce> findByTitreContainingIgnoreCase(String motCle);

    // yal9a les annonces du type oppose qui sont encore active (utile lel les correspondances)
    List<Annonce> findByTypeAndStatut(TypeAnnonce type, StatutAnnonce statut);
}
