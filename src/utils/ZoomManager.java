package utils;

public class ZoomManager {

    private static final double MAX_SCALE = 3.0;
    private static final double MIN_SCALE = 0.5;
    private static final double ZOOM_STEP = 0.1;

    private double scale = 1.0;

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = clamp(scale);
    }

    public double zoomIn() {
        scale = clamp(scale + ZOOM_STEP);
        return scale;
    }

    public double zoomOut() {
        scale = clamp(scale - ZOOM_STEP);
        return scale;
    }

    public double resetZoom() {
        scale = 1.0;
        return scale;
    }

    private double clamp(double value) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
    }
}
