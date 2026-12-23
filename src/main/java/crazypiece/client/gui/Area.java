package crazypiece.client.gui;

/** Un rettangolo dello schermo. */
public record Area(int x, int y, int width, int height) {
    public int right() {
        return x + width;
    }

    public int bottom() {
        return y + height;
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= x && pointY >= y && pointX < right() && pointY < bottom();
    }

    /** La parte sinistra, larga {@code taken}. */
    public Area left(int taken) {
        return new Area(x, y, taken, height);
    }

    /** Ciò che resta togliendo {@code taken} da sinistra. */
    public Area afterLeft(int taken) {
        return new Area(x + taken, y, width - taken, height);
    }

    /** La parte alta, alta {@code taken}. */
    public Area top(int taken) {
        return new Area(x, y, width, taken);
    }

    /** Ciò che resta togliendo {@code taken} dall'alto. */
    public Area afterTop(int taken) {
        return new Area(x, y + taken, width, height - taken);
    }
}
