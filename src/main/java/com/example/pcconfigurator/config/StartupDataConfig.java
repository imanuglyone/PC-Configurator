package com.example.pcconfigurator.config;

import com.example.pcconfigurator.service.BuildService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class StartupDataConfig {

    private final BuildService buildService;

    @Bean
    public CommandLineRunner recalcSeedBuildMetricsRunner() {
        return args -> {
            try {
                buildService.recalculateAllBuilds();
            } catch (Exception ex) {
                log.warn("Initial build metrics recalculation skipped: {}", ex.getMessage());
            }
        };
    }
}
