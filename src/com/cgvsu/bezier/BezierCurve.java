package com.cgvsu.bezier;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/** Математика кривой Безье, независимая от интерфейса. */
public final class BezierCurve {
    private static final int MAX_DEPTH = 18;

    private BezierCurve() { }

    /** Алгоритм де Кастельжо: последовательная линейная интерполяция. */
    public static Point2D.Double evaluate(List<Point2D.Double> points, double t) {
        validate(points);
        if (points.isEmpty()) {
            throw new IllegalArgumentException("Нужна хотя бы одна точка");
        }
        if (!Double.isFinite(t) || t < 0 || t > 1) {
            throw new IllegalArgumentException("Параметр t должен принадлежать [0, 1]");
        }
        Point2D.Double[] work = copy(points);
        for (int level = work.length - 1; level > 0; level--) {
            for (int i = 0; i < level; i++) {
                work[i].x = (1 - t) * work[i].x + t * work[i + 1].x;
                work[i].y = (1 - t) * work[i].y + t * work[i + 1].y;
            }
        }
        return work[0];
    }

    /**
     * Аппроксимация ломаной с адаптивным разбиением при t = 1/2.
     * tolerance задаёт допустимое отклонение в пикселях.
     * Защита MAX_DEPTH ограничивает рекурсию для экстремальных входных данных.
     */
    public static List<Point2D.Double> approximate(List<Point2D.Double> points,
                                                   double tolerance) {
        validate(points);
        if (!Double.isFinite(tolerance) || tolerance <= 0) {
            throw new IllegalArgumentException("Погрешность должна быть положительной");
        }
        List<Point2D.Double> result = new ArrayList<>();
        if (points.isEmpty()) return result;
        result.add(new Point2D.Double(points.get(0).x, points.get(0).y));
        if (points.size() > 1) subdivide(copy(points), tolerance, 0, result);
        return result;
    }

    private static void subdivide(Point2D.Double[] points, double tolerance, int depth,
                                  List<Point2D.Double> result) {
        if (depth >= MAX_DEPTH || isFlat(points, tolerance)) {
            Point2D.Double end = points[points.length - 1];
            result.add(new Point2D.Double(end.x, end.y));
            return;
        }
        int count = points.length;
        Point2D.Double[] work = new Point2D.Double[count];
        Point2D.Double[] left = new Point2D.Double[count];
        Point2D.Double[] right = new Point2D.Double[count];
        for (int i = 0; i < count; i++) {
            work[i] = new Point2D.Double(points[i].x, points[i].y);
        }
        left[0] = new Point2D.Double(work[0].x, work[0].y);
        right[count - 1] = new Point2D.Double(work[count - 1].x, work[count - 1].y);
        for (int level = 1; level < count; level++) {
            for (int i = 0; i < count - level; i++) {
                work[i].x = 0.5 * work[i].x + 0.5 * work[i + 1].x;
                work[i].y = 0.5 * work[i].y + 0.5 * work[i + 1].y;
            }
            left[level] = new Point2D.Double(work[0].x, work[0].y);
            Point2D.Double end = work[count - level - 1];
            right[count - level - 1] = new Point2D.Double(end.x, end.y);
        }
        subdivide(left, tolerance, depth + 1, result);
        subdivide(right, tolerance, depth + 1, result);
    }

    private static boolean isFlat(Point2D.Double[] points, double tolerance) {
        Point2D.Double start = points[0];
        Point2D.Double end = points[points.length - 1];
        for (int i = 1; i < points.length - 1; i++) {
            // Расстояние именно до отрезка: учитываем коллинеарный выход за концы.
            if (Line2D.ptSegDist(start.x, start.y, end.x, end.y,
                    points[i].x, points[i].y) > tolerance) return false;
        }
        return true;
    }

    private static Point2D.Double[] copy(List<Point2D.Double> points) {
        Point2D.Double[] result = new Point2D.Double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            result[i] = new Point2D.Double(points.get(i).x, points.get(i).y);
        }
        return result;
    }

    private static void validate(List<Point2D.Double> points) {
        if (points == null) throw new IllegalArgumentException("Список точек не задан");
        for (Point2D.Double p : points) {
            if (p == null || !Double.isFinite(p.x) || !Double.isFinite(p.y)) {
                throw new IllegalArgumentException("Координаты должны быть конечными числами");
            }
        }
    }
}
