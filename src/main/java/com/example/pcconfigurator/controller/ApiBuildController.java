package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.dto.BuildVisualDto;
import com.example.pcconfigurator.dto.BuildDetailsApiDto;
import com.example.pcconfigurator.service.BuildService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/builds")
@RequiredArgsConstructor
public class ApiBuildController {

    private final BuildService buildService;

    @GetMapping("/{id}")
    public BuildDetailsApiDto build(@PathVariable Long id) {
        return buildService.apiView(id);
    }

    @GetMapping("/{id}/visual")
    public BuildVisualDto visual(@PathVariable Long id) {
        return buildService.visualView(id);
    }
}
