package data;

public final class ControlPoint {
    private final double x;
    private final double y;

    public ControlPoint(double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Координаты должны быть конечными числами");
        }
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double distanceTo(double x, double y) {
        return Math.hypot(this.x - x, this.y - y);
    }

    public ControlPoint midpoint(ControlPoint other) {
        return new ControlPoint(0.5 * x + 0.5 * other.x, 0.5 * y + 0.5 * other.y);
    }
}
