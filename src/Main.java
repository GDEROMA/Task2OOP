import data.CurveModel;
import logic.BezierCurve;
import logic.CurveApproximator;
import ui.MainWindow;
import javax.swing.SwingUtilities;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CurveApproximator approximator = new BezierCurve(0.35);
            CurveModel model = new CurveModel(approximator);
            MainWindow window = new MainWindow(model);
            window.setVisible(true);
        });
    }
}
