package com.foundit.foundit.entity;
import com.foundit.foundit.enums.StatutSignalement;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Signalement {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String motif;

    @Column(length=1000)
    private String description;

    private LocalDateTime dateSignalement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSignalement statut=StatutSignalement.EN_ATTENTE;

    @ManyToOne
    @JoinColumn(name="annonce_id",nullable = false)
    private Annonce annonce;

    @ManyToOne
    @JoinColumn(name="utilisateur_id",nullable = false)
    private Utilisateur utilisateur;

    @PrePersist
    public void avantEnregistrement() {
        this.dateSignalement=LocalDateTime.now();
    }
}
