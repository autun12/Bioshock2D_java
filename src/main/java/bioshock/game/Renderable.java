package bioshock.game;

import javax.microedition.lcdui.Graphics;

// $SF: renamed from: ac
public abstract class Renderable {
    public Renderable() {
    }

    // $SF: renamed from: a
    public abstract void draw(Graphics g, int x, int y, int transform);

    // $SF: renamed from: aU
    public abstract int getOffsetX(int transform);

    // $SF: renamed from: aV
    public abstract int getOffsetY(int transform);

    // $SF: renamed from: aW
    public abstract int getWidth(int transform);

    // $SF: renamed from: aX
    public abstract int getHeight(int transform);
}
