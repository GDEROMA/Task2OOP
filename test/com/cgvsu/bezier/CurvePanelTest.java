package com.cgvsu.bezier;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/** Проверка взаимодействий с холстом; работает без графического экрана. */
public final class CurvePanelTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            CurvePanel panel = new CurvePanel();
            panel.setSize(1000, 650);
            String[] status = {""};
            panel.setStatusListener(text -> status[0] = text);
            check(status[0].contains("Точек: 0"), "Пустой холст");
            click(panel, 100, 300, MouseEvent.BUTTON1);
            click(panel, 250, 100, MouseEvent.BUTTON1);
            click(panel, 600, 400, MouseEvent.BUTTON1);
            check(status[0].contains("Точек: 3"), "Добавление точек");
            event(panel, MouseEvent.MOUSE_PRESSED, 250, 100, MouseEvent.BUTTON1);
            event(panel, MouseEvent.MOUSE_DRAGGED, 300, 50, MouseEvent.NOBUTTON);
            event(panel, MouseEvent.MOUSE_RELEASED, 300, 50, MouseEvent.BUTTON1);
            click(panel, 300, 50, MouseEvent.BUTTON1);
            check(status[0].equals("Точек: 3"), "Точка переместилась: повторный клик не добавляет новую");
            click(panel, 300, 50, MouseEvent.BUTTON3);
            click(panel, 800, 500, MouseEvent.BUTTON3);
            check(status[0].equals("Точек: 3"), "ПКМ не меняет точки");
            for (String key : new String[]{"DELETE", "BACK_SPACE", "ESCAPE"}) {
                check(panel.getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(key)) == null,
                        "Не должно быть действия для " + key);
            }
            for (int i = 0; i < 4; i++) panel.removeLast();
            check(status[0].equals("Точек: 0"), "Удаление последней на пустом холсте");
            panel.loadExample();
            check(status[0].equals("Точек: 4"), "Пример и простой счётчик");
            if (args.length > 0) {
                try { ImageIO.write(paint(panel), "png", new File(args[0])); }
                catch (Exception ex) { throw new RuntimeException(ex); }
            }
            panel.clear();
            check(status[0].contains("Точек: 0"), "Очистка");
            paint(panel);
            System.out.println("CurvePanelTest: OK (mouse, drag, ignored shortcuts, remove last, clear, example, rendering)");
        });
    }

    private static BufferedImage paint(CurvePanel panel) {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        return image;
    }
    private static void click(CurvePanel p, int x, int y, int button) {
        event(p, MouseEvent.MOUSE_PRESSED, x, y, button);
        event(p, MouseEvent.MOUSE_RELEASED, x, y, button);
    }
    private static void event(CurvePanel p, int type, int x, int y, int button) {
        p.dispatchEvent(new MouseEvent(p, type, System.currentTimeMillis(), 0, x, y, 1, false, button));
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
