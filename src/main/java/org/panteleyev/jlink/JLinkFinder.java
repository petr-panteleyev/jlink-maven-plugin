// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.toolchain.Toolchain;
import org.apache.maven.toolchain.ToolchainManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Optional;

class JLinkFinder {
    private static final Logger logger = LoggerFactory.getLogger(JLinkFinder.class);

    private final ToolchainManager toolchainManager;
    private final MavenSession session;
    private final FileSystemAdapter fileSystemAdapter;

    JLinkFinder(ToolchainManager toolchainManager, MavenSession session, FileSystemAdapter fileSystemAdapter) {
        this.toolchainManager = toolchainManager;
        this.session = session;
        this.fileSystemAdapter = fileSystemAdapter;
    }

    public String find() throws MojoExecutionException {
        Toolchain tc = toolchainManager.getToolchainFromBuildContext(Constants.TOOLCHAIN, session);
        if (tc != null) {
            logger.info("Toolchain in jlink-maven-plugin: {}", tc);
        }

        String executable = getJLinkExecutable(tc)
                .orElseThrow(() -> new MojoExecutionException("Failed to find " + Constants.EXECUTABLE));
        logger.info("Using: {}", executable);
        return executable;
    }

    private Optional<String> getJLinkExecutable(Toolchain tc) {
        Optional<String> executable = getJLinkFromToolchain(tc);
        return executable.isPresent() ?
                executable : getJLinkFromJdkHome(getJavaHome());
    }

    private Optional<String> getJLinkFromToolchain(Toolchain tc) {
        if (tc == null) return Optional.empty();

        String executable = tc.findTool(Constants.EXECUTABLE);
        if (executable == null) {
            logger.warn(Constants.EXECUTABLE + " is not part of configured toolchain");
        }

        return Optional.ofNullable(executable);
    }

    private Optional<String> getJLinkFromJdkHome(String jdkHome) {
        if (jdkHome == null || jdkHome.isEmpty()) return Optional.empty();

        logger.debug("Looking for {} in {}", Constants.EXECUTABLE, jdkHome);

        StringBuilder executableBuilder = new StringBuilder(jdkHome)
                .append(fileSystemAdapter.fileSeparator())
                .append("bin")
                .append(fileSystemAdapter.fileSeparator())
                .append(Constants.EXECUTABLE);

        if (OsType.get(session) == OsType.WINDOWS) {
            executableBuilder.append(".exe");
        }

        String executable = executableBuilder.toString();
        if (fileSystemAdapter.exists(new File(executable))) {
            return Optional.of(executable);
        } else {
            logger.warn("File {} does not exist", executable);
            return Optional.empty();
        }
    }

    private String getJavaHome() {
        return session.getSystemProperties().getProperty("java.home");
    }
}
