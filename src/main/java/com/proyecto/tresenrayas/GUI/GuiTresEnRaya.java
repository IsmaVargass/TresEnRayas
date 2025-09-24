package com.proyecto.tresenrayas.GUI;

import com.proyecto.tresenrayas.Ficha;
import com.proyecto.tresenrayas.Partida;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class GuiTresEnRaya extends JFrame {
    private Partida partida;
    private JButton[][] botones;
    private JPanel panelGrid;
    private final JLabel estadoLabel;
    private int size;


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiTresEnRaya(3));
    }

    public GuiTresEnRaya(int sizeInicial) {
        super("Tres en Raya - GUI");
        this.size = Math.max(3, sizeInicial);
        this.partida = new Partida(this.size);

        // Look & Feel básico del sistema (intentar que se vea moderno)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Top: estado/turno
        estadoLabel = new JLabel("", SwingConstants.CENTER);
        estadoLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        estadoLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(estadoLabel, BorderLayout.NORTH);

        // Center: grid (se crea en crearGrid)
        crearGrid(this.size);

        // Bottom: panel de acciones rápidas
        JPanel panelSouth = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> reiniciarPartida());
        JButton btnNueva = new JButton("Nueva partida...");
        btnNueva.addActionListener(e -> nuevaPartidaDialog());
        panelSouth.add(btnNueva);
        panelSouth.add(btnReiniciar);
        add(panelSouth, BorderLayout.SOUTH);

        // Barra de menú
        setJMenuBar(crearBarraMenu());

        updateEstado();
        setSize(520, 560);
        setMinimumSize(new Dimension(420, 440));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar mb = new JMenuBar();
        JMenu mJuego = new JMenu("Juego");

        JMenuItem miNueva = new JMenuItem("Nueva partida...");
        miNueva.addActionListener(e -> nuevaPartidaDialog());
        JMenuItem miReiniciar = new JMenuItem("Reiniciar");
        miReiniciar.addActionListener(e -> reiniciarPartida());
        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres salir?", "Salir",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (opt == JOptionPane.YES_OPTION) System.exit(0);
        });

        mJuego.add(miNueva);
        mJuego.add(miReiniciar);
        mJuego.addSeparator();
        mJuego.add(miSalir);

        mb.add(mJuego);
        return mb;
    }

    private void crearGrid(int n) {
        // limpiar panel central si ya existe
        if (panelGrid != null) {
            remove(panelGrid);
        }

        panelGrid = new JPanel(new GridLayout(n, n, 8, 8));
        panelGrid.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelGrid.setBackground(new Color(245, 245, 245));

        Font botonFont = new Font(Font.SANS_SERIF, Font.BOLD, 48);
        botones = new JButton[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                JButton b = new JButton("");
                b.setFont(botonFont);
                b.setFocusPainted(false);
                b.setBackground(Color.WHITE);
                b.setOpaque(true);
                b.setBorder(new LineBorder(new Color(200, 200, 200), 2, true));
                final int fi = i, cj = j;
                b.addActionListener(e -> pulsar(fi, cj));
                botones[i][j] = b;
                panelGrid.add(b);
            }
        }

        add(panelGrid, BorderLayout.CENTER);
        revalidate();
        repaint();

        // actualizar para reflejar el tablero (vacío)
        actualizarTodo();
    }

    private void pulsar(int fila, int col) {
        if (partida.terminada()) {
            // Si ya terminó, sugerimos reiniciar
            JOptionPane.showMessageDialog(this, "La partida ya ha terminado. Usa 'Reiniciar' o 'Nueva partida'.",
                    "Partida terminada", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // validación: casilla libre
        if (partida.getTablero().getFicha(fila, col) != null) {
            // feedback sutil
            Toolkit.getDefaultToolkit().beep();
            // animación simple: borde rojo temporal
            JButton b = botones[fila][col];
            Color original = b.getBackground();
            b.setBorder(new LineBorder(Color.RED, 3, true));
            Timer t = new Timer(300, ev -> b.setBorder(new LineBorder(new Color(200, 200, 200), 2, true)));
            t.setRepeats(false);
            t.start();
            return;
        }

        // delegamos la jugada a Partida (respeta tu UML)
        partida.jugar(fila, col);

        // actualizar GUI
        actualizarTodo();

        // si termina, mostrar diálogo con opción a reiniciar
        if (partida.terminada()) {
            Ficha ganador = partida.ganador();
            String msg;
            if (ganador != null) {
                msg = "¡Ha ganado " + ganador + "!";
            } else {
                msg = "Empate.";
            }
            int opt = JOptionPane.showOptionDialog(this, msg + " ¿Quieres empezar otra partida?",
                    "Partida finalizada",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                    new Object[]{"Sí, nueva partida", "No, solo cerrar"}, "Sí, nueva partida");
            if (opt == JOptionPane.YES_OPTION) {
                nuevaPartidaDialog();
            }
        }
    }

    private void actualizarTodo() {
        int n = partida.getTablero().getSize();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Ficha f = partida.getTablero().getFicha(i, j);
                JButton btn = botones[i][j];
                if (f == null) {
                    btn.setText("");
                    btn.setEnabled(!partida.terminada());
                } else {
                    // Aplicar color según ficha
                    if (f == Ficha.X) {
                        btn.setText("X");
                        btn.setForeground(new Color(0, 96, 255)); // azul vivo
                    } else {
                        btn.setText("O");
                        btn.setForeground(new Color(220, 40, 40)); // rojo
                    }
                    // opcional: deshabilitar casilla ya jugada
                    btn.setEnabled(false);
                }
            }
        }
        updateEstado();
    }

    private void updateEstado() {
        if (partida.terminada()) {
            Ficha g = partida.ganador();
            if (g != null) {
                estadoLabel.setText("Ganador: " + g);
                estadoLabel.setForeground(g == Ficha.X ? new Color(0, 96, 255) : new Color(220, 40, 40));
            } else {
                estadoLabel.setText("Empate");
                estadoLabel.setForeground(Color.DARK_GRAY);
            }
        } else {
            Ficha turno = partida.getTurno();
            estadoLabel.setText("Turno: " + turno);
            estadoLabel.setForeground(turno == Ficha.X ? new Color(0, 96, 255) : new Color(220, 40, 40));
        }
    }

    private void reiniciarPartida() {
        // recrear la Partida con mismo tamaño
        int n = partida.getTablero().getSize();
        this.partida = new Partida(n);
        // recrear botones y grid limpia
        crearGrid(n);
        updateEstado();
    }

    private void nuevaPartidaDialog() {
        String input = JOptionPane.showInputDialog(this,
                "Tamaño de tablero (n >= 3):", Integer.toString(this.size));
        if (input == null) return; // cancel
        int n;
        try {
            n = Integer.parseInt(input.trim());
            if (n < 3) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Número inválido. Debe ser entero >= 3.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        this.size = n;
        this.partida = new Partida(this.size);
        crearGrid(this.size);
        updateEstado();
    }

}
