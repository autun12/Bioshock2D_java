package bioshock.game;

import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

// $SF: renamed from: BioShockMIDlet
public class BioShockMIDlet extends MIDlet {
    // $SF: renamed from: lm
    private AppCanvas appCanvas;
    // $SF: renamed from: ln
    public String contentName;

    public BioShockMIDlet() {
        this.contentName = this.getAppProperty("IA-X-contentName");
        System.out.println("contentName = " + this.contentName);
    }

    public void startApp() {
        if (this.appCanvas == null) {
            this.appCanvas = new GameCanvas(this);
            Display.getDisplay(this).setCurrent(this.appCanvas);
        } else {
            this.appCanvas.showNotify();
        }
    }

    public void destroyApp(boolean unconditional) {
        this.appCanvas.onSystemEvent(3);
    }

    public void pauseApp() {
        if (this.appCanvas == null) {
            return;
        }
        this.appCanvas.hideNotify();
    }
}
