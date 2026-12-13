// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.toolchain.Toolchain;
import org.apache.maven.toolchain.ToolchainManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JLinkFinderTest {
    private static final String JLINK_TOOLCHAIN_PATH = "/opt/jdk/bin/jlink";
    private static final String JAVA_HOME = "/opt/java/home";
    private static final String JLINK_HOME_PATH = JAVA_HOME + "/bin/jlink";

    @Mock
    private ToolchainManager toolchainManager;

    @Mock
    private Toolchain toolchain;

    @Mock
    private MavenSession session;

    @Mock
    private FileSystemAdapter fileSystemAdapter;

    private static List<Arguments> testFindArguments() {
        return Arrays.asList(
                argumentSet("Toolchain configured, has jlink", true, JLINK_TOOLCHAIN_PATH, false,
                        JLINK_TOOLCHAIN_PATH),
                argumentSet("Toolchain configured, no jlink", true, null, false,
                        JLINK_HOME_PATH),
                argumentSet("Toolchain not configured", false, null, false,
                        JLINK_HOME_PATH),
                argumentSet("Toolchain not configured, Windows", false, null, true,
                        JLINK_HOME_PATH + ".exe")
        );
    }

    @ParameterizedTest
    @MethodSource("testFindArguments")
    public void testFind(boolean toolchainConfigured, String tcJpackage, boolean isWindows, String expected) {
        lenient().when(toolchain.findTool(Constants.EXECUTABLE)).thenReturn(tcJpackage);

        Properties systemProperties = new Properties();
        systemProperties.put("java.home", JAVA_HOME);
        if (isWindows) {
            systemProperties.put(OsType.OS_NAME_PROPERTY, "windows");
        }
        lenient().when(session.getSystemProperties()).thenReturn(systemProperties);

        lenient().when(fileSystemAdapter.fileSeparator()).thenReturn("/");
        lenient().when(fileSystemAdapter.exists(any())).thenReturn(true);

        if (toolchainConfigured) {
            when(toolchainManager.getToolchainFromBuildContext(eq("jdk"), any())).thenReturn(toolchain);
        } else {
            when(toolchainManager.getToolchainFromBuildContext(eq("jdk"), any())).thenReturn(null);
        }

        JLinkFinder finder = new JLinkFinder(toolchainManager, session, fileSystemAdapter);
        String actual = assertDoesNotThrow(finder::find);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testJPackageNotFound() {
        when(toolchainManager.getToolchainFromBuildContext(eq("jdk"), any())).thenReturn(null);
        when(session.getSystemProperties()).thenReturn(new Properties());

        JLinkFinder finder = new JLinkFinder(toolchainManager, session, fileSystemAdapter);
        Exception exception = assertThrows(MojoExecutionException.class, finder::find);
        assertThat(exception.getMessage()).isEqualTo("Failed to find jlink");
    }
}
