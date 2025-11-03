package com.umg.calculadora;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculadora básica con Swing, JDK 17.
 * - Interfaz similar a la imagen: display arriba, botones 0-9, + - * / . =
 * - Menú "Opciones" y "Ayuda" (placeholders)
 * - Soporta teclado: dígitos, . + - * / Enter (igual), Escape (limpiar)
 * - Sin botón C por pedido del usuario (A)
 */
public class CalculadoraApp extends JFrame {

    private final JTextField display;
    private double acumulado = 0.0;
    private String operadorPendiente = null;
    private boolean limpiarEnSiguienteEntrada = false;

    public CalculadoraApp() {
        super("Calculadora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        // Menú
        setJMenuBar(crearMenuBar());

        // Display
        display = new JTextField("0");
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(display.getFont().deriveFont(Font.BOLD, 28f));
        display.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(display, BorderLayout.NORTH);

        // Teclado de botones
        add(crearPanelBotones(), BorderLayout.CENTER);

        // Atajos de teclado
        configurarAtajosTeclado();

        // Look & feel del sistema (opcional)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ignored) {}
    }

    private JMenuBar crearMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu opciones = new JMenu("Opciones");
        JMenu ayuda = new JMenu("Ayuda");

        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> System.exit(0));
        opciones.add(salir);

        JMenuItem acerca = new JMenuItem("Acerca de");
        acerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Calculadora básica\nJava Swing (JDK 17)\nUMG - Programación II",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        ayuda.add(acerca);

        bar.add(opciones);
        bar.add(ayuda);
        return bar;
    }

    private JPanel crearPanelBotones() {
        String[][] layout = {
                {"1","2","3","+"},
                {"4","5","6","-"},
                {"7","8","9","*"},
                {"0",".","=","/"}
        };
        JPanel panel = new JPanel(new GridLayout(layout.length, layout[0].length, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        Map<String, ActionListener> acciones = new HashMap<>();
        for (int d = 0; d <= 9; d++) {
            final String s = String.valueOf(d);
            acciones.put(s, e -> escribirNumero(s));
        }
        acciones.put(".", e -> escribirPunto());
        acciones.put("+", e -> aplicarOperador("+"));
        acciones.put("-", e -> aplicarOperador("-"));
        acciones.put("*", e -> aplicarOperador("*"));
        acciones.put("/", e -> aplicarOperador("/"));
        acciones.put("=", e -> resolverIgual());

        for (String[] fila : layout) {
            for (String tecla : fila) {
                JButton b = new JButton(tecla);
                b.setFont(b.getFont().deriveFont(Font.BOLD, 22f));
                b.addActionListener(acciones.get(tecla));
                panel.add(b);
            }
        }
        return panel;
    }

    private void configurarAtajosTeclado() {
        JComponent root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        // Dígitos y punto
        for (int i = 0; i <= 9; i++) {
            final String k = String.valueOf(i);
            im.put(KeyStroke.getKeyStroke(k.charAt(0)), "DIG_"+k);
            am.put("DIG_"+k, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { escribirNumero(k); }
            });
        }
        im.put(KeyStroke.getKeyStroke('.'), "DOT");
        am.put("DOT", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { escribirPunto(); }
        });

        // Operadores
        String[] ops = {"+","-","*","/"};
        for (String op : ops) {
            im.put(KeyStroke.getKeyStroke(op.charAt(0)), "OP_"+op);
            am.put("OP_"+op, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { aplicarOperador(op); }
            });
        }

        // Igual (Enter)
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "EQUALS");
        am.put("EQUALS", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { resolverIgual(); }
        });

        // Limpiar (ESC) - útil aunque no haya botón C
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "CLEAR");
        am.put("CLEAR", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                acumulado = 0.0;
                operadorPendiente = null;
                display.setText("0");
                limpiarEnSiguienteEntrada = false;
            }
        });
    }

    private void escribirNumero(String n) {
        if (limpiarEnSiguienteEntrada || display.getText().equals("0")) {
            display.setText(n);
            limpiarEnSiguienteEntrada = false;
        } else {
            display.setText(display.getText() + n);
        }
    }

    private void escribirPunto() {
        if (limpiarEnSiguienteEntrada) {
            display.setText("0.");
            limpiarEnSiguienteEntrada = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void aplicarOperador(String op) {
        double valorActual = leerDisplay();
        if (operadorPendiente == null) {
            acumulado = valorActual;
        } else {
            acumulado = operar(acumulado, valorActual, operadorPendiente);
        }
        operadorPendiente = op;
        limpiarEnSiguienteEntrada = true;
        mostrar(acumulado);
    }

    private void resolverIgual() {
        double valorActual = leerDisplay();
        if (operadorPendiente != null) {
            double resultado = operar(acumulado, valorActual, operadorPendiente);
            mostrar(resultado);
            acumulado = resultado;
            operadorPendiente = null;
            limpiarEnSiguienteEntrada = true;
        }
    }

    private double leerDisplay() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void mostrar(double v) {
        // Quitar ".0" cuando es entero
        if (Math.abs(v - Math.rint(v)) < 1e-12) {
            display.setText(String.valueOf((long)Math.rint(v)));
        } else {
            display.setText(String.valueOf(v));
        }
    }

    private double operar(double a, double b, String op) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> b == 0.0 ? Double.NaN : a / b;
            default -> b;
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculadoraApp().setVisible(true));
    }
}
