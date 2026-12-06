/*
    Copyright (c) 2026 tobyd25

    This Source Code Form is subject to the terms of the Mozilla Public
    License, v. 2.0. If a copy of the MPL was not distributed with this
    file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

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

        int scale = 20;

        // set CPU speed
        int speed = 600;
        if (args.length == 2) {
            speed = Integer.parseInt(args[1]);
        }

        JFrame frame = new JFrame();
        Screen screen = new Screen(scale);

        InputHandler inputHandler = new InputHandler();

        frame.setSize(64 * scale, 32 * scale);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(screen);
        frame.addKeyListener(inputHandler);
        frame.setVisible(true);

        double start;
        double end;

        // initialize the chip8 system and load the game into the memory
        Memory memory = new Memory();
        memory.loadRom(args[0]);
        Cpu cpu = new Cpu(memory);

        // emulation loop
        while (true) {
            start = System.currentTimeMillis();

            // emulate CPU cycles according to speed
            for (int i = 0; i < speed / 60; i++) {
                cpu.cycle();
            }

            // if the draw flag is set update the screen
            if (cpu.getDrawFlag()) {
                screen.updateGFX(memory.getGfx());
                cpu.clearDrawFlag();
            }

            // store key press state (press and release)
            cpu.setKeys(inputHandler.getKeys());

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
