// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.apache.maven.execution.MavenSession;

import java.util.Arrays;

public enum OsType {
    WINDOWS("win"),
    LINUX("linux"),
    MAC("mac");

    public static final String OS_NAME_PROPERTY = "os.name";

    private final String pattern;

    OsType(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Returns operating system type based on session system properties. By default assumes Linux.
     *
     * @param session maven session
     * @return OS type
     */
    public static OsType get(MavenSession session) {
        String name = session.getSystemProperties().getProperty(OS_NAME_PROPERTY, "").toLowerCase();
        return Arrays.stream(values())
                .filter(v -> name.contains(v.pattern))
                .findFirst()
                .orElse(LINUX);
    }
}
