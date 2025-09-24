package com.proyecto.tresenrayas;

public class Tablero {
    private final Ficha[][] celdas;
    private final int size;

    public Tablero(int size) {
        if (size < 3) throw new IllegalArgumentException("Tamaño mínimo 3.");
        this.size = size;
        this.celdas = new Ficha[size][size];
    }

    public boolean jugar(Ficha ficha, int fila, int col) {
        if (ficha == null) throw new IllegalArgumentException("Ficha no puede ser nula");
        if (!enRango(fila, col)) return false;
        if (celdas[fila][col] != null) return false;
        celdas[fila][col] = ficha;
        return true;
    }

    public boolean estaLleno() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (celdas[i][j] == null) return false;
            }
        }
        return true;
    }

    public boolean gana(Ficha ficha) {
        if (ficha == null) return false;
        return ganaHorizontal(ficha) || ganaVertical(ficha)
                || ganaDiagonalDirecta(ficha) || ganaDiagonalIndirecta(ficha);
    }

    public boolean ganaHorizontal(Ficha ficha) {
        for (int i = 0; i < size; i++) {
            boolean filaCompleta = true;
            for (int j = 0; j < size; j++) {
                if (celdas[i][j] != ficha) { filaCompleta = false; break; }
            }
            if (filaCompleta) return true;
        }
        return false;
    }

    public boolean ganaVertical(Ficha ficha) {
        for (int j = 0; j < size; j++) {
            boolean colCompleta = true;
            for (int i = 0; i < size; i++) {
                if (celdas[i][j] != ficha) { colCompleta = false; break; }
            }
            if (colCompleta) return true;
        }
        return false;
    }

    public boolean ganaDiagonalDirecta(Ficha ficha) {
        for (int i = 0; i < size; i++) {
            if (celdas[i][i] != ficha) return false;
        }
        return true;
    }

    public boolean ganaDiagonalIndirecta(Ficha ficha) {
        for (int i = 0; i < size; i++) {
            if (celdas[i][size - 1 - i] != ficha) return false;
        }
        return true;
    }

    public Ficha getFicha(int fila, int col) {
        if (!enRango(fila, col)) return null;
        return celdas[fila][col];
    }

    public int getSize() {
        return size;
    }

    private boolean enRango(int fila, int col) {
        return fila >= 0 && fila < size && col >= 0 && col < size;
    }

    private Object valueOf(Ficha ficha) {
        return ficha;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // encabezado de columnas
        sb.append("    ");
        for (int j = 0; j < size; j++) {
            sb.append(String.format(" %d  ", j + 1));
        }
        sb.append(System.lineSeparator());

        // línea separadora del encabezado
        sb.append("   ");
        for (int j = 0; j < size; j++) sb.append("----");
        sb.append("-").append(System.lineSeparator());

        // filas con índices
        for (int i = 0; i < size; i++) {
            sb.append(String.format(" %d |", i + 1));
            for (int j = 0; j < size; j++) {
                String s = celdas[i][j] == null ? " " : celdas[i][j].toString();
                sb.append(String.format(" %s |", s));
            }
            sb.append(System.lineSeparator());

            // separador de filas
            sb.append("   ");
            for (int j = 0; j < size; j++) sb.append("----");
            sb.append("-").append(System.lineSeparator());
        }
        return sb.toString();
    }
}