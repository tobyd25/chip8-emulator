import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class Cpu {
    // 4kb memory
    private final byte[] memory = new byte[4096];

    // general registers 8 bit + carry (VF) 8 bit
    private final byte[] V = new byte[16]; // general 8 bit registers
    private short I; // index register 16 bit
    private short pc; // program counter 16 bit

    private byte delay_timer; // 8 bit
    private byte sound_timer; // 8 bit

    // screen
    private final boolean[][] gfx = new boolean[32][64];
    private boolean drawFlag = false;

    private final short[] stack = new short[16];
    private byte sp; // stack pointer

    private boolean[] key = new boolean[16];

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

    public Cpu() {
        // initialize registers
        pc = 0x200; // program code starts at 0x200
        I = 0;
        sp = 0;

        // clear display
        for (boolean[] row : gfx) {
            Arrays.fill(row, false);
        }

        // clear stack
        Arrays.fill(stack, (short) 0);

        // clear registers v0-vf
        Arrays.fill(V, (byte) 0);

        // clear memory
        Arrays.fill(memory, (byte) 0);

        // load font set
        for (int i = 0; i < 80; ++i) {
            memory[i] = (byte) chip8_fontset[i];
        }

        // reset timers
        delay_timer = 0;
        sound_timer = 0;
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
        short opcode = (short) (memory[pc] << 8 | (memory[pc + 1] & 0xFF)); // masking to prevent 2nd byte from stealing all
                                                                      // the bits if negative
        execute(opcode);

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
                        IO.println(Utils.decToHex(pc) + ": NOP");
                        pc += 2;
                        break;
                    case 0x00E0: // 00E0: clear screen
                        for (boolean[] col : gfx) {
                            Arrays.fill(col, false);
                        }
                        IO.println(Utils.decToHex(pc) + ": CLS");
                        break;
                    case 0x00EE: // 00EE: return
                        IO.println(Utils.decToHex(pc) + ": RET");
                        sp--;
                        pc = (short) (stack[sp] + 2);
                        break;
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            case 0x1000: // 1nnn: JP nnn
                I = (short) (opcode & 0x0FFF);
                IO.println(Utils.decToHex(pc) + ": JP " + Utils.decToHex(I));
                pc = I;
                break;
            case 0x2000: // 2nnn: CALL nnn
                stack[sp] = pc;
                ++sp;
                IO.println(Utils.decToHex(pc) + ": CALL " + Utils.decToHex(opcode & 0x0FFF));
                pc = (short) (opcode & 0x0FFF);
                break;
            case 0x3000: // 3xkk - SE Vx, kk (if Vx == kk, skip next instruction
                IO.println(Utils.decToHex(pc) + ": SE V" + ((opcode & 0x0F00) >> 8) + ", " + Utils.decToHex(opcode & 0x00FF));
                if (V[(opcode & 0x0F00) >> 8] == (opcode & 0x00FF)) {
                    pc += 2;
                }
                pc += 2;
                break;
            case 0x4000: // 4xkk - SNE Vx, kk (if Vx != kk, skip next instruction
                IO.println(Utils.decToHex(pc) + ": SNE V" + ((opcode & 0x0F00) >> 8) + ", " + Utils.decToHex(opcode & 0x00FF));
                if ((V[(opcode & 0x0F00) >> 8] & 0xFF) != (opcode & 0x00FF)) {
                    pc += 2;
                }
                pc += 2;
                break;
            case 0x5000: // 5xy0 - SE Vx, Vy (if Vx == Vy, skip next instruction
                IO.println(
                        Utils.decToHex(pc) + ": SE V" + ((opcode & 0x0F00) >> 8) + ", V" + Utils.decToHex((opcode & 0x00F0) >> 4));
                if (V[(opcode & 0x0F00) >> 8] == V[(opcode & 0x00F0) >> 4]) {
                    pc += 2;
                }
                pc += 2;
                break;
            case 0x6000: // 6xkk - LD Vx, kk
                V[(opcode & 0x0F00) >> 8] = (byte) (opcode & 0x00FF);
                IO.println(
                        Utils.decToHex(pc) + ": LD V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", " + Utils.decToHex(opcode & 0x00FF));
                pc += 2;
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
                IO.println(
                        Utils.decToHex(pc) + ": ADD V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", " + Utils.decToHex(opcode & 0x00FF));
                pc += 2;
                break;
            case 0x8000:
                switch (opcode & 0x000F) {
                    case 0x0000: // 8xy0: LD Vx, Vy
                        V[(opcode & 0x0F00) >> 8] = V[(opcode & 0x00F0) >> 4];
                        IO.println(
                                Utils.decToHex(pc) + ": LD V" + ((opcode & 0x0F00) >> 8) + ", V" + ((opcode & 0x00F0) >> 4));
                        pc += 2;
                        break;
                    case 0x0001: // 8xy1: OR Vx, Vy
                        V[(opcode & 0x0F00) >> 8] |= V[(opcode & 0x00F0) >> 4];
                        IO.println(
                                Utils.decToHex(pc) + ": OR V" + ((opcode & 0x0F00) >> 8) + ", V" + ((opcode & 0x00F0) >> 4));
                        pc += 2;
                        break;
                    case 0x0002: // 8xy2: AND Vx, Vy
                        V[(opcode & 0x0F00) >> 8] &= V[(opcode & 0x00F0) >> 4];
                        IO.println(
                                Utils.decToHex(pc) + ": AND V" + ((opcode & 0x0F00) >> 8) + ", V" + ((opcode & 0x00F0) >> 4));
                        pc += 2;
                        break;
                    case 0x0003: // 8xy3: XOR Vx, Vy
                        V[(opcode & 0x0F00) >> 8] ^= V[(opcode & 0x00F0) >> 4];
                        IO.println(
                                Utils.decToHex(pc) + ": XOR V" + ((opcode & 0x0F00) >> 8) + ", V" + ((opcode & 0x00F0) >> 4));
                        pc += 2;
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

                        IO.println(Utils.decToHex(pc) + ": ADD V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", V"
                                + Utils.decToHex((opcode & 0x00F0) >> 4));
                        pc += 2;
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
                        IO.println(Utils.decToHex(pc) + ": SUB V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", V"
                                + Utils.decToHex((opcode & 0x00F0) >> 4));
                        pc += 2;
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
                        IO.println(Utils.decToHex(pc) + ": SHR V" + Utils.decToHex((opcode & 0x0F00) >> 8));
                        pc += 2;
                        break;
                    case 0x0007: // 8xy7 - SUBN Vx, Vy
                        V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x00F0) >> 4] - V[(opcode & 0x0F00) >> 8]);
                        if (V[(opcode & 0x00F0) >> 4] > V[(opcode & 0x0F00) >> 8]) {
                            V[0xF] = 1;
                        } else {
                            V[0xF] = 0;
                        }
                        IO.println(Utils.decToHex(pc) + ": SUBN V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", V"
                                + Utils.decToHex((opcode & 0x00F0) >> 4));
                        pc += 2;
                        break;
                    case 0x000E: // 8xyE - SHL Vx
                        if ((V[(opcode & 0x0F00) >> 8] & 0x0001) == 0x0001) {
                            V[0xF] = 1;
                        } else {
                            V[0xF] = 0;
                        }
                        V[(opcode & 0x0F00) >> 8] = (byte) (V[(opcode & 0x0F00) >> 8] << 1);
                        IO.println(Utils.decToHex(pc) + ": SHL V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", V"
                                + Utils.decToHex((opcode & 0x00F0) >> 4));
                        pc += 2;
                        break;
                    default:
                        IO.println("Unknown opcode: " + Utils.decToHex(opcode) + " at: " + Utils.decToHex(pc));
                        System.exit(-1);
                }
                break;
            case 0x9000: // 9xy0 - SNE Vx, Vy (if Vx != Vy, skip next instruction
                IO.println(
                        Utils.decToHex(pc) + ": SNE V" + ((opcode & 0x0F00) >> 8) + ", V" + Utils.decToHex((opcode & 0x00F0 >> 4)));
                if (V[(opcode & 0x0F00) >> 8] != (V[(opcode & 0x00F0) >> 4])) {
                    pc += 2;
                }
                pc += 2;
                break;
            case 0xA000: // Annn: Sets I to the address nnn
                // execute opcode
                I = (short) (opcode & 0x0FFF);
                IO.println(Utils.decToHex(pc) + ": LD I, " + Utils.decToHex(I));
                pc += 2;
                break;
            case 0xD000: // Dxyn: DRW Vx, Vy, n (draws n bytes from sprite located at I to coords (Vx,
                         // Vy))
                short x = (short) V[(opcode & 0x0F00) >> 8];
                short y = (short) V[(opcode & 0x00F0) >> 4];
                short n = (short) (opcode & 0x000F);
                for (int i = 0; i < n; i++) {
                    V[0xF] = 0;
                    for (int j = 0; j < 8; j++) {
                        if (gfx[y + i][x + j] && ((0b10000000 >> j) & memory[I + i]) == (0b10000000 >> j)) {
                            V[0xF] = 1;
                            gfx[y + i][x + j] = false;
                        } else if (((0b10000000 >> j) & memory[I + i]) == (0b10000000 >> j)) {
                            gfx[y + i][x + j] = true;
                        }
                    }
                }
                IO.println(Utils.decToHex(pc) + ": DRW V" + ((opcode & 0x0F00) >> 8) + ", V" + ((opcode & 0x00F0) >> 4) + ", "
                        + n);
                drawFlag = true;
                pc += 2;
                break;
            case 0xF000:
                switch (opcode & 0x00FF) {
                    case 0x001E: // Fx1E: ADD I, Vx
                        I += V[(opcode & 0x0F00) >> 8];
                        IO.println(Utils.decToHex(pc) + ": ADD I, V" + Utils.decToHex((opcode & 0x0F00) >> 8));
                        pc += 2;
                        break;
                    case 0x0033: // Fx33: LD B, Vx
                        memory[I] = (byte) ((V[(opcode & 0x0F00) >> 8] & 0xFF) / 100);
                        memory[I + 1] = (byte) (((V[(opcode & 0x0F00) >> 8] & 0xFF) / 10) % 10);
                        memory[I + 2] = (byte) ((V[(opcode & 0x0F00) >> 8] & 0xFF) % 10);
                        IO.println(Utils.decToHex(pc) + ": LD B, V" + Utils.decToHex((opcode & 0x0F00) >> 8));
                        pc += 2;
                        break;
                    case 0x0055: // Fx55: LD [I], Vx
                        for (int i = 0; i <= (opcode & 0x0F00) >> 8; i++) {
                            memory[I + i] = V[i];
                        }
                        IO.println(Utils.decToHex(pc) + ": LD [I], V" + Utils.decToHex((opcode & 0x0F00) >> 8));
                        pc += 2;
                        break;
                    case 0x0065: // Fx65: LD Vx, [I]
                        // reads memory from V0-Vx into memory starting at I
                        for (int i = 0; i <= (opcode & 0x0F00) >> 8; i++) {
                            V[i] = memory[I + i];
                        }
                        IO.println(Utils.decToHex(pc) + ": LD V" + Utils.decToHex((opcode & 0x0F00) >> 8) + ", [I]");
                        pc += 2;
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
