package com.group.secondmind.model;

public enum ProjectStatus {
    ACTIVE("Ativos"),
    COMPLETED("Concluídos"),
    ARCHIVED("Arquivados");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
