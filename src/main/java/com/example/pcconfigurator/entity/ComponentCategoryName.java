package com.example.pcconfigurator.entity;

public enum ComponentCategoryName {
    CPU,
    GPU,
    MOTHERBOARD,
    RAM,
    PSU,
    CASE,
    STORAGE;

    public boolean isSingleSelect() {
        return this == CPU || this == GPU || this == MOTHERBOARD || this == PSU || this == CASE;
    }
}
