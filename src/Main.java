import com.cgvsu.bezier.CurvePanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Точка входа. Запустите Main.main() в IntelliJ IDEA. */
public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showWindow);
    }

    private static void showWindow() {
        JFrame frame = new JFrame("Task 2 · Вариант 11 · Кривые Безье");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        CurvePanel canvas = new CurvePanel();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton example = new JButton("Пример");
        JButton removeLast = new JButton("Убрать последнюю");
        JButton clear = new JButton("Очистить");
        JCheckBox polygon = new JCheckBox("Контрольная ломаная", true);
        toolbar.add(example);
        toolbar.add(removeLast);
        toolbar.add(clear);
        toolbar.add(polygon);
        example.addActionListener(e -> { canvas.loadExample(); canvas.requestFocusInWindow(); });
        removeLast.addActionListener(e -> { canvas.removeLast(); canvas.requestFocusInWindow(); });
        clear.addActionListener(e -> { canvas.clear(); canvas.requestFocusInWindow(); });
        polygon.addActionListener(e -> { canvas.setShowPolygon(polygon.isSelected()); canvas.requestFocusInWindow(); });

        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 5));
        footer.setBorder(new EmptyBorder(8, 14, 10, 14));
        JLabel status = new JLabel();
        canvas.setStatusListener(status::setText);
        footer.add(status);
        footer.add(new JLabel("ЛКМ: добавить / перетащить точку    ·    ПКМ или Delete: удалить точку    ·    Esc: снять выделение"));
        frame.add(toolbar, BorderLayout.NORTH);
        frame.add(canvas, BorderLayout.CENTER);
        frame.add(footer, BorderLayout.SOUTH);
        frame.pack();
        frame.setMinimumSize(new Dimension(860, 500));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        canvas.requestFocusInWindow();
    }
}
