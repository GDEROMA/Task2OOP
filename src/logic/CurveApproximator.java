package logic;

import data.ControlPoint;
import java.util.List;

public interface CurveApproximator {
    List<ControlPoint> approximate(List<ControlPoint> controlPoints);
}
