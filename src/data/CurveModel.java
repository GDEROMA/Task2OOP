package data;

import logic.CurveApproximator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class CurveModel {
    private final List<ControlPoint> controlPoints = new ArrayList<>();
    private final CurveApproximator approximator;
    private List<ControlPoint> curvePoints = Collections.emptyList();

    public CurveModel(CurveApproximator approximator) {
        this.approximator = Objects.requireNonNull(approximator);
    }

    public List<ControlPoint> getControlPoints() {
        return Collections.unmodifiableList(new ArrayList<>(controlPoints));
    }

    public List<ControlPoint> getCurvePoints() {
        return curvePoints;
    }

    public int getPointCount() {
        return controlPoints.size();
    }

    public void addPoint(double x, double y) {
        controlPoints.add(new ControlPoint(x, y));
        updateCurve();
    }

    public void movePoint(int index, double x, double y) {
        controlPoints.set(index, new ControlPoint(x, y));
        updateCurve();
    }

    public void removeLast() {
        if (!controlPoints.isEmpty()) {
            controlPoints.remove(controlPoints.size() - 1);
            updateCurve();
        }
    }

    public void clear() {
        controlPoints.clear();
        updateCurve();
    }

    public void loadExample(double width, double height) {
        List<ControlPoint> example = new ArrayList<>();
        example.add(new ControlPoint(width * 0.12, height * 0.75));
        example.add(new ControlPoint(width * 0.27, height * 0.12));
        example.add(new ControlPoint(width * 0.73, height * 0.88));
        example.add(new ControlPoint(width * 0.88, height * 0.25));
        controlPoints.clear();
        controlPoints.addAll(example);
        updateCurve();
    }

    public int findPoint(double x, double y, double radius) {
        for (int i = controlPoints.size() - 1; i >= 0; i--) {
            if (controlPoints.get(i).distanceTo(x, y) <= radius) {
                return i;
            }
        }
        return -1;
    }

    private void updateCurve() {
        curvePoints = Collections.unmodifiableList(new ArrayList<>(approximator.approximate(getControlPoints())));
    }
}
