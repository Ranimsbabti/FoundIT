package com.foundit.foundit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class PhotoDto {

    private Long id;

    @NotBlank(message = "L'url de la photo est obligatoire")
    private String url;
}
