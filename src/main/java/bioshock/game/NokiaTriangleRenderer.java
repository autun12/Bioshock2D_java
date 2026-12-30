package bioshock.game;

import com.nokia.mid.ui.DirectUtils;
import javax.microedition.lcdui.Graphics;

// $SF: renamed from: v
public class NokiaTriangleRenderer implements TriangleRenderer {
    public NokiaTriangleRenderer() {
    }

    // $SF: renamed from: a
    public void fillTriangle(Graphics g, int x1, int y1, int x2, int y2, int x3, int y3, int alpha) {
        DirectUtils.getDirectGraphics(g).fillTriangle(
            x1,
            y1,
            x2,
            y2,
            x3,
            y3,
            (alpha << 24) | (g.getColor() & 0xffffff)
        );
    }
}
