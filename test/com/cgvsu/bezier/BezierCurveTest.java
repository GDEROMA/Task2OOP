package com.cgvsu.bezier;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/** Автономные тесты: не требуют JUnit или Maven. */
public final class BezierCurveTest {
    private static int checks;

    public static void main(String[] args) {
        List<Point2D.Double> empty = Collections.emptyList();
        check(BezierCurve.approximate(empty, 0.35).isEmpty(), "Пустой ввод");
        expectError(() -> BezierCurve.evaluate(empty, 0));
        List<Point2D.Double> single = List.of(p(20, 30));
        near(BezierCurve.evaluate(single, 0.73), p(20, 30));
        check(BezierCurve.approximate(single, 0.35).size() == 1, "Одна точка");
        near(BezierCurve.evaluate(List.of(p(0, 0), p(100, 200)), 0.25), p(25, 50));
        near(BezierCurve.evaluate(List.of(p(0, 0), p(50, 100), p(100, 0)), 0.5), p(50, 50));
        near(BezierCurve.evaluate(List.of(p(0, 0), p(0, 100), p(100, 100), p(100, 0)), 0.5), p(50, 75));
        checkApproximation(List.of(p(100, 100), p(100, 100), p(100, 100)));
        checkApproximation(List.of(p(100, 100), p(700, 80), p(50, 500), p(100, 100)));
        checkApproximation(List.of(p(10, 10), p(700, 10), p(-200, 10), p(40, 10)));
        checkApproximation(List.of(p(50, 0), p(50, 500), p(50, -300), p(50, 200)));
        checkApproximation(List.of(p(0, 0), p(0, 0), p(500, 300), p(500, 300)));

        Random random = new Random(2026);
        for (int degree = 1; degree <= 12; degree++) {
            List<Point2D.Double> points = new ArrayList<>();
            for (int i = 0; i <= degree; i++) {
                points.add(p(random.nextDouble() * 1000, random.nextDouble() * 600));
            }
            near(BezierCurve.evaluate(points, 0), points.get(0));
            near(BezierCurve.evaluate(points, 1), points.get(degree));
            for (int step = 0; step <= 40; step++) {
                double t = step / 40.0;
                // Независимая проверка через формулу Бернштейна из методички.
                near(BezierCurve.evaluate(points, t), bernstein(points, t));
            }
            List<Point2D.Double> reverse = new ArrayList<>(points);
            Collections.reverse(reverse);
            near(BezierCurve.evaluate(points, 0.31), BezierCurve.evaluate(reverse, 0.69));
            checkApproximation(points);
        }
        Point2D.Double original = p(10, 20);
        List<Point2D.Double> input = List.of(original, p(40, 80));
        BezierCurve.evaluate(input, 0.7);
        List<Point2D.Double> output = BezierCurve.approximate(input, 0.35);
        output.get(0).x = 1000;
        near(original, p(10, 20));
        expectError(() -> BezierCurve.evaluate(single, -0.1));
        expectError(() -> BezierCurve.evaluate(single, Double.NaN));
        expectError(() -> BezierCurve.approximate(single, 0));
        expectError(() -> BezierCurve.approximate(single, Double.POSITIVE_INFINITY));
        expectError(() -> BezierCurve.approximate(List.of(p(Double.NaN, 0)), 1));
        expectError(() -> BezierCurve.approximate(Arrays.asList((Point2D.Double) null), 1));
        System.out.println("BezierCurveTest: OK (" + checks + " checks)");
    }

    private static void checkApproximation(List<Point2D.Double> points) {
        List<Point2D.Double> line = BezierCurve.approximate(points, 0.35);
        near(line.get(0), points.get(0));
        near(line.get(line.size() - 1), points.get(points.size() - 1));
        for (int step = 0; step <= 1000; step++) {
            Point2D.Double sample = bernstein(points, step / 1000.0);
            double distance = Double.POSITIVE_INFINITY;
            for (int i = 1; i < line.size(); i++) {
                Point2D.Double a = line.get(i - 1), b = line.get(i);
                distance = Math.min(distance, Line2D.ptSegDist(a.x, a.y, b.x, b.y,
                        sample.x, sample.y));
            }
            check(distance <= 0.350001, "Отклонение от ломаной: " + distance);
        }
    }

    private static Point2D.Double bernstein(List<Point2D.Double> points, double t) {
        int n = points.size() - 1;
        double choose = 1, x = 0, y = 0;
        for (int i = 0; i <= n; i++) {
            double weight = choose * Math.pow(t, i) * Math.pow(1 - t, n - i);
            x += weight * points.get(i).x;
            y += weight * points.get(i).y;
            choose *= (double) (n - i) / (i + 1);
        }
        return p(x, y);
    }

    private static Point2D.Double p(double x, double y) { return new Point2D.Double(x, y); }
    private static void near(Point2D.Double a, Point2D.Double b) {
        check(a.distance(b) < 1e-7, "Ожидалось " + b + ", получено " + a);
    }
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private static void expectError(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Ожидалось IllegalArgumentException");
    }
}
