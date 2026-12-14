package com.aknoia.crazypiece.client.gui;

/**
 * Axis-aligned rectangle used by the hand-drawn CrazyPiece screens to lay out widgets and
 * to test whether the mouse is over them.
 */
public record HitBox(int x, int y, int w, int h) {

    public int right() {
        return x + w;
    }

    public int bottom() {
        return y + h;
    }

    /** Half-open test: the right and bottom edges are outside the box. */
    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    /** Closed test: the right and bottom edges are inside the box. */
    public boolean containsInclusive(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }
}
