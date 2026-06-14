package com.group.secondmind.model;

public enum TaskStatus {
    TODO("A fazer"),
    IN_PROGRESS("Em andamento"),
    DONE("Concluída");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
