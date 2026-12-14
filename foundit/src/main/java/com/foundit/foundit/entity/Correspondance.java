package com.foundit.foundit.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor

@Table(name="correspondance",uniqueConstraints=@UniqueConstraint(columnNames={"annonce_perdue_id", "annonce_trouvee_id"}))
//lhne contrainte bch hibernate ye5th ya imma id mta3 l annonce perdue wala trouvee mch ezouz
public class Correspondance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double score;

    private LocalDateTime dateCalcul;

    @ManyToOne
    @JoinColumn(name="annonce_perdue_id",nullable = false)
    private Annonce annoncePerdue;

    @ManyToOne
    @JoinColumn(name="annonce_trouvee_id",nullable = false)
    private Annonce annonceTrouvee;

    //bch el date ytsajl automatiquement
    @PrePersist
    public void avantEnregistrement()
    {
        this.dateCalcul=LocalDateTime.now();
    }


    public Correspondance(Annonce annoncePerdue, Annonce annonceTrouvee, double score) {
        this.annoncePerdue= annoncePerdue;
        this.annonceTrouvee= annonceTrouvee;
        this.score= score;
    }

}
