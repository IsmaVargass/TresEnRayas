package com.proyecto.tresenrayas;

import javax.swing.*;
import java.awt.*;

public class GuiTresEnRaya extends JFrame {
    private final Partida partida;
    private final JButton[][] botones;

    public GuiTresEnRaya(int size) {
        super("Tres en Raya - GUI");
        this.partida = new Partida(size);
        this.botones = new JButton[size][size];

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelGrid = new JPanel(new GridLayout(size, size));
        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 48);

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                JButton b = new JButton("");
                b.setFont(font);
                final int fi = i, cj = j;
                b.addActionListener(e -> pulsar(fi, cj));
                botones[i][j] = b;
                panelGrid.add(b);
            }
        }

        add(panelGrid, BorderLayout.CENTER);

        JPanel panelSouth = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> reiniciar());
        panelSouth.add(reset);
        add(panelSouth, BorderLayout.SOUTH);

        setSize(400, 420);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void pulsar(int fila, int col) {
        if (partida.terminada()) return;
        boolean ocupadoAntes = partida.getTablero().getFicha(fila, col) != null;
        partida.jugar(fila, col);
        if (ocupadoAntes) return; // jugada inválida, no actualizar
        actualizar();
        if (partida.terminada()) {
            Ficha g = partida.ganador();
            if (g != null) {
                JOptionPane.showMessageDialog(this, "¡Gana " + g + "!");
            } else {
                JOptionPane.showMessageDialog(this, "Empate.");
            }
        }
    }

    private void actualizar() {
        int n = partida.getTablero().getSize();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Ficha f = partida.getTablero().getFicha(i, j);
                botones[i][j].setText(f == null ? "" : f.toString());
            }
        }
    }

    private void reiniciar() {
        // reabre nueva ventana con tablero limpio
        SwingUtilities.invokeLater(() -> new GuiTresEnRaya(partida.getTablero().getSize()));
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiTresEnRaya(3));
    }
}

