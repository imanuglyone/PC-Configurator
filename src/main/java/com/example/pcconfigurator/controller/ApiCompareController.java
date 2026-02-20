package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.dto.CompareProfile;
import com.example.pcconfigurator.dto.CompareResultDto;
import com.example.pcconfigurator.service.BuildService;
import com.example.pcconfigurator.service.ComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/compare")
@RequiredArgsConstructor
public class ApiCompareController {

    private final BuildService buildService;
    private final ComparisonService comparisonService;

    @GetMapping
    public CompareResultDto compare(
        @RequestParam("ids") String ids,
        @RequestParam(value = "profile", defaultValue = "VALUE") CompareProfile profile
    ) {
        List<Long> parsedIds = Arrays.stream(ids.split(","))
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .map(Long::valueOf)
            .toList();
        return comparisonService.compare(buildService.findByIdsPublic(parsedIds), profile);
    }
}
