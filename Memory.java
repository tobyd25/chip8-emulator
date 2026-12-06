/*
    Copyright (c) 2026 tobyd25

    This Source Code Form is subject to the terms of the Mozilla Public
    License, v. 2.0. If a copy of the MPL was not distributed with this
    file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class Memory {
    // 4kb memory
    private final byte[] memory = new byte[4096];
    private final boolean[][] gfx = new boolean[32][64];

    // fontset 8 bit * 80
    private static final short[] chip8_fontset = {
            0xF0, 0x90, 0x90, 0x90, 0xF0, // 0
            0x20, 0x60, 0x20, 0x20, 0x70, // 1
            0xF0, 0x10, 0xF0, 0x80, 0xF0, // 2
            0xF0, 0x10, 0xF0, 0x10, 0xF0, // 3
            0x90, 0x90, 0xF0, 0x10, 0x10, // 4
            0xF0, 0x80, 0xF0, 0x10, 0xF0, // 5
            0xF0, 0x80, 0xF0, 0x90, 0xF0, // 6
            0xF0, 0x10, 0x20, 0x40, 0x40, // 7
            0xF0, 0x90, 0xF0, 0x90, 0xF0, // 8
            0xF0, 0x90, 0xF0, 0x10, 0xF0, // 9
            0xF0, 0x90, 0xF0, 0x90, 0x90, // A
            0xE0, 0x90, 0xE0, 0x90, 0xE0, // B
            0xF0, 0x80, 0x80, 0x80, 0xF0, // C
            0xE0, 0x90, 0x90, 0x90, 0xE0, // D
            0xF0, 0x80, 0xF0, 0x80, 0xF0, // E
            0xF0, 0x80, 0xF0, 0x80, 0x80 // F
    };

    public Memory() {
        // clear display
        for (boolean[] row : gfx) {
            Arrays.fill(row, false);
        }

        Arrays.fill(memory, (byte) 0);

        // load font set
        for (int i = 0; i < 80; ++i) {
            memory[i] = (byte) chip8_fontset[i];
        }
    }

    public void loadRom(String filename) {
        try (InputStream is = new FileInputStream(filename)) {
            int data;
            for (int i = 0; (data = is.read()) != -1; ++i) {
                memory[i + 0x200] = (byte) data;
            }
        } catch (IOException e) {
            IO.println("Error: " + e);
        }
    }

    public boolean[][] getGfx() {
        return gfx;
    }

    public void clearGfx() {
        for (boolean[] col : gfx) {
            Arrays.fill(col, false);
        }
    }

    public void setPixel(int row, int col, boolean value) {
        gfx[col][row] = value;
    }

    public byte read(int address) {
        return memory[address];
    }

    public void write(int address, byte value) {
        memory[address] = value;
    }
}
