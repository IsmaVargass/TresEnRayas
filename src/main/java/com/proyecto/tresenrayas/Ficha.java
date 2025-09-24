package com.proyecto.tresenrayas;

public enum Ficha {
    X, O;

    // Enum con la ficha siguiente.

    public Ficha siguiente() {
        return this == X ? O : X;
    }

    @Override
    public String toString() {
        return this == X ? "X" : "O";
    }
}
