package com.foundit.foundit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class SignalementRequest {

    @NotBlank(message = "Le motif est obligatoire")
    @Size(max = 255, message = "Le motif ne doit pas depasser 255 caracteres")
    private String motif;

    // description facultative
    @Size(max = 1000, message = "La description ne doit pas depasser 1000 caracteres")
    private String description;
}
