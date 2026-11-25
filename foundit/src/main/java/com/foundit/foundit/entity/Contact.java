package com.foundit.foundit.entity;
import com.foundit.foundit.enums.TypeContact;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "contact")
public class Contact {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeContact type;

    @Column(nullable = false)
    private String valeur;

    @ManyToOne
    @JoinColumn(name="annonce_id",nullable = false)
    private Annonce annonce;

}
