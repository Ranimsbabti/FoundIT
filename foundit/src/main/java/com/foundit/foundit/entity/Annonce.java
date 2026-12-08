package com.foundit.foundit.entity;
import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

import java.util.ArrayList;
import java.util.List;



@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="annonce")
public class Annonce {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private String titre;
    @Column(nullable=false,length=1000)
    private String description;
    @Column(nullable=false)
    private String lieu;
    @Column(nullable=false)
    private LocalDate dateEvenement;

    private LocalDateTime datePublication;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TypeAnnonce type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAnnonce statut= StatutAnnonce.ACTIVE;

    @ManyToOne
    @JoinColumn(name="utilisateur_id",nullable=false)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "categorie", nullable = false, length = 32)
    private Categorie categorie;

    @OneToMany(mappedBy = "annonce",cascade=CascadeType.ALL,orphanRemoval = true)
    private List<Contact> contacts=new ArrayList<>();

    @OneToMany(mappedBy = "annonce",cascade=CascadeType.ALL,orphanRemoval = true)
    private List<Photo> photos=new ArrayList<>();

    @PrePersist
    //methode ysta3mlha hibernate 9bal enregistrement mta3 annonce bch automatiquemet y7ot el date mta3 el pub
    public void avantEnregistrement()
    {
        this.datePublication=LocalDateTime.now();
    }

    public void addContact(Contact contact)
    {
        contacts.add(contact);
        contact.setAnnonce(this);
    }

    public void addPhoto(Photo photo)
    {
        photos.add(photo);
        photo.setAnnonce(this);
    }

}
