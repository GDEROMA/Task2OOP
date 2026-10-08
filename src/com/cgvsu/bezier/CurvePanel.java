package com.cgvsu.bezier;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Холст: ввод точек, перетаскивание и отрисовка рассчитанной ломаной. */
public final class CurvePanel extends JPanel {
    private static final double TOLERANCE = 0.35;
    private static final int PICK_RADIUS = 11;
    private final List<Point2D.Double> points = new ArrayList<>();
    private List<Point2D.Double> curve = new ArrayList<>();
    private int selected = -1;
    private boolean dragging;
    private boolean showPolygon = true;
    private Consumer<String> statusListener = text -> { };

    public CurvePanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1000, 650));
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (SwingUtilities.isRightMouseButton(e)) {
                    selected = findPoint(e.getX(), e.getY());
                    deleteSelected();
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    selected = findPoint(e.getX(), e.getY());
                    if (selected < 0) {
                        points.add(new Point2D.Double(e.getX(), e.getY()));
                        selected = points.size() - 1;
                    }
                    dragging = true;
                    updateCurve();
                }
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (dragging && selected >= 0) {
                    points.get(selected).setLocation(
                            Math.max(0, Math.min(getWidth() - 1, e.getX())),
                            Math.max(0, Math.min(getHeight() - 1, e.getY())));
                    updateCurve();
                }
            }
            @Override public void mouseReleased(MouseEvent e) { dragging = false; }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        bind("DELETE", "delete", this::deleteSelected);
        bind("BACK_SPACE", "backspace", this::deleteSelected);
        bind("ESCAPE", "deselect", () -> { selected = -1; repaint(); });
    }

    private void bind(String key, String name, Runnable action) {
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    public void setStatusListener(Consumer<String> listener) {
        statusListener = listener;
        updateCurve();
    }

    public void setShowPolygon(boolean show) { showPolygon = show; repaint(); }

    public void clear() {
        points.clear();
        selected = -1;
        dragging = false;
        updateCurve();
    }

    public void removeLast() {
        if (!points.isEmpty()) {
            points.remove(points.size() - 1);
            selected = -1;
            dragging = false;
            updateCurve();
        }
    }

    public void deleteSelected() {
        if (selected >= 0 && selected < points.size()) {
            points.remove(selected);
            selected = -1;
            dragging = false;
            updateCurve();
        }
    }

    public void loadExample() {
        points.clear();
        double w = getWidth() > 0 ? getWidth() : 1000;
        double h = getHeight() > 0 ? getHeight() : 650;
        points.add(new Point2D.Double(w * 0.12, h * 0.75));
        points.add(new Point2D.Double(w * 0.27, h * 0.12));
        points.add(new Point2D.Double(w * 0.73, h * 0.88));
        points.add(new Point2D.Double(w * 0.88, h * 0.25));
        selected = -1;
        dragging = false;
        updateCurve();
    }

    private int findPoint(double x, double y) {
        // При совпадении точек выбирается последняя добавленная.
        for (int i = points.size() - 1; i >= 0; i--) {
            if (points.get(i).distance(x, y) <= PICK_RADIUS) return i;
        }
        return -1;
    }

    private void updateCurve() {
        curve = BezierCurve.approximate(points, TOLERANCE);
        statusListener.accept("Точек: " + points.size() + "     Степень: "
                + (points.isEmpty() ? "—" : points.size() - 1)
                + "     Сегментов: " + Math.max(0, curve.size() - 1));
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (points.isEmpty()) {
                g.setColor(new Color(105, 116, 132));
                g.setFont(getFont().deriveFont(19f));
                g.drawString("Нажмите на холст, чтобы добавить первую точку", 36, 60);
                g.setFont(getFont().deriveFont(14f));
                g.drawString("Или нажмите «Пример», чтобы увидеть кубическую кривую Безье", 36, 88);
                return;
            }
            if (showPolygon && points.size() > 1) {
                g.setColor(new Color(172, 183, 197));
                g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_ROUND, 10f, new float[]{6f, 5f}, 0f));
                g.draw(polyline(points));
            }
            if (curve.size() > 1) {
                g.setColor(new Color(37, 99, 235));
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g.draw(polyline(curve));
            }
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            for (int i = 0; i < points.size(); i++) {
                Point2D.Double p = points.get(i);
                if (i == selected) {
                    g.setColor(new Color(219, 234, 254));
                    g.fill(new Ellipse2D.Double(p.x - 11, p.y - 11, 22, 22));
                }
                g.setColor(i == 0 || i == points.size() - 1
                        ? new Color(15, 118, 110) : new Color(234, 88, 12));
                g.fill(new Ellipse2D.Double(p.x - 5, p.y - 5, 10, 10));
                g.setColor(new Color(51, 65, 85));
                g.drawString("P" + i, (float) Math.max(4, Math.min(getWidth() - 36, p.x + 10)),
                        (float) Math.max(15, p.y - 10));
            }
        } finally {
            g.dispose();
        }
    }

    private static Path2D polyline(List<Point2D.Double> vertices) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(vertices.get(0).x, vertices.get(0).y);
        for (int i = 1; i < vertices.size(); i++) {
            path.lineTo(vertices.get(i).x, vertices.get(i).y);
        }
        return path;
    }
}
