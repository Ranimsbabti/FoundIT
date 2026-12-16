package com.foundit.foundit.controller;

import com.foundit.foundit.dto.CorrespondanceResponse;
import com.foundit.foundit.service.CorrespondanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
public class CorrespondanceController {

    private final CorrespondanceService correspondanceService;

    @GetMapping("/{id}/correspondances")
    public List<CorrespondanceResponse> consulterCorrespondances(@PathVariable Long id) {
        return correspondanceService.consulterCorrespondances(id);
    }

}
