package com.foundit.foundit.controller;

import com.foundit.foundit.enums.Categorie;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

// liste des categories pour remplir les listes deroulantes du frontend (route publique)
@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    public record CategorieDto(String code, String libelle) {}

    @GetMapping
    public List<CategorieDto> lister() {
        return Arrays.stream(Categorie.values())
                .map(c -> new CategorieDto(c.name(), c.getLibelle()))
                .toList();
    }
}
