// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import java.io.File;

class FileSystemAdapter {
    public String fileSeparator() {
        return File.separator;
    }

    public String pathSeparator() {
        return File.pathSeparator;
    }

    public boolean exists(File file) {
        return file.exists();
    }
}
