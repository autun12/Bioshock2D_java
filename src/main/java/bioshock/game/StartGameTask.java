package bioshock.game;

import java.util.TimerTask;

// $SF: renamed from: i
public final class StartGameTask extends TimerTask {
    // $SF: renamed from: z
    public final GameCanvas game;

    public StartGameTask(GameCanvas canvas) {
        this.game = canvas;
    }

    public void run() {
        try {
            this.game.loadOrSaveSettings((byte) 1);
            this.game.onSystemEvent(3);
        } catch (Throwable e) {
            System.out.println("Error in IASDK.start " + e);
        }
    }
}
