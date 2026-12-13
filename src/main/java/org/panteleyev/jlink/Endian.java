// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

public enum Endian {
    LITTLE,
    BIG;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
