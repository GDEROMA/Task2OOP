package ui;

import data.ControlPoint;
import data.CurveModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class CurvePanel extends JPanel {
    private static final int PICK_RADIUS = 11;
    private final CurveModel model;
    private int selected = -1;
    private boolean dragging;
    private Consumer<String> statusListener = text -> { };

    public CurvePanel(CurveModel model) {
        this.model = Objects.requireNonNull(model);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1000, 650));
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (SwingUtilities.isLeftMouseButton(e)) {
                    selected = model.findPoint(e.getX(), e.getY(), PICK_RADIUS);
                    if (selected < 0) {
                        model.addPoint(e.getX(), e.getY());
                        selected = model.getPointCount() - 1;
                    }
                    dragging = true;
                    refreshView();
                }
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (dragging && selected >= 0) {
                    model.movePoint(selected, Math.max(0, Math.min(getWidth() - 1, e.getX())), Math.max(0, Math.min(getHeight() - 1, e.getY())));
                    refreshView();
                }
            }
            @Override public void mouseReleased(MouseEvent e) { dragging = false; }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setStatusListener(Consumer<String> listener) {
        statusListener = Objects.requireNonNull(listener);
        refreshView();
    }

    public void clear() {
        model.clear();
        resetSelection();
    }

    public void removeLast() {
        model.removeLast();
        resetSelection();
    }

    public void loadExample() {
        double width = getWidth() > 0 ? getWidth() : getPreferredSize().width;
        double height = getHeight() > 0 ? getHeight() : getPreferredSize().height;
        model.loadExample(width, height);
        resetSelection();
    }

    private void resetSelection() {
        selected = -1;
        dragging = false;
        refreshView();
    }

    private void refreshView() {
        statusListener.accept("Точек: " + model.getPointCount());
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        List<ControlPoint> points = model.getControlPoints();
        List<ControlPoint> curve = model.getCurvePoints();
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (curve.size() > 1) {
                g.setColor(new Color(37, 99, 235));
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(polyline(curve));
            }
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            for (int i = 0; i < points.size(); i++) {
                ControlPoint p = points.get(i);
                if (i == selected) {
                    g.setColor(new Color(219, 234, 254));
                    g.fill(new Ellipse2D.Double(p.getX() - 11, p.getY() - 11, 22, 22));
                }
                g.setColor(i == 0 || i == points.size() - 1 ? new Color(15, 118, 110) : new Color(234, 88, 12));
                g.fill(new Ellipse2D.Double(p.getX() - 5, p.getY() - 5, 10, 10));
                g.setColor(new Color(51, 65, 85));
                g.drawString("P" + i, (float) Math.max(4, Math.min(getWidth() - 36, p.getX() + 10)), (float) Math.max(15, p.getY() - 10));
            }
        } finally {
            g.dispose();
        }
    }

    private Path2D polyline(List<ControlPoint> vertices) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(vertices.get(0).getX(), vertices.get(0).getY());
        for (int i = 1; i < vertices.size(); i++) {
            path.lineTo(vertices.get(i).getX(), vertices.get(i).getY());
        }
        return path;
    }
}
