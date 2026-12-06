/*
    Copyright (c) 2026 tobyd25

    This Source Code Form is subject to the terms of the Mozilla Public
    License, v. 2.0. If a copy of the MPL was not distributed with this
    file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

import java.util.Arrays;
import java.util.Random;

public class Cpu {
    // general registers 8 bit + carry (VF) 8 bit
    private final byte[] V = new byte[16]; // general 8 bit registers
    private short I; // index register 16 bit
    private short pc; // program counter 16 bit

    private Memory memory;

    private byte delay_timer; // 8 bit
    private byte sound_timer; // 8 bit

    private boolean drawFlag = false;

    private final short[] stack = new short[16];
    private byte sp; // stack pointer

    private boolean[] key = new boolean[16];

    private Random random;

    public Cpu(Memory memory) {
        random = new Random();

        // initialize registers
        pc = 0x200; // program code starts at 0x200
        I = 0;
        sp = 0;

        this.memory = memory;

        // clear stack
        Arrays.fill(stack, (short) 0);

        // clear registers v0-vf
        Arrays.fill(V, (byte) 0);

        // reset timers
        delay_timer = 0;
        sound_timer = 0;
    }

    public boolean getDrawFlag() {
        return drawFlag;
    }

    public void clearDrawFlag() {
        drawFlag = false;
    }

    public void setKeys(boolean[] keys) {
        this.key = keys;
    }

    public void cycle() {
        // fetch opcode
        short opcode = (short) (memory.read(pc) << 8 | (memory.read(pc + 1) & 0xFF));   // masking to prevent 2nd byte from stealing all
                                                                                        // the bits if negative
        System.out.printf("PC: 0x%03X | Opcode: 0x%04X%n", pc, opcode);
        execute(opcode);
        pc += 2;

        // update timers
        if (delay_timer > 0)
            delay_timer--;
        if (sound_timer > 0) {
            if (sound_timer == 1) {
                IO.println("BEEP!"); // play sound
                sound_timer--;
            }
        }
    }

    private void execute(short opcode) {
        switch (opcode & 0xF000) {
            case 0x0000:
                switch (opcode & 0x00FF) {
                    case 0x0000: // 0000: NOP
                        break;
                    case 0x00E0: // 00E0: clear screen
                        memory.clearGfx();
                        break;
                    case 0x00EE: // 00EE: return
                        sp--;
                        pc = (short) (stack[sp]);
                        break;
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            case 0x1000: // 1nnn: JP nnn
                pc = (short) ((opcode & 0x0FFF) - 2);
                break;
            case 0x2000: // 2nnn: CALL nnn
                stack[sp] = pc;
                ++sp;
                pc = (short) ((opcode & 0x0FFF) - 2);
                break;
            case 0x3000: // 3xkk - SE Vx, kk (if Vx == kk, skip next instruction
                if (V[(opcode & 0x0F00) >> 8] == (opcode & 0x00FF)) {
                    pc += 2;
                }
                break;
            case 0x4000: // 4xkk - SNE Vx, kk (if Vx != kk, skip next instruction
                if ((V[(opcode & 0x0F00) >> 8] & 0xFF) != (opcode & 0x00FF)) {
                    pc += 2;
                }
                break;
            case 0x5000: // 5xy0 - SE Vx, Vy (if Vx == Vy, skip next instruction
                if (V[(opcode & 0x0F00) >> 8] == V[(opcode & 0x00F0) >> 4]) {
                    pc += 2;
                }
                break;
            case 0x6000: // 6xkk - LD Vx, kk
                V[(opcode & 0x0F00) >> 8] = (byte) (opcode & 0x00FF);
                break;
            case 0x7000: // 7xkk - ADD Vx, kk
                if ((opcode & 0x00FF) > (0xFF - V[(opcode & 0x0F00) >> 8])) { // if kk > 255 - Vx
                    V[0xF] = 1; // carry
                    V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x0F00) >> 8] + (opcode & 0x00FF) - 256);
                } else {
                    V[0xF] = 0;
                    // Vx += Vy
                    V[(opcode & 0x0F00) >> 8] += (byte) (opcode & 0x00FF);
                }
                break;
            case 0x8000:
                switch (opcode & 0x000F) {
                    case 0x0000: // 8xy0: LD Vx, Vy
                        V[(opcode & 0x0F00) >> 8] = V[(opcode & 0x00F0) >> 4];
                        break;
                    case 0x0001: // 8xy1: OR Vx, Vy
                        V[(opcode & 0x0F00) >> 8] |= V[(opcode & 0x00F0) >> 4];
                        break;
                    case 0x0002: // 8xy2: AND Vx, Vy
                        V[(opcode & 0x0F00) >> 8] &= V[(opcode & 0x00F0) >> 4];
                        break;
                    case 0x0003: // 8xy3: XOR Vx, Vy
                        V[(opcode & 0x0F00) >> 8] ^= V[(opcode & 0x00F0) >> 4];
                        break;
                    case 0x0004: // 8xy4: ADD Vx, Vy
                        if (V[(opcode & 0x00F0) >> 4] > (0xFF - (V[(opcode & 0x0F00) >> 8]) & 0xFF)) { // if y > 255 - x
                            V[0xF] = 1; // carry
                            V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x0F00) >> 8] + V[(opcode & 0x00F0) >> 4]
                                    - 256);
                        } else {
                            V[0xF] = 0;
                            // Vx += Vy
                            V[(opcode & 0x0F00) >> 8] += V[(opcode & 0x00F0) >> 4];
                        }
                        break;
                    case 0x0005: // 8xy5: SUB Vx, Vy
                        if ((V[((opcode & 0x0F00) >> 8)] & 0xFF) >= (V[((opcode & 0x00F0) >> 4)] & 0xFF)) {
                            V[0xF] = 1;

                            // Vx -= Vy
                            V[(opcode & 0x0F00) >> 8] -= (byte) (V[(opcode & 0x00F0) >> 4] & 0xFF);
                        } else {
                            V[0xF] = 0;

                            V[(opcode & 0x0F00) >> 8] = (byte) (0x100
                                    - (V[(opcode & 0x00F0) >> 4] - V[(opcode & 0x0F00) >> 8]));
                        }
                        break;
                    case 0x0006: // 8xy6 - SHR Vx
                        // If the least-significant bit of Vx is 1, then VF is set to 1, otherwise 0.
                        // Then Vx is divided by 2.
                        if ((V[(opcode & 0x0F00) >> 8] & 0x0001) == 0x0001) {
                            V[0xF] = 1;
                        } else {
                            V[0xF] = 0;
                        }
                        V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x0F00) >> 8] >>> 1);
                        break;
                    case 0x0007: // 8xy7 - SUBN Vx, Vy
                        V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x00F0) >> 4] - V[(opcode & 0x0F00) >> 8]);
                        if (V[(opcode & 0x00F0) >> 4] > V[(opcode & 0x0F00) >> 8]) {
                            V[0xF] = 1;
                        } else {
                            V[0xF] = 0;
                        }
                        break;
                    case 0x000E: // 8xyE - SHL Vx
                        if ((V[(opcode & 0x0F00) >> 8] & 0x0001) == 0x0001) {
                            V[0xF] = 1;
                        } else {
                            V[0xF] = 0;
                        }
                        V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x0F00) >> 8] << 1);
                        break;
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            case 0x9000: // 9xy0 - SNE Vx, Vy (if Vx != Vy, skip next instruction)
                if (V[(opcode & 0x0F00) >> 8] != (V[(opcode & 0x00F0) >> 4])) {
                    pc += 2;
                }
                break;
            case 0xA000: // Annn: Sets I to the address nnn
                I = (short) (opcode & 0x0FFF);
                break;
            case 0xB000: { // Bnnn: Jump to location nnn + V0.
                int n = opcode & 0x0FFF;
                pc = (short) (n + V[0]);
                break;
            }
            case 0xC000: { // Cxkk: RND Vx, byte
                int x = (opcode & 0x0F00) >> 8;
                int k = opcode & 0x00FF;
                int rand = random.nextInt(0, 255);
                V[x] = (byte) (k & rand);
                break;
            }
            case 0xD000: { // Dxyn: DRW Vx, Vy, n (draws n bytes from sprite located at I to coords (Vx,
                         // Vy))
                short x = (short) V[(opcode & 0x0F00) >> 8];
                short y = (short) V[(opcode & 0x00F0) >> 4];
                short n = (short) (opcode & 0x000F);
                for (int i = 0; i < n; i++) {
                    V[0xF] = 0;
                    for (int j = 0; j < 8; j++) {
                        if (y + i < 32 && x + j < 64) {
                            if (memory.getGfx()[y + i][x + j] && ((0b10000000 >> j) & memory.read(I + i)) == (0b10000000 >> j)) {
                                V[0xF] = 1;
                                memory.setPixel(x + j, y + i, false);
                            } else if (((0b10000000 >> j) & memory.read(I + i)) == (0b10000000 >> j)) {
                                memory.setPixel(x + j, y + i, true);
                            }
                        }
                    }
                }
                drawFlag = true;
                break;
            }
            case 0xE000: 
                switch (opcode & 0x00FF) {
                    case 0x009E: { // Ex9E: SKP Vx
                        int x = (opcode & 0x0F00) >> 8;
                        if (key[V[x]])
                            pc += 2;
                        break;
                    }
                    case 0x00A1: { // ExA1: SKNP Vx
                        int x = (opcode & 0x0F00) >> 8;
                        if (!key[V[x]])
                            pc += 2;
                        break;
                    }
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            case 0xF000:
                switch (opcode & 0x00FF) {
                    case 0x0007: // Fx07: LD Vx, DT
                        V[(opcode & 0x0F00) >> 8] = delay_timer;
                        break;
                    case 0x000A: { //Fx0A: LD Vx, K
                        int x = (opcode & 0x0F00) >> 8;
                        for (int i = 0; i < key.length; i++) {
                            if (key[i]) {
                                V[x] = (byte) i;
                                break;
                            }
                        }
                        break;
                    }
                    case 0x0015: // Fx15: LD DT, Vx
                        delay_timer = V[(opcode & 0x0F00) >> 8];
                        break;
                    case 0x0018: // Fx18: LD ST, Vx
                        sound_timer = V[(opcode & 0x0F00) >> 8];
                        break;
                    case 0x001E: // Fx1E: ADD I, Vx
                        I += V[(opcode & 0x0F00) >> 8];
                        break;
                    case 0x0029: // Fx29: LD F, Vx
                        int Vx = V[(opcode & 0x0F00) >> 8];
                        I = (short) (Vx * 5);
                        break;
                    case 0x0033: // Fx33: LD B, Vx
                        memory.write(I, (byte) ((V[(opcode & 0x0F00) >> 8] & 0xFF) / 100));
                        memory.write(I + 1, (byte) (((V[(opcode & 0x0F00) >> 8] & 0xFF) / 10) % 10));
                        memory.write(I + 2, (byte) ((V[(opcode & 0x0F00) >> 8] & 0xFF) % 10));
                        break;
                    case 0x0055: // Fx55: LD [I], Vx
                        for (int i = 0; i <= (opcode & 0x0F00) >> 8; i++) {
                            memory.write(I + i, V[i]);
                        }
                        break;
                    case 0x0065: // Fx65: LD Vx, [I]
                        // reads memory from V0-Vx into memory starting at I
                        for (int i = 0; i <= (opcode & 0x0F00) >> 8; i++) {
                            V[i] = memory.read(I + i);
                        }
                        break;
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            default:
                IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                System.exit(-1);
                break;
        }
    }
}
