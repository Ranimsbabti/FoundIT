package com.foundit.foundit.service;

import com.foundit.foundit.entity.Annonce;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

@Component
public class ScoreCalculator {
    private static final Set<String> motsVides = Set.of(
            "devant","derriere","pres","proche","a","cote","dans","sur",
            "la","le","les","l","de","du","des","d","au","aux","en",
            "un","une","et","ou","mon","ma","mes","ton","ta","est","avec","pour",
            "que","qui","j","ai","perdu","perdue","trouve","trouvee"
    );

    private static final int FENETRE_JOURS = 15;

    //Normaliser les phrases et supprimer les mots vides
    public Set<String> motsTexte(String text) {
        if (text==null){
            return new HashSet<>();
        }
        //Séparer les accents et les lettres puis supprimer l'accent
        String motNormalise= Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        //Supprimer les espaces de début et fin, puis séparer les mots
        String[] mots = motNormalise.split("[^a-z0-9]+");
        Set<String> motFinal = new HashSet<>(); //pour éliminer les doublons automatiquement
        for (String mot : mots) {
            if (!mot.isBlank() && !motsVides.contains(mot)) {
                motFinal.add(mot);
            }
        }
        return motFinal;
    }

    //Comparaison des mots
    public boolean estLeMemeMot(String a, String b){
        if(a.equals(b)){
            return true;
        }
        //Si l'une est une abréviation pour l'autre, exp: "bibliotheque" et "biblio"
        if (a.length() >= 3 && b.length() >= 3) {
            if (a.startsWith(b) || b.startsWith(a)){
                return true;
            }
        }
        return false;
    }





    private double scoreLieu(String a, String b){
        Set<String> lieuA= motsTexte(a);
        Set<String> lieuB= motsTexte(b);
        if (lieuA.isEmpty() || lieuB.isEmpty()){
            return 0;
        }

        int communs=0;
        for (String x : lieuA){
            for (String y : lieuB){
                if (estLeMemeMot(x, y)){
                    communs++;
                    break; //on s'arrête pour ne pas calculer un mot plusieurs fois
                }
            }
        }
        return (double)communs/Math.min(lieuA.size(), lieuB.size());
    }

    private double scoreDate(LocalDate datePerdu, LocalDate dateTrouvee){

        if (datePerdu == null || dateTrouvee == null)  {
            return 0;
        }
        if (dateTrouvee.isBefore(datePerdu)){
            return -1;
        }
        double ecartJours= ChronoUnit.DAYS.between(datePerdu, dateTrouvee);
        if (ecartJours>=FENETRE_JOURS){
            return 0;
        }
        return 1-ecartJours/FENETRE_JOURS;
    }

    private double scoreTexte(String a, String b) {
        Set<String> motsA = motsTexte(a);
        Set<String> motsB = motsTexte(b);
        if (motsA.isEmpty() || motsB.isEmpty()) {
            return 0;
        }

        int communs = 0;
        for (String x : motsA) {
            for (String y : motsB) {
                if (estLeMemeMot(x, y)) {
                    communs++;
                    break;
                }
            }
        }

        //Similarité de Jaccard
        int total = motsA.size() + motsB.size() - communs;
        return Math.min(1.0, (double) communs / total);
    }








    //Calcul de score final
    public double calculer(Annonce perdue, Annonce trouvee) {
        double score=0;

        //1er critère: catégorie (/30)
        if (perdue.getCategorie()==trouvee.getCategorie()) {
            score+=30;
        }

        //2eme critère: lieu (/15)
        score+=15*scoreLieu(perdue.getLieu(), trouvee.getLieu());

        //3eme critère: date (/15)
        if(scoreDate(perdue.getDateEvenement(), trouvee.getDateEvenement())==-1) {
            return 0;
        } else {
            score+=15*scoreDate(perdue.getDateEvenement(), trouvee.getDateEvenement());
        }

        //4eme critère: titre (/25)
        score+=25*scoreTexte(perdue.getTitre(), trouvee.getTitre());

        //5eme critère: description (/15)
        score+=15*scoreTexte(perdue.getDescription(), trouvee.getDescription());

    return score;
    }
}
