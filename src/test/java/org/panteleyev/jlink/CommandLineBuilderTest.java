// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.panteleyev.jlink.CommandLineParameter.ADD_MODULES;
import static org.panteleyev.jlink.CommandLineParameter.BIND_SERVICES;
import static org.panteleyev.jlink.CommandLineParameter.ENDIAN;
import static org.panteleyev.jlink.CommandLineParameter.OUTPUT;

@ExtendWith(MockitoExtension.class)
public class CommandLineBuilderTest {
    @Mock
    private FileSystemAdapter fileSystemAdapter;

    @BeforeEach
    public void beforeEach() {
        lenient().when(fileSystemAdapter.fileSeparator()).thenReturn("/");
        lenient().when(fileSystemAdapter.pathSeparator()).thenReturn(":");
    }

    private static List<Arguments> testAddStringArguments() {
        return Arrays.asList(
                argumentSet("null", ENDIAN, null, emptyList()),
                argumentSet("empty", ENDIAN, "", emptyList()),
                argumentSet("not empty", ENDIAN, "test", Arrays.asList("--endian", "test")),
                argumentSet("trim", ENDIAN, " test  ", Arrays.asList("--endian", "test"))
        );
    }

    @ParameterizedTest
    @MethodSource("testAddStringArguments")
    void testAddString(CommandLineParameter name, String value, List<String> expected) {
        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        assertDoesNotThrow(() -> {
            builder.addString(name, value);
        });
        assertArguments(builder, expected);
    }

    private static List<Arguments> testAddBooleanArguments() {
        return Arrays.asList(
                argumentSet("true", BIND_SERVICES, true, Collections.singletonList("--bind-services")),
                argumentSet("false", BIND_SERVICES, false, emptyList())
        );
    }

    @ParameterizedTest
    @MethodSource("testAddBooleanArguments")
    void testAddBoolean(CommandLineParameter name, boolean value, List<String> expected) {
        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        builder.addBoolean(name, value);
        assertArguments(builder, expected);
    }

    private static List<Arguments> testAddFileArguments() {
        return Arrays.asList(
                argumentSet("null, not mandatory, don't check",
                        OUTPUT, null, false, false, false, Collections.emptyList()),
                argumentSet("not null, mandatory, don't check",
                        OUTPUT, "/path/file", false, true, false,
                        Arrays.asList("--output", "/path/file")),
                argumentSet("not null, mandatory, check",
                        OUTPUT, "/path/file", true, true, true,
                        Arrays.asList("--output", "/path/file"))
        );
    }

    @ParameterizedTest
    @MethodSource("testAddFileArguments")
    void testAddFile(CommandLineParameter parameter, File value, boolean checkExistence, boolean mandatory,
            boolean fileExists, List<String> expected)
    {
        lenient().when(fileSystemAdapter.exists(any())).thenReturn(fileExists);

        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        assertDoesNotThrow(() -> {
            builder.addFile(parameter, value, checkExistence, mandatory);
        });
        assertArguments(builder, expected);
    }

    private static List<Arguments> testAddFileExceptionArguments() {
        return Arrays.asList(
                argumentSet("Mandatory, null", OUTPUT, null, false, true,
                        "Mandatory parameter \"--output\" cannot be null or empty"),
                argumentSet("Does not exist", OUTPUT, "/path/file", true, true,
                        "File or directory /path/file does not exist")
        );
    }

    @ParameterizedTest
    @MethodSource("testAddFileExceptionArguments")
    void testAddFileException(CommandLineParameter parameter, File value, boolean checkExistence, boolean mandatory,
            String expectedMessage)
    {
        lenient().when(fileSystemAdapter.exists(any())).thenReturn(false);

        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        Exception exception = assertThrows(MojoFailureException.class, () -> {
            builder.addFile(parameter, value, checkExistence, mandatory);
        });
        assertThat(exception.getMessage()).isEqualTo(expectedMessage);
    }

    private static List<Arguments> testJoinedListArguments() {
        return Arrays.asList(
                argumentSet("null list", ADD_MODULES, null, "", emptyList()),
                argumentSet("empty list", ADD_MODULES, emptyList(), "", emptyList()),
                argumentSet("List of null or blank values", ADD_MODULES, Arrays.asList(null, "", "  "), "",
                        emptyList()),
                argumentSet("Proper list", ADD_MODULES, Arrays.asList("test1", " test2 ", " "), ";",
                        Arrays.asList("--add-modules", "test1;test2"))
        );
    }

    @ParameterizedTest
    @MethodSource("testJoinedListArguments")
    void testJoinedList(CommandLineParameter parameter, List<String> values, String delimiter, List<String> expected) {
        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        builder.addJoinedList(parameter, values, delimiter);
        assertArguments(builder, expected);
    }

    private static List<Arguments> testAddModulePathsArguments() {
        return Arrays.asList(
                argumentSet("null list", null, Collections.emptyList()),
                argumentSet("Empty list", Collections.emptyList(), Collections.emptyList()),
                argumentSet("Proper list",
                        Arrays.asList(new File("/opt/path1"), null, new File("/opt/path2")),
                        Arrays.asList("--module-path", "/opt/path1:/opt/path2"))
        );
    }

    @ParameterizedTest
    @MethodSource("testAddModulePathsArguments")
    void testAddModulePaths(List<File> modulePaths, List<String> expected) {
        CommandLineBuilder builder = new CommandLineBuilder(fileSystemAdapter);
        builder.addModulePaths(modulePaths);
        assertArguments(builder, expected);
    }

    private static void assertArguments(CommandLineBuilder builder, List<String> expected) {
        assertThat(builder.commandLine().getArguments()).containsExactlyElementsOf(expected);
    }
}
