package logic;

import data.ControlPoint;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

public final class BezierCurve implements CurveApproximator {
    private static final int MAX_DEPTH = 18;
    private final double pogreshn;

    public BezierCurve(double pogreshn) {
        if (!Double.isFinite(pogreshn) || pogreshn <= 0) {
            throw new IllegalArgumentException("Погрешность должна быть положительным конечным числом");
        }
        this.pogreshn = pogreshn;
    }

    @Override
    public List<ControlPoint> approximate(List<ControlPoint> controlPoints) {
        List<ControlPoint> result = new ArrayList<>();
        if (controlPoints.isEmpty()) {
            return result;
        }
        result.add(controlPoints.get(0));
        if (controlPoints.size() > 1) {
            subdivide(controlPoints.toArray(new ControlPoint[0]), 0, result);
        }
        return result;
    }

    private void subdivide(ControlPoint[] points, int depth, List<ControlPoint> result) {
        if (depth >= MAX_DEPTH || isFlat(points)) {
            result.add(points[points.length - 1]);
            return;
        }
        int count = points.length;
        ControlPoint[] work = points.clone();
        ControlPoint[] left = new ControlPoint[count];
        ControlPoint[] right = new ControlPoint[count];
        left[0] = work[0];
        right[count - 1] = work[count - 1];
        for (int level = 1; level < count; level++) {
            for (int i = 0; i < count - level; i++) {
                work[i] = work[i].midpoint(work[i + 1]);
            }
            left[level] = work[0];
            right[count - level - 1] = work[count - level - 1];
        }
        subdivide(left, depth + 1, result);
        subdivide(right, depth + 1, result);
    }

    private boolean isFlat(ControlPoint[] points) {
        ControlPoint start = points[0];
        ControlPoint end = points[points.length - 1];
        for (int i = 1; i < points.length - 1; i++) {
            if (Line2D.ptSegDist(start.getX(), start.getY(), end.getX(), end.getY(), points[i].getX(), points[i].getY()) > pogreshn) {
                return false;
            }
        }
        return true;
    }
}
