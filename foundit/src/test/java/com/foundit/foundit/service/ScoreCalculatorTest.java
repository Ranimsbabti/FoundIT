package com.foundit.foundit.service;

import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.enums.Categorie;
import org.junit.jupiter.api.Test;
import org.testng.AssertJUnit;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.testng.AssertJUnit.assertEquals;

/**
 * Tests unitaires du ScoreCalculator.
 * Poids : categorie 30, lieu 15, date 15, titre 25, description 15 = 100.
 * Fenetre de date : 14 jours.
 */
class ScoreCalculatorTest {

    private static final double DELTA = 0.01;

    private static final String TITRE = "Portefeuille noir";
    private static final String DESCRIPTION = "Portefeuille en cuir noir avec des cartes";
    private static final String LIEU = "Bibliothèque";
    private static final LocalDate JOUR_PERTE = LocalDate.of(2026, 12, 10);

    // On evite de deviner les noms des constantes de l'enum Categorie
    private static final Categorie CATEGORIE_A = Categorie.values()[0];
    private static final Categorie CATEGORIE_B = Categorie.values()[1];

    private final ScoreCalculator calculateur = new ScoreCalculator();

    private Annonce annonce(Categorie categorie, String titre, String description,
                            String lieu, LocalDate dateEvenement) {
        Annonce a = new Annonce();
        a.setCategorie(categorie);
        a.setTitre(titre);
        a.setDescription(description);
        a.setLieu(lieu);
        a.setDateEvenement(dateEvenement);
        return a;
    }

    @Test
    void annoncesIdentiques_scoreMaximal() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);

        AssertJUnit.assertEquals(100.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void annoncesSansRapport_scoreNul() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_B, "Clé USB rouge", "Clé USB Kingston 32 Go",
                "Amphi A", JOUR_PERTE.plusDays(30));

        AssertJUnit.assertEquals(0.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void objetTrouveAvantDetrePerdu_scoreNul() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE.minusDays(3));

        AssertJUnit.assertEquals(0.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void lieuAbrege_estReconnuCommeIdentique() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, "Bibliothèque", JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, "biblio", JOUR_PERTE);

        AssertJUnit.assertEquals(100.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void lieuAvecMotsVides_estReconnuCommeIdentique() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, "devant la buvette", JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, "buvette", JOUR_PERTE);

        AssertJUnit.assertEquals(100.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void dateProche_scorePartiel() {
        // 7 jours d'ecart sur une fenetre de 15 : 15 * (1 - 7/15) = 8 points de date
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE.plusDays(7));

        assertEquals(93.0, calculateur.calculer(perdue, trouvee), String.valueOf(DELTA));
    }

    @Test
    void dateHorsFenetre_aucunPointDeDate() {
        // 20 jours d'ecart : 0 point de date, mais pas elimine (trouve APRES la perte)
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE.plusDays(20));

        AssertJUnit.assertEquals(85.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void categorieDifferente_perdTrentePoints_maisPasElimine() {
        Annonce perdue = annonce(CATEGORIE_A, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_B, TITRE, DESCRIPTION, LIEU, JOUR_PERTE);

        AssertJUnit.assertEquals(70.0, calculateur.calculer(perdue, trouvee), DELTA);
    }

    @Test
    void titrePartiellementIdentique_similariteDeJaccard() {
        // {cle, usb, noire} et {cle, usb} : 2 mots communs sur 3 -> 25 * 2/3 points de titre
        Annonce perdue = annonce(CATEGORIE_A, "Clé USB noire", DESCRIPTION, LIEU, JOUR_PERTE);
        Annonce trouvee = annonce(CATEGORIE_A, "Clé USB", DESCRIPTION, LIEU, JOUR_PERTE);

        AssertJUnit.assertEquals(75.0 + 25.0 * 2 / 3, calculateur.calculer(perdue, trouvee), DELTA);
    }
}