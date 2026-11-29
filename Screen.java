import javax.swing.*;
import java.awt.*;

public class Screen extends JComponent {
    boolean[][] gfx;
    int scale;

    public Screen(int scale) {
        this.scale = scale;
        this.gfx = new boolean[32][64];
    }

    @Override
    public void paintComponent(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0,0,64*scale,32*scale);

        g.setColor(Color.WHITE);
        for (int y = 0; y < gfx.length; y++) {
            for (int x = 0; x < gfx[y].length; x++) {
                if (gfx[y][x]) {
                    g.fillRect(x*scale, y*scale, scale, scale);
                }
            }
        }
    }

    public void updateGFX(boolean[][] gfx) {
        this.gfx = gfx;
        repaint();
    }
}
