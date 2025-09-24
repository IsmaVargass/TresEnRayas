package com.proyecto.tresenrayas.GUI;

import com.proyecto.tresenrayas.Ficha;
import com.proyecto.tresenrayas.Partida;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Random;

public class GuiTresEnRaya extends JFrame {
    private Partida partida;
    private JButton[][] botones;
    private JPanel panelGrid;
    private final JLabel estadoLabel;
    private final int SIZE = 3; // tablero fijo 3x3

    // Paleta pastel
    private final Color BG_WINDOW = new Color(249, 250, 252);
    private final Color PANEL_BG = new Color(244, 246, 250);
    private final Color LINE_COLOR = new Color(216, 222, 230);
    private final Color CELL_BG = new Color(255, 255, 255);
    private final Color BORDER = new Color(200, 204, 210);
    private final Color X_COLOR = new Color(94, 142, 255);    // azul pastel (texto)
    private final Color O_COLOR = new Color(255, 124, 124);   // coral pastel (texto)
    private final Color X_BG = new Color(222, 235, 255);      // azul pastel suave (fondo celda marcada)
    private final Color O_BG = new Color(255, 236, 236);      // coral suave (fondo celda marcada)
    private final Color STATUS_COLOR = new Color(74, 86, 96);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiTresEnRaya());
    }

    public GuiTresEnRaya() {
        super("Tres en Raya");

        // Inicio aleatorio: intenta constructor (int,Ficha) o usa reflexión
        Ficha inicio = new Random().nextBoolean() ? Ficha.X : Ficha.O;
        crearPartidaConInicio(inicio);

        // Look & Feel sistema
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_WINDOW);
        setLayout(new BorderLayout(14, 14));

        // Top: estado/turno
        estadoLabel = new JLabel("", SwingConstants.CENTER);
        estadoLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        estadoLabel.setOpaque(true);
        estadoLabel.setBackground(PANEL_BG);
        estadoLabel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        estadoLabel.setForeground(STATUS_COLOR);
        add(estadoLabel, BorderLayout.NORTH);

        // Grid y controles
        crearGrid();
        JPanel panelSouth = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        panelSouth.setBackground(BG_WINDOW);
        JButton btnNueva = new JButton("Nueva Partida");
        btnNueva.setFocusPainted(false);
        btnNueva.addActionListener(e -> nuevaPartidaConfirm());
        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.setFocusPainted(false);
        btnReiniciar.addActionListener(e -> reiniciarPartida());
        styleControlButton(btnNueva);
        styleControlButton(btnReiniciar);
        panelSouth.add(btnNueva);
        panelSouth.add(btnReiniciar);
        add(panelSouth, BorderLayout.SOUTH);

        setJMenuBar(crearBarraMenu());

        updateEstado();
        setSize(620, 680);
        setMinimumSize(new Dimension(520, 540));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void crearPartidaConInicio(Ficha inicio) {
        try {
            Constructor<Partida> cons = Partida.class.getConstructor(int.class, Ficha.class);
            this.partida = cons.newInstance(SIZE, inicio);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            System.err.println("Aviso: no se pudo invocar Partida(int,Ficha): " + e);
        }

        // Fallback: crear y setear campo 'turno' si existe
        this.partida = new Partida(SIZE);
        try {
            Field turnoField = Partida.class.getDeclaredField("turno");
            turnoField.setAccessible(true);
            turnoField.set(this.partida, inicio);
        } catch (NoSuchFieldException nsf) {
            System.err.println("No se encontró el campo 'turno' en Partida; inicio aleatorio no disponible.");
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "No se pudo establecer inicio aleatorio. La partida usará el valor por defecto.",
                    "Inicio aleatorio no disponible", JOptionPane.WARNING_MESSAGE));
        } catch (Exception ex) {
            System.err.println("No se pudo establecer turno por reflexión: " + ex);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "No se pudo establecer inicio aleatorio por restricciones. Se usará el valor por defecto.",
                    "Inicio aleatorio no disponible", JOptionPane.WARNING_MESSAGE));
        }
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(BG_WINDOW);
        JMenu mJuego = new JMenu("Juego");

        JMenuItem miNueva = new JMenuItem("Nueva Partida");
        miNueva.addActionListener(e -> nuevaPartidaConfirm());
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

    private void crearGrid() {
        if (panelGrid != null) remove(panelGrid);

        int n = SIZE;
        int gap = 22;
        panelGrid = new JPanel(new GridLayout(n, n, gap, gap));
        panelGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelGrid.setBackground(LINE_COLOR);

        Font botonFont = new Font(Font.SANS_SERIF, Font.BOLD, 64);
        botones = new JButton[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                JButton b = new JButton("");
                b.setFont(botonFont);
                b.setFocusPainted(false);
                b.setContentAreaFilled(true);
                b.setOpaque(true);
                b.setBackground(CELL_BG);
                b.setBorder(new LineBorder(BORDER, 3, true));
                b.setMargin(new Insets(14, 14, 14, 14));
                b.setPreferredSize(new Dimension(220, 220));
                final int fi = i, cj = j;
                b.addActionListener(e -> pulsar(fi, cj));
                botones[i][j] = b;
                panelGrid.add(b);
            }
        }

        add(panelGrid, BorderLayout.CENTER);
        revalidate();
        repaint();

        actualizarTodo();
    }

    private void pulsar(int fila, int col) {
        if (partida.terminada()) {
            JOptionPane.showMessageDialog(this, "La partida ya ha terminado. Usa 'Nueva Partida' o 'Reiniciar'.",
                    "Partida terminada", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // validación: casilla libre
        if (partida.getTablero().getFicha(fila, col) != null) {
            Toolkit.getDefaultToolkit().beep();
            JButton b = botones[fila][col];
            b.setBorder(new LineBorder(new Color(255, 190, 190), 4, true));
            Timer t = new Timer(320, ev -> b.setBorder(new LineBorder(BORDER, 3, true)));
            t.setRepeats(false);
            t.start();
            return;
        }

        // Guardamos quién es la ficha que va a jugar ahora (antes de que Partida cambie el turno)
        Ficha fichaActual = partida.getTurno();

        // ejecutar la jugada (Partida actualizará su turno internamente)
        partida.jugar(fila, col);

        // aplicar cambio visual inmediato en el botón pulsado (background + texto)
        JButton boton = botones[fila][col];
        if (fichaActual == Ficha.X) {
            boton.setText("X");
            boton.setForeground(X_COLOR.darker());
            boton.setBackground(X_BG);
        } else {
            boton.setText("O");
            boton.setForeground(O_COLOR.darker());
            boton.setBackground(O_BG);
        }
        // NO deshabilitamos el botón para que los colores no se grisen.
        // El control de jugadas se sigue haciendo con `partida.getTablero().getFicha(...)`.

        // actualizar estado
        updateEstado();

        // comprobar fin y preguntar si reiniciar
        if (partida.terminada()) {
            Ficha ganador = partida.ganador();
            String msg = ganador != null ? "¡Ha ganado " + ganador + "!" : "Empate.";
            int opt = JOptionPane.showOptionDialog(this, msg + " ¿Empezar nueva partida?",
                    "Partida finalizada",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                    new Object[]{"Sí, nueva partida", "No"}, "Sí, nueva partida");
            if (opt == JOptionPane.YES_OPTION) nuevaPartida();
        }
    }

    private void actualizarTodo() {
        int n = SIZE;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Ficha f = partida.getTablero().getFicha(i, j);
                JButton btn = botones[i][j];
                if (f == null) {
                    btn.setText("");
                    // keep buttons enabled so colors are displayed correctly
                    btn.setEnabled(true);
                    btn.setBackground(CELL_BG);
                    btn.setForeground(Color.DARK_GRAY);
                } else {
                    if (f == Ficha.X) {
                        btn.setText("X");
                        btn.setForeground(X_COLOR.darker());
                        btn.setBackground(X_BG);
                    } else {
                        btn.setText("O");
                        btn.setForeground(O_COLOR.darker());
                        btn.setBackground(O_BG);
                    }
                    // keep enabled (visual), interaction blocked by partida checks in pulsar()
                    btn.setEnabled(true);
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
                estadoLabel.setForeground(g == Ficha.X ? X_COLOR.darker() : O_COLOR.darker());
                estadoLabel.setBackground(new Color(250, 250, 250));
            } else {
                estadoLabel.setText("Empate");
                estadoLabel.setForeground(STATUS_COLOR);
                estadoLabel.setBackground(new Color(250, 250, 250));
            }
        } else {
            Ficha turno = partida.getTurno();
            estadoLabel.setText("Turno: " + turno);
            estadoLabel.setForeground(turno == Ficha.X ? X_COLOR.darker() : O_COLOR.darker());
            estadoLabel.setBackground(PANEL_BG);
        }
    }

    private void reiniciarPartida() {
        Ficha inicio = new Random().nextBoolean() ? Ficha.X : Ficha.O;
        crearPartidaConInicio(inicio);
        crearGrid();
        updateEstado();
    }

    private void nuevaPartidaConfirm() {
        int opt = JOptionPane.showConfirmDialog(this,
                "¿Quieres empezar una nueva partida?", "Nueva partida",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) nuevaPartida();
    }

    private void nuevaPartida() {
        reiniciarPartida();
    }

    private void styleControlButton(JButton btn) {
        btn.setBackground(new Color(255, 255, 255));
        btn.setOpaque(true);
        btn.setBorder(new LineBorder(BORDER, 1, true));
        btn.setFocusPainted(false);
        btn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        btn.setPreferredSize(new Dimension(160, 40));
    }
}
