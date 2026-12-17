package com.foundit.foundit.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

// Upload d'une photo : le frontend envoie le fichier ici, recupere l'url,
// puis met cette url dans le champ "photos" de l'annonce (AnnonceRequest).
@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    @Value("${foundit.upload.dir:uploads}")
    private String dossier;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> uploader(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        String extension = EXTENSIONS.get(file.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("Format non supporte (JPEG, PNG ou WEBP uniquement)");
        }

        Path racine = Paths.get(dossier).toAbsolutePath().normalize();
        Files.createDirectories(racine);

        // nom genere par le serveur : pas de risque avec le nom envoye par l'utilisateur
        String nom = UUID.randomUUID() + "." + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, racine.resolve(nom));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url", "/uploads/" + nom));
    }
}
