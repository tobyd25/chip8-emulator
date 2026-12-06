/*
    Copyright (c) 2026 tobyd25

    This Source Code Form is subject to the terms of the Mozilla Public
    License, v. 2.0. If a copy of the MPL was not distributed with this
    file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

public final class Utils {
    private Utils() {}

    // 16 bit max
    public static String decToHex(int n) {
        StringBuilder res = new StringBuilder();
        char num = (char) n;
        while (num > 0) {
            int r = num % 16;

            if (r < 10)
                res.append(r);
            if (r == 10)
                res.append("A");
            if (r == 11)
                res.append("B");
            if (r == 12)
                res.append("C");
            if (r == 13)
                res.append("D");
            if (r == 14)
                res.append("E");
            if (r == 15)
                res.append("F");
            num /= 16;
        }
        if (res.isEmpty())
            res.append("0");
        res.reverse();
        return res.toString();
    }
}
