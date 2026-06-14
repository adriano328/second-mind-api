package com.group.secondmind.model;

public enum Category {
    WORK("Trabalho", "blue"),
    PERSONAL("Pessoal", "violet"),
    STUDY("Estudos", "amber");

    private final String label;
    private final String color;

    Category(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }
}
