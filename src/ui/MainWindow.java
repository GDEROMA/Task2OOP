package ui;

import data.CurveModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class MainWindow extends JFrame {
    private final CurvePanel canvas;

    public MainWindow(CurveModel model) {
        super("Task 2, Вариант 11, Кривые Безье");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        canvas = new CurvePanel(model);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton example = new JButton("Пример");
        JButton removeLast = new JButton("Убрать последнюю");
        JButton clear = new JButton("Очистить");
        toolbar.add(example);
        toolbar.add(removeLast);
        toolbar.add(clear);
        example.addActionListener(e -> { canvas.loadExample(); canvas.requestFocusInWindow(); });
        removeLast.addActionListener(e -> { canvas.removeLast(); canvas.requestFocusInWindow(); });
        clear.addActionListener(e -> { canvas.clear(); canvas.requestFocusInWindow(); });

        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 5));
        footer.setBorder(new EmptyBorder(8, 14, 10, 14));
        JLabel status = new JLabel();
        canvas.setStatusListener(status::setText);
        footer.add(status);
        add(toolbar, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        pack();
        setMinimumSize(new Dimension(860, 500));
        setLocationRelativeTo(null);
    }
}