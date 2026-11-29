import javax.swing.*;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final ConsoleHandler console = new ConsoleHandler();

    public static void main(String[] args) {
        LOGGER.addHandler(console);
        console.setLevel(Level.INFO);
        LOGGER.setLevel(Level.INFO);

        // setup render system and register input callbacks
        int scale = 20;
        JFrame frame = new JFrame();
        Screen screen = new Screen(scale);
        frame.setSize(64 * scale, 32 * scale);
        frame.setResizable(false);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(screen);
        frame.addKeyListener(screen);

        double start;
        double end;

        // initialize the chip8 system and load the game into the memory
        Cpu cpu = new Cpu();
        cpu.loadRom(args[0]);

        // emulation loop
        while (true) {
            start = System.currentTimeMillis();
            // emulate 1 cycle
            cpu.cycle();

            // if the draw flag is set update the screen
            if (cpu.getDrawFlag()) {
                screen.updateGFX(cpu.getGfx());
                cpu.clearDrawFlag();
            }

            // store key press state (press and release)
            cpu.setKeys(screen.getKeys());

            end = System.currentTimeMillis();
            if (end - start < 1000 / 60) {
                try {
                    Thread.sleep(Math.round((double) 1000 / 60 - (end - start)));
                } catch (Exception e) {
                    IO.println(e.getMessage());
                }
            }
        }
    }
}
