/*
    Copyright (c) 2026 tobyd25

    This Source Code Form is subject to the terms of the Mozilla Public
    License, v. 2.0. If a copy of the MPL was not distributed with this
    file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

import java.awt.event.KeyListener;
import java.util.Arrays;
import java.awt.event.KeyEvent;

public class InputHandler implements KeyListener {
    public static boolean[] key = new boolean[16];

    public InputHandler() {
        Arrays.fill(key, false);
    }

    public boolean[] getKeys() {
        return key;
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_1 -> key[0] = true;
            case KeyEvent.VK_2 -> key[1] = true;
            case KeyEvent.VK_3 -> key[2] = true;
            case KeyEvent.VK_4 -> key[3] = true;
            case KeyEvent.VK_Q -> key[4] = true;
            case KeyEvent.VK_W -> key[5] = true;
            case KeyEvent.VK_E -> key[6] = true;
            case KeyEvent.VK_R -> key[7] = true;
            case KeyEvent.VK_A -> key[8] = true;
            case KeyEvent.VK_S -> key[9] = true;
            case KeyEvent.VK_D -> key[10] = true;
            case KeyEvent.VK_F -> key[11] = true;
            case KeyEvent.VK_Z -> key[12] = true;
            case KeyEvent.VK_X -> key[13] = true;
            case KeyEvent.VK_C -> key[14] = true;
            case KeyEvent.VK_V -> key[15] = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_1 -> key[0] = false;
            case KeyEvent.VK_2 -> key[1] = false;
            case KeyEvent.VK_3 -> key[2] = false;
            case KeyEvent.VK_4 -> key[3] = false;
            case KeyEvent.VK_Q -> key[4] = false;
            case KeyEvent.VK_W -> key[5] = false;
            case KeyEvent.VK_E -> key[6] = false;
            case KeyEvent.VK_R -> key[7] = false;
            case KeyEvent.VK_A -> key[8] = false;
            case KeyEvent.VK_S -> key[9] = false;
            case KeyEvent.VK_D -> key[10] = false;
            case KeyEvent.VK_F -> key[11] = false;
            case KeyEvent.VK_Z -> key[12] = false;
            case KeyEvent.VK_X -> key[13] = false;
            case KeyEvent.VK_C -> key[14] = false;
            case KeyEvent.VK_V -> key[15] = false;
        }
    }
}
