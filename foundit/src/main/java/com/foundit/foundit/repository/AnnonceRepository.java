package com.foundit.foundit.repository;

import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // ---------- requetes JPQL ----------

    // recherche multicritere : chaque critere est facultatif (null = pas de filtre)
    // motCle doit etre deja en minuscules
    @Query("""
        select a from Annonce a
        where (:type is null or a.type = :type)
          and (:statut is null or a.statut = :statut)
          and (:categorie is null or a.categorie = :categorie)
          and (:motCle is null
               or lower(a.titre) like concat('%', :motCle, '%')
               or lower(a.description) like concat('%', :motCle, '%')
               or lower(a.lieu) like concat('%', :motCle, '%'))
        order by a.datePublication desc
        """)
    List<Annonce> rechercherMulticritere(@Param("type") TypeAnnonce type,
                                         @Param("statut") StatutAnnonce statut,
                                         @Param("categorie") Categorie categorie,
                                         @Param("motCle") String motCle);

    // statistiques : chaque ligne = [valeur, nombre]
    @Query("select a.type, count(a) from Annonce a group by a.type")
    List<Object[]> compterParType();

    @Query("select a.statut, count(a) from Annonce a group by a.statut")
    List<Object[]> compterParStatut();

    @Query("select a.categorie, count(a) from Annonce a group by a.categorie order by count(a) desc")
    List<Object[]> compterParCategorie();
}
