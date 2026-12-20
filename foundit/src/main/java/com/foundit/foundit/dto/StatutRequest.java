package com.foundit.foundit.dto;

import com.foundit.foundit.enums.StatutAnnonce;
import jakarta.validation.constraints.NotNull;

public record StatutRequest(
        @NotNull(message = "Le statut est obligatoire") StatutAnnonce statut
) {}
