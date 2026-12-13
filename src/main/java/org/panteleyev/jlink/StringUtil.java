// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

final class StringUtil {
    private StringUtil() {
    }

    static boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }

    static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
