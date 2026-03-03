package interfaz;

import grafo.*;
import algoritmos.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class interfaz extends JFrame {

    // ======================== COLORES ========================
    private static final Color BG_DARK = new Color(0x12, 0x12, 0x12); // Casi negro
    private static final Color PANEL_BG = new Color(0x1e, 0x1e, 0x1e); // Gris oscuro
    private static final Color NODE_COLOR = new Color(0xd3, 0x2f, 0x2f); // Rojo
    private static final Color NODE_BORDER = new Color(0xf4, 0x43, 0x36); // Rojo brillante
    private static final Color NODE_SELECTED = new Color(0xff, 0xff, 0xff); // Blanco
    private static final Color EDGE_COLOR = new Color(0x75, 0x75, 0x75); // Gris medio
    private static final Color PATH_HIGHLIGHT = new Color(0x4c, 0xaf, 0x50);// Verde (o algo llamativo)
    private static final Color TEXT_COLOR = new Color(0xff, 0xff, 0xff); // Blanco
    private static final Color BTN_DEFAULT = new Color(0x33, 0x33, 0x33); // Gris oscuro
    private static final Color BTN_HOVER = new Color(0x42, 0x42, 0x42);
    private static final Color GRID_COLOR = new Color(0x2a, 0x2a, 0x2a); // Gris oscuro para grid
    private static final Color ACCENT_GREEN = new Color(0x38, 0x8e, 0x3c); // Verde para ejecución

    // ======================== MODELO ========================
    private List<NodoVisual> nodosVisuales = new ArrayList<>();
    private List<AristaVisual> aristasVisuales = new ArrayList<>();

    // ======================== ESTADO ========================
    private NodoVisual nodoSeleccionado1 = null;
    private NodoVisual nodoSeleccionado2 = null;
    private NodoVisual nodoDragging = null;
    private int dragOffsetX, dragOffsetY;
    private String modoActual = "NORMAL";
    private String algoritmoSeleccionado = "Dijkstra";
    private int nextNodeId = 0;
    private javax.swing.Timer masterAnimTimer = null; // Para animaciones globales

    // Para animaciones fluidas
    private double globalAnimProgress = 1.0;

    // ======================== COMPONENTES UI ========================
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GrafoCanvas canvas;
    private JLabel statusLabel;
    private JPanel resultPanel;
    private JTextArea resultArea;

    // ======================== CLASES INTERNAS VISUALES ========================
    private static class NodoVisual {
        int id;
        int victimas;
        int x, y;
        int radius = 30;
        boolean highlighted = false;
        Color currentFill = NODE_COLOR;

        NodoVisual(int id, int victimas, int x, int y) {
            this.id = id;
            this.victimas = victimas;
            this.x = x;
            this.y = y;
        }

        boolean contains(int px, int py) {
            return Math.sqrt(Math.pow(px - x, 2) + Math.pow(py - y, 2)) <= radius;
        }
    }

    private static class AristaVisual {
        int origenId, destinoId, peso;
        boolean highlighted = false;
        Color currentColor = EDGE_COLOR;

        AristaVisual(int origenId, int destinoId, int peso) {
            this.origenId = origenId;
            this.destinoId = destinoId;
            this.peso = peso;
        }
    }

    // ======================== COMPONENTE BOTÓN ANIMADO ========================
    private class AnimatedButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color targetBg;
        private Color currentBg;
        private float hoverAlpha = 0f;
        private javax.swing.Timer animTimer;
        private boolean isHovered = false;

        public AnimatedButton(String text, Color bg, Color hover) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = hover;
            this.currentBg = bg;
            this.targetBg = bg;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            animTimer = new javax.swing.Timer(15, e -> interpolateColors());

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    animTimer.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    animTimer.start();
                }
            });
        }

        private void interpolateColors() {
            float speed = 0.1f;
            if (isHovered) {
                hoverAlpha += speed;
                if (hoverAlpha >= 1f) {
                    hoverAlpha = 1f;
                    animTimer.stop();
                }
            } else {
                hoverAlpha -= speed;
                if (hoverAlpha <= 0f) {
                    hoverAlpha = 0f;
                    animTimer.stop();
                }
            }

            int r = (int) (normalBg.getRed() + (hoverBg.getRed() - normalBg.getRed()) * hoverAlpha);
            int g = (int) (normalBg.getGreen() + (hoverBg.getGreen() - normalBg.getGreen()) * hoverAlpha);
            int b = (int) (normalBg.getBlue() + (hoverBg.getBlue() - normalBg.getBlue()) * hoverAlpha);
            currentBg = new Color(r, g, b);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(currentBg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // ======================== CANVAS DEL GRAFO ========================
    private class GrafoCanvas extends JPanel {
        GrafoCanvas() {
            setBackground(BG_DARK);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleMousePress(e);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    nodoDragging = null;
                    setCursor(Cursor.getDefaultCursor());
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e))
                        mostrarMenuContexto(e);
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (nodoDragging != null) {
                        nodoDragging.x = Math.max(nodoDragging.radius,
                                Math.min(getWidth() - nodoDragging.radius, e.getX() - dragOffsetX));
                        nodoDragging.y = Math.max(nodoDragging.radius,
                                Math.min(getHeight() - nodoDragging.radius, e.getY() - dragOffsetY));
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawGrid(g);
            drawEdges(g);
            drawNodes(g);

            if (nodosVisuales.isEmpty()) {
                g.setColor(new Color(255, 255, 255, 60));
                g.setFont(new Font("Segoe UI", Font.ITALIC, 18));
                String msg = "Click derecho para agregar un nodo";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
            }
        }

        private void drawGrid(Graphics2D g) {
            g.setColor(GRID_COLOR);
            g.setStroke(new BasicStroke(0.5f));
            for (int x = 0; x < getWidth(); x += 40)
                g.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += 40)
                g.drawLine(0, y, getWidth(), y);
        }

        private void drawEdges(Graphics2D g) {
            for (AristaVisual a : aristasVisuales) {
                NodoVisual origen = findNodo(a.origenId);
                NodoVisual destino = findNodo(a.destinoId);
                if (origen == null || destino == null)
                    continue;

                // Verificar si es bidireccional
                boolean isBidirectional = false;
                for (AristaVisual a2 : aristasVisuales) {
                    if (a2.origenId == destino.id && a2.destinoId == origen.id) {
                        isBidirectional = true;
                        break;
                    }
                }

                g.setColor(a.highlighted ? PATH_HIGHLIGHT : EDGE_COLOR);
                float strokeWidth = a.highlighted ? 4f : 2f;
                g.setStroke(new BasicStroke(strokeWidth));

                // Calcular curva si es bidireccional
                if (isBidirectional) {
                    drawCurvedEdge(g, origen, destino, a.peso, a.highlighted);
                } else {
                    drawStraightEdge(g, origen, destino, a.peso, a.highlighted);
                }
            }
        }

        private void drawStraightEdge(Graphics2D g, NodoVisual origen, NodoVisual destino, int peso,
                boolean highlight) {
            double angle = Math.atan2(destino.y - origen.y, destino.x - origen.x);
            int x1 = origen.x + (int) (origen.radius * Math.cos(angle));
            int y1 = origen.y + (int) (origen.radius * Math.sin(angle));
            int x2 = destino.x - (int) (destino.radius * Math.cos(angle));
            int y2 = destino.y - (int) (destino.radius * Math.sin(angle));

            g.drawLine(x1, y1, x2, y2);
            drawArrow(g, x1, y1, x2, y2, angle);

            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2;
            drawEdgeWeight(g, mx, my, peso, highlight);
        }

        private void drawCurvedEdge(Graphics2D g, NodoVisual origen, NodoVisual destino, int peso, boolean highlight) {
            double angle = Math.atan2(destino.y - origen.y, destino.x - origen.x);
            int x1 = origen.x + (int) (origen.radius * Math.cos(angle + 0.3));
            int y1 = origen.y + (int) (origen.radius * Math.sin(angle + 0.3));
            int x2 = destino.x - (int) (destino.radius * Math.cos(angle - 0.3));
            int y2 = destino.y - (int) (destino.radius * Math.sin(angle - 0.3));

            double dist = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
            double curveOffset = 40; // Qué tan pronunciada es la curva

            // Punto de control de la curva (QuadCurve)
            int cx = (x1 + x2) / 2 - (int) (curveOffset * Math.sin(angle));
            int cy = (y1 + y2) / 2 + (int) (curveOffset * Math.cos(angle));

            QuadCurve2D q = new QuadCurve2D.Float(x1, y1, cx, cy, x2, y2);
            g.draw(q);

            // Dibujar flecha en el extremo
            double angleAtEnd = Math.atan2(y2 - cy, x2 - cx);
            drawArrow(g, cx, cy, x2, y2, angleAtEnd);

            // Dibujar peso cerca del punto de control
            drawEdgeWeight(g, cx, cy, peso, highlight);
        }

        private void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2, double angle) {
            int arrowLen = 14;
            double arrowAngle = Math.toRadians(25);
            int ax1 = x2 - (int) (arrowLen * Math.cos(angle - arrowAngle));
            int ay1 = y2 - (int) (arrowLen * Math.sin(angle - arrowAngle));
            int ax2 = x2 - (int) (arrowLen * Math.cos(angle + arrowAngle));
            int ay2 = y2 - (int) (arrowLen * Math.sin(angle + arrowAngle));

            Polygon arrowHead = new Polygon();
            arrowHead.addPoint(x2, y2);
            arrowHead.addPoint(ax1, ay1);
            arrowHead.addPoint(ax2, ay2);
            g.fill(arrowHead);
        }

        private void drawEdgeWeight(Graphics2D g, int mx, int my, int peso, boolean highlight) {
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            String str = String.valueOf(peso);
            FontMetrics fm = g.getFontMetrics();
            int pad = 4;
            g.setColor(PANEL_BG);
            g.fillRoundRect(mx - fm.stringWidth(str) / 2 - pad, my - fm.getAscent() / 2 - pad,
                    fm.stringWidth(str) + 2 * pad, fm.getHeight() + pad, 8, 8);
            g.setColor(highlight ? PATH_HIGHLIGHT : TEXT_COLOR);
            g.drawString(str, mx - fm.stringWidth(str) / 2, my + fm.getAscent() / 2 - 2);
        }

        private void drawNodes(Graphics2D g) {
            for (NodoVisual nv : nodosVisuales) {
                boolean isSelected = (nv == nodoSeleccionado1 || nv == nodoSeleccionado2);
                Color baseColor = nv.highlighted ? PATH_HIGHLIGHT : (isSelected ? NODE_SELECTED : NODE_COLOR);

                // Outer glow shadow
                g.setColor(new Color(0, 0, 0, 80));
                g.fillOval(nv.x - nv.radius + 4, nv.y - nv.radius + 4, nv.radius * 2, nv.radius * 2);

                // Body
                g.setColor(baseColor);
                g.fillOval(nv.x - nv.radius, nv.y - nv.radius, nv.radius * 2, nv.radius * 2);

                // Inner gradient/border for 3D effect
                g.setStroke(new BasicStroke(3f));
                g.setColor(isSelected ? Color.WHITE : NODE_BORDER);
                g.drawOval(nv.x - nv.radius, nv.y - nv.radius, nv.radius * 2, nv.radius * 2);

                // Text
                g.setColor(isSelected ? Color.BLACK : TEXT_COLOR);
                g.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g.getFontMetrics();
                String idStr = String.valueOf(nv.id);
                g.drawString(idStr, nv.x - fm.stringWidth(idStr) / 2, nv.y + 6);

                // Victimas text outside
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                fm = g.getFontMetrics();
                String vicStr = nv.victimas + " hab.";
                g.setColor(TEXT_COLOR);
                g.drawString(vicStr, nv.x - fm.stringWidth(vicStr) / 2, nv.y + nv.radius + 18);
            }
        }
    }

    // ======================== INIT UI ========================
    public interfaz() {
        setTitle("Grafos - Dijkstra & Bellman-Ford");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, NODE_COLOR));
        JLabel title = new JLabel("  \u26A1 Sistema de Rutas y Aldeas", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Pantallas
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createEditorScreen(), "EDITOR");
        mainPanel.add(createQueryScreen(), "QUERY");
        mainPanel.add(createResultsScreen(), "RESULTS");
        add(mainPanel, BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel("  Listo. Click derecho para agregar.");
        statusLabel.setForeground(TEXT_COLOR);
        statusLabel.setBackground(PANEL_BG);
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }

    // ======================== PANTALLA: EDITOR ========================
    private JPanel createEditorScreen() {
        JPanel screen = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(PANEL_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        sidebar.setPreferredSize(new Dimension(240, 0));

        sidebar.add(createSectionTitle("\u25CF Nodos"));
        sidebar.add(Box.createVerticalStrut(10));
        AnimatedButton btnAddNode = new AnimatedButton("+ Agregar Nodo", BTN_DEFAULT, NODE_COLOR);
        btnAddNode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAddNode.addActionListener(e -> agregarNodoDialog());
        sidebar.add(btnAddNode);

        sidebar.add(Box.createVerticalStrut(10));
        AnimatedButton btnDelNode = new AnimatedButton("Eliminar Sel.", BTN_DEFAULT, NODE_COLOR);
        btnDelNode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnDelNode.addActionListener(e -> eliminarSeleccion());
        sidebar.add(btnDelNode);

        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(createSectionTitle("\u2194 Aristas"));
        sidebar.add(Box.createVerticalStrut(10));
        AnimatedButton btnConnect = new AnimatedButton("Conectar", BTN_DEFAULT, EDGE_COLOR);
        btnConnect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnConnect.addActionListener(e -> iniciarModoConectar());
        sidebar.add(btnConnect);

        sidebar.add(Box.createVerticalStrut(40));
        sidebar.add(createSectionTitle("Algoritmo"));
        sidebar.add(Box.createVerticalStrut(10));

        ButtonGroup bg = new ButtonGroup();
        JRadioButton rbD = new JRadioButton("Dijkstra", true);
        rbD.setForeground(Color.WHITE);
        rbD.setBackground(PANEL_BG);
        rbD.setFocusPainted(false);
        rbD.addActionListener(e -> algoritmoSeleccionado = "Dijkstra");
        JRadioButton rbB = new JRadioButton("Bellman-Ford");
        rbB.setForeground(Color.WHITE);
        rbB.setBackground(PANEL_BG);
        rbB.setFocusPainted(false);
        rbB.addActionListener(e -> algoritmoSeleccionado = "Bellman-Ford");
        bg.add(rbD);
        bg.add(rbB);
        sidebar.add(rbD);
        sidebar.add(rbB);

        sidebar.add(Box.createVerticalStrut(20));
        AnimatedButton btnExec = new AnimatedButton("Ejecutar", ACCENT_GREEN, ACCENT_GREEN.brighter());
        btnExec.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnExec.addActionListener(e -> {
            limpiarSeleccion();
            cardLayout.show(mainPanel, "QUERY");
        });
        sidebar.add(btnExec);

        sidebar.add(Box.createVerticalGlue());

        screen.add(sidebar, BorderLayout.WEST);

        canvas = new GrafoCanvas();
        screen.add(canvas, BorderLayout.CENTER);
        return screen;
    }

    // ======================== PANTALLA: QUERY ========================
    private JPanel createQueryScreen() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG_DARK);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(PANEL_BG);
        AnimatedButton btnVolver = new AnimatedButton("\u2190 Volver", BTN_DEFAULT, NODE_COLOR);
        btnVolver.setPreferredSize(new Dimension(100, 35));
        btnVolver.addActionListener(e -> cardLayout.show(mainPanel, "EDITOR"));
        topPanel.add(btnVolver);
        screen.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_DARK);

        // Mapeo botones a funciones
        AnimatedButton btnSpecific = new AnimatedButton("Camino Específico", BTN_DEFAULT, NODE_COLOR);
        btnSpecific.setPreferredSize(new Dimension(300, 80));
        btnSpecific.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnSpecific.addActionListener(e -> {
            modoActual = "SEL_ORIGEN";
            statusLabel.setText("  Seleccione nodo ORIGEN el canvas");
            cardLayout.show(mainPanel, "EDITOR");
        });

        AnimatedButton btnAll = new AnimatedButton("Todos los Caminos", BTN_DEFAULT, NODE_COLOR);
        btnAll.setPreferredSize(new Dimension(300, 80));
        btnAll.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnAll.addActionListener(e -> {
            modoActual = "SEL_ORIGEN_TODOS";
            statusLabel.setText("  Seleccione nodo ORIGEN en el canvas");
            cardLayout.show(mainPanel, "EDITOR");
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        centerPanel.add(btnSpecific, gbc);
        gbc.gridx = 1;
        centerPanel.add(btnAll, gbc);

        screen.add(centerPanel, BorderLayout.CENTER);
        return screen;
    }

    // ======================== PANTALLA: RESULTADOS ========================
    private JPanel createResultsScreen() {
        resultPanel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(PANEL_BG);
        AnimatedButton btnVolver = new AnimatedButton("Finalizar", BTN_DEFAULT, NODE_COLOR);
        btnVolver.setPreferredSize(new Dimension(120, 35));
        btnVolver.addActionListener(e -> {
            if (masterAnimTimer != null)
                masterAnimTimer.stop();
            limpiarHighlights();
            limpiarSeleccion();
            modoActual = "NORMAL";
            cardLayout.show(mainPanel, "EDITOR");
        });
        topPanel.add(btnVolver);
        resultPanel.add(topPanel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setBackground(PANEL_BG);
        resultArea.setForeground(TEXT_COLOR);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setPreferredSize(new Dimension(350, 0));
        scroll.setBorder(null);

        resultPanel.add(scroll, BorderLayout.WEST);

        GrafoCanvas resultCanvas = new GrafoCanvas();
        resultPanel.putClientProperty("visualCanvas", resultCanvas);
        resultPanel.add(resultCanvas, BorderLayout.CENTER);

        return resultPanel;
    }

    private JLabel createSectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(NODE_COLOR);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        return lbl;
    }

    // ======================== LOGICA MOUSE ========================
    private void handleMousePress(MouseEvent e) {
        int mx = e.getX(), my = e.getY();
        NodoVisual clickedNode = nodosVisuales.stream().filter(n -> n.contains(mx, my)).findFirst().orElse(null);

        if (SwingUtilities.isLeftMouseButton(e)) {
            if (clickedNode == null) {
                // Click en espacio vacío = deseleccionar
                if (modoActual.equals("NORMAL")) {
                    limpiarSeleccion();
                }
                canvas.repaint();
                return;
            }

            switch (modoActual) {
                case "NORMAL":
                    if (nodoSeleccionado1 == clickedNode)
                        nodoSeleccionado1 = null;
                    else if (nodoSeleccionado1 == null)
                        nodoSeleccionado1 = clickedNode;
                    else if (nodoSeleccionado2 == clickedNode)
                        nodoSeleccionado2 = null;
                    else
                        nodoSeleccionado2 = clickedNode;

                    nodoDragging = clickedNode;
                    dragOffsetX = mx - clickedNode.x;
                    dragOffsetY = my - clickedNode.y;
                    break;
                case "CONECTAR":
                    if (nodoSeleccionado1 == null) {
                        nodoSeleccionado1 = clickedNode;
                        statusLabel.setText(" Seleccione DESTINO");
                    } else if (nodoSeleccionado1 != clickedNode) {
                        pedirPesoYConectar(clickedNode);
                    }
                    break;
                case "SEL_ORIGEN":
                    nodoSeleccionado1 = clickedNode;
                    modoActual = "SEL_DESTINO";
                    statusLabel.setText(" Seleccione DESTINO");
                    break;
                case "SEL_DESTINO":
                    if (clickedNode != nodoSeleccionado1) {
                        ejecutarAlgoritmoEspecifico(nodoSeleccionado1.id, clickedNode.id);
                        modoActual = "NORMAL";
                    }
                    break;
                case "SEL_ORIGEN_TODOS":
                    ejecutarAlgoritmoTodos(clickedNode.id);
                    modoActual = "NORMAL";
                    break;
            }
            canvas.repaint();
        }
    }

    private void mostrarMenuContexto(MouseEvent e) {
        NodoVisual nv = nodosVisuales.stream().filter(n -> n.contains(e.getX(), e.getY())).findFirst().orElse(null);
        JPopupMenu popup = new JPopupMenu();

        if (nv != null) {
            JMenuItem del = new JMenuItem("Eliminar Nodo " + nv.id);
            del.addActionListener(ev -> eliminarNodo(nv));
            popup.add(del);
        } else {
            JMenuItem add = new JMenuItem("Agregar Nodo Aquí");
            add.addActionListener(ev -> agregarNodoEn(e.getX(), e.getY()));
            popup.add(add);
        }
        popup.show(canvas, e.getX(), e.getY());
    }

    // ======================== LOGICA GRAFOS ========================
    private void iniciarModoConectar() {
        if (nodosVisuales.size() < 2) {
            JOptionPane.showMessageDialog(this, "Necesitas al menos 2 nodos para crear una arista.");
            return;
        }
        modoActual = "CONECTAR";
        limpiarSeleccion();
        statusLabel.setText("  MODO CONECTAR: Seleccione el nodo de ORIGEN");
    }

    private void pedirPesoYConectar(NodoVisual destino) {
        String input = JOptionPane.showInputDialog(this, "Peso de la arista:");
        if (input != null) {
            try {
                int p = Integer.parseInt(input.trim());
                aristasVisuales.add(new AristaVisual(nodoSeleccionado1.id, destino.id, p));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Debe ser número entero.");
            }
        }
        limpiarSeleccion();
        modoActual = "NORMAL";
        statusLabel.setText("  Editor");
    }

    private void agregarNodoDialog() {
        agregarNodoEn(canvas.getWidth() / 2, canvas.getHeight() / 2);
    }

    private void agregarNodoEn(int x, int y) {
        JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField tId = new JTextField(String.valueOf(nextNodeId));
        JTextField tVic = new JTextField("0");
        p.add(new JLabel("ID:"));
        p.add(tId);
        p.add(new JLabel("Afectados:"));
        p.add(tVic);

        if (JOptionPane.showConfirmDialog(this, p, "Nuevo Nodo",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(tId.getText().trim());
                int vic = Integer.parseInt(tVic.getText().trim());
                if (findNodo(id) != null) {
                    JOptionPane.showMessageDialog(this, "ID ya existe.");
                    return;
                }
                nodosVisuales.add(new NodoVisual(id, vic, x, y));
                if (id >= nextNodeId)
                    nextNodeId = id + 1;
                canvas.repaint();
            } catch (Exception e) {
            }
        }
    }

    private void eliminarSeleccion() {
        if (nodoSeleccionado1 != null) {
            if (nodoSeleccionado2 != null) {
                // Eliminar arista
                aristasVisuales
                        .removeIf(a -> a.origenId == nodoSeleccionado1.id && a.destinoId == nodoSeleccionado2.id);
            } else {
                eliminarNodo(nodoSeleccionado1);
            }
        }
        limpiarSeleccion();
        canvas.repaint();
    }

    private void eliminarNodo(NodoVisual nv) {
        nodosVisuales.remove(nv);
        aristasVisuales.removeIf(a -> a.origenId == nv.id || a.destinoId == nv.id);
        limpiarSeleccion();
        canvas.repaint();
    }

    private void limpiarSeleccion() {
        nodoSeleccionado1 = nodoSeleccionado2 = null;
    }

    private void limpiarHighlights() {
        nodosVisuales.forEach(n -> n.highlighted = false);
        aristasVisuales.forEach(a -> a.highlighted = false);
        canvas.repaint();
    }

    private NodoVisual findNodo(int id) {
        return nodosVisuales.stream().filter(n -> n.id == id).findFirst().orElse(null);
    }

    private grafo construirGrafoLogico() {
        if (nodosVisuales.isEmpty())
            return null;
        int maxId = nodosVisuales.stream().mapToInt(n -> n.id).max().orElse(0);
        grafo g = new grafo(maxId + 1);
        for (int i = 0; i <= maxId; i++) {
            NodoVisual nv = findNodo(i);
            g.agregarNodo(nv != null ? new nodo(nv.id, nv.victimas) : new nodo(i, 0));
        }
        for (AristaVisual av : aristasVisuales)
            g.agregarArista(av.origenId, av.destinoId, av.peso);
        return g;
    }

    // ======================== ALGORITMOS Y ANIMACION ========================
    private void ejecutarAlgoritmoEspecifico(int oId, int dId) {
        grafo g = construirGrafoLogico();
        if (g == null)
            return;
        try {
            List<nodo> camino = algoritmoSeleccionado.equals("Dijkstra")
                    ? new dijsktra().camino_corto_dijsktra(g, dId, oId)
                    : new bellmanFord().camino_corto_bellman(g, dId, oId);

            int dist = algoritmoSeleccionado.equals("Dijkstra") ? new dijsktra().distancia_camino_corto(g, dId, oId)
                    : new bellmanFord().distancia_camino_corto(g, dId, oId);

            g.resetVisitados();
            int vic = algoritmoSeleccionado.equals("Dijkstra") ? new dijsktra().numero_victimas_dijsktra(g, dId, oId)
                    : new bellmanFord().numero_victimas_bellman(g, dId, oId);

            StringBuilder sb = new StringBuilder("Camino Específico\n\n");
            sb.append("Origen: ").append(oId).append("\nDestino: ").append(dId).append("\n");
            sb.append("Distancia: ").append(dist).append("\n");
            sb.append("Víctimas: ").append(vic).append("\n\nCamino:\n");

            for (int i = 0; i < camino.size(); i++) {
                sb.append(" -> ").append(camino.get(i).getId());
            }

            resultArea.setText(sb.toString());
            cardLayout.show(mainPanel, "RESULTS");

            // Animacion fluida
            animarSecuenciaCaminos(Arrays.asList(camino));

        } catch (Exception e) {
            resultArea.setText("Error ejecutando: No hay camino o grafo inválido.");
            cardLayout.show(mainPanel, "RESULTS");
        }
    }

    private void ejecutarAlgoritmoTodos(int oId) {
        grafo g = construirGrafoLogico();
        if (g == null)
            return;

        List<List<nodo>> todosLosCaminos = new ArrayList<>();
        StringBuilder sb = new StringBuilder("Todos los Caminos\n\n");

        for (NodoVisual nv : nodosVisuales) {
            if (nv.id == oId)
                continue;
            try {
                g.resetVisitados();
                List<nodo> c = algoritmoSeleccionado.equals("Dijkstra")
                        ? new dijsktra().camino_corto_dijsktra(g, nv.id, oId)
                        : new bellmanFord().camino_corto_bellman(g, nv.id, oId);

                if (!c.isEmpty() && c.get(c.size() - 1).getId() == nv.id) {
                    todosLosCaminos.add(c);
                    sb.append("A nodo ").append(nv.id).append(": ");
                    for (int i = 0; i < c.size(); i++) {
                        sb.append(c.get(i).getId()).append(i < c.size() - 1 ? "->" : "");
                    }
                    sb.append("\n");
                }
            } catch (Exception e) {
            }
        }

        resultArea.setText(sb.toString());
        cardLayout.show(mainPanel, "RESULTS");

        // Ejecutar secuencias animadas
        animarSecuenciaCaminos(todosLosCaminos);
    }

    private void animarSecuenciaCaminos(List<List<nodo>> caminos) {
        if (masterAnimTimer != null)
            masterAnimTimer.stop();
        limpiarHighlights();

        if (caminos.isEmpty())
            return;

        // Animamos cada camino, nodo por nodo, y pasamos al siguiente camino
        // usando un state machine en el timer
        GrafoCanvas vc = (GrafoCanvas) resultPanel.getClientProperty("visualCanvas");

        masterAnimTimer = new javax.swing.Timer(600, new ActionListener() {
            int caminoIdx = 0;
            int pasoIdx = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (caminoIdx >= caminos.size()) {
                    ((javax.swing.Timer) e.getSource()).stop();
                    // Al finalizar, dejar todo seleccionado? O limpiar?
                    // Dejaremos encendido el último camino para ver algo
                    return;
                }

                List<nodo> path = caminos.get(caminoIdx);
                if (pasoIdx == 0) {
                    limpiarHighlights();
                }

                if (pasoIdx < path.size()) {
                    int idActual = path.get(pasoIdx).getId();
                    NodoVisual nv = findNodo(idActual);
                    if (nv != null)
                        nv.highlighted = true;

                    if (pasoIdx > 0) {
                        int idPrevio = path.get(pasoIdx - 1).getId();
                        aristasVisuales.forEach(a -> {
                            if (a.origenId == idPrevio && a.destinoId == idActual)
                                a.highlighted = true;
                        });
                    }
                    if (vc != null)
                        vc.repaint();
                    pasoIdx++;
                } else {
                    // Esperamos 1 tick extra y pasamos al siguiente camino
                    caminoIdx++;
                    pasoIdx = 0;
                }
            }
        });
        masterAnimTimer.start();
    }

    // ======================== MAIN ========================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
            }
            new interfaz();
        });
    }
}
