// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.shared.utils.cli.Commandline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.panteleyev.jlink.CommandLineParameter.LAUNCHER;
import static org.panteleyev.jlink.CommandLineParameter.MODULE_PATH;
import static org.panteleyev.jlink.StringUtil.isEmpty;

final class CommandLineBuilder {
    private static final Logger logger = LoggerFactory.getLogger(CommandLineBuilder.class);

    private final Commandline commandLine = new Commandline();

    private final FileSystemAdapter fileSystemAdapter;

    public CommandLineBuilder(FileSystemAdapter fileSystemAdapter) {
        this.fileSystemAdapter = fileSystemAdapter;
    }

    public Commandline commandLine() {
        return commandLine;
    }

    /**
     * Appends parameter with string value. Skips {@code null} or empty values.
     *
     * @param parameter parameter name
     * @param value     parameter value
     * @return this
     */
    public CommandLineBuilder addString(CommandLineParameter parameter, String value) {
        if (isEmpty(value)) return this;

        logger.info("  {} {}", parameter.getName(), value);
        commandLine.createArg().setValue(parameter.getName());
        commandLine.createArg().setValue(value.trim());
        return this;
    }

    /**
     * Adds parameter if boolean value if {@code true}.
     *
     * @param parameter parameter name
     * @param value     defines if parameter is added
     * @return this
     */
    public CommandLineBuilder addBoolean(CommandLineParameter parameter, boolean value) {
        if (!value) return this;

        logger.info("  {}", parameter.getName());
        commandLine.createArg().setValue(parameter.getName());
        return this;
    }

    private void addString(String name, String value) {
        if (isEmpty(value)) return;

        logger.info("  {} {}", name, value);
        commandLine.createArg().setValue(name);
        commandLine.createArg().setValue(value.trim());
    }

    public CommandLineBuilder addFile(CommandLineParameter parameter, File value,
            boolean checkExistence, boolean mandatory) throws MojoFailureException
    {
        if (value == null) {
            if (mandatory) {
                throw new MojoFailureException(
                        "Mandatory parameter \"" + parameter.getName() + "\" cannot be null or empty");
            } else {
                return this;
            }
        }

        String path = value.getAbsolutePath();

        if (checkExistence && !fileSystemAdapter.exists(value)) {
            throw new MojoFailureException("File or directory " + path + " does not exist");
        }

        addString(parameter.getName(), path);
        return this;
    }

    public CommandLineBuilder addJoinedList(CommandLineParameter parameter, List<String> values, String delimiter) {
        if (values == null || values.isEmpty()) return this;

        String value = values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(delimiter))
                .trim();

        addString(parameter, value);
        return this;
    }

    public CommandLineBuilder addModulePaths(List<File> modulePaths) {
        if (modulePaths == null || modulePaths.isEmpty()) return this;

        List<String> pathStrings = modulePaths.stream()
                .filter(Objects::nonNull)
                .map(File::getAbsolutePath)
                .collect(Collectors.toList());

        addJoinedList(MODULE_PATH, pathStrings, fileSystemAdapter.pathSeparator());
        return this;
    }

    public void addLaunchers(List<Launcher> launchers) throws MojoFailureException {
        if (launchers == null || launchers.isEmpty()) return;
        for (Launcher launcher : launchers) {
            if (launcher == null) continue;
            launcher.validate();
            addString(LAUNCHER, launcher.toString());
        }
    }
}
