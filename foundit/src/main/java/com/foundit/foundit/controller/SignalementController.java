package com.foundit.foundit.controller;

import com.foundit.foundit.dto.SignalementRequest;
import com.foundit.foundit.dto.SignalementResponse;
import com.foundit.foundit.service.SignalementService;
import com.foundit.foundit.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
public class SignalementController {

    private final SignalementService signalementService;
    private final UtilisateurService utilisateurService;

    @PostMapping("/{id}/signalements")
    public ResponseEntity<SignalementResponse> signaler(@PathVariable("id") Long id,
                                                        @Valid @RequestBody SignalementRequest request,
                                                        Authentication authentication) {
        SignalementResponse response = signalementService.signaler(
                id, request, utilisateurService.trouverParEmail(authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
