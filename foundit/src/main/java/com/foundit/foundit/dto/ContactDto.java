package com.foundit.foundit.dto;

import com.foundit.foundit.enums.TypeContact;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class ContactDto {

    private Long id;

    @NotNull(message = "Le type de contact est obligatoire")
    private TypeContact type;

    @NotBlank(message = "La valeur du contact est obligatoire")
    private String valeur;
}
