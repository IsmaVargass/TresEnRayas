package com.proyecto.tresenrayas;

import java.util.Scanner;

public class MainConsola {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Partida partida = new Partida(3);

        System.out.println("=== Tres en Raya ===");
        System.out.println("Formato: fila columna (ej: 1 3). Escribe 0 para salir.");
        System.out.println();
        System.out.println(partida); // muestra tablero inicial

        // Rompo con break y continue por comodidad.

        while (!partida.terminada()) {
            System.out.printf("Juega %s -> ", partida.getTurno());
            String line = sc.nextLine();
            if (line == null) break;
            line = line.trim();

            if (line.isEmpty()) {
                System.out.println("Entrada vacía. Escribe 'fila columna' o 0 para salir.");
                continue;
            }

            if (line.equals("0")) {
                System.out.println("Saliendo...");
                return;
            }

            String[] parts = line.split("\\s+");
            if (parts.length < 2) {
                System.out.println("Formato inválido. Debes escribir: fila columna (ej: 1 3).");
                continue;
            }

            int fila, col;
            try {
                fila = Integer.parseInt(parts[0]);
                col = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ex) {
                System.out.println("Entrada no numérica. Usa números enteros.");
                continue;
            }

            // convertir a 0-based
            fila--; col--;

            // validar rango y libre antes de delegar la jugada a Partida
            if (fila < 0 || fila >= partida.getTablero().getSize() ||
                    col < 0 || col >= partida.getTablero().getSize()) {
                System.out.println("Coordenadas fuera de rango. Usa valores entre 1 y " + partida.getTablero().getSize());
                continue;
            }

            if (partida.getTablero().getFicha(fila, col) != null) {
                System.out.println("Casilla ocupada. Prueba otra.");
                System.out.println(partida.getTablero());
                continue;
            }

            // Aquí SÍ delegamos la jugada a Partida (siguiendo tu UML: void jugar(int,int))
            partida.jugar(fila, col);

            // mostramos tablero actualizado
            System.out.println();
            System.out.println(partida);
        }

        // Resultado final
        System.out.println("=== Resultado ===");
        System.out.println(partida.getTablero());
        Ficha ganador = partida.ganador();
        if (ganador != null) System.out.println("¡Ha ganado: " + ganador + "!");
        else System.out.println("Empate.");
    }
}
