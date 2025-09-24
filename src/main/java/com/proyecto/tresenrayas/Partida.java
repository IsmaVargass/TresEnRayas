package com.proyecto.tresenrayas;

public class Partida {
    private final Tablero tablero;
    private Ficha turno;

    public Partida(int size) {
        this.tablero = new Tablero(size);
        this.turno = Ficha.X; // por defecto empieza X (puedes cambiarlo)
    }

    public void jugar(int fila, int col) {
        boolean ok = tablero.jugar(turno, fila, col);
        if (ok) {
            this.turno = this.turno.siguiente();
        }
    }

    public boolean terminada() {
        return tablero.gana(Ficha.X) || tablero.gana(Ficha.O) || tablero.estaLleno();
    }

    public Ficha ganador() {
        if (tablero.gana(Ficha.X)) return Ficha.X;
        if (tablero.gana(Ficha.O)) return Ficha.O;
        return null;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Ficha getTurno() {
        return turno;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Turno: ").append(turno).append(System.lineSeparator());
        sb.append(tablero.toString());
        return sb.toString();
    }
}

