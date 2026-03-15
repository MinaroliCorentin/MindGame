package data;

public enum Rotation {

    DEG_0(0),
    DEG_90(90),
    DEG_180(180),
    DEG_270(270);

    private final int angle;

    Rotation(int angle) {
        this.angle = angle;
    }

    public int getAngle() {
        return angle;
    }
}