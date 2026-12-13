# JLink Maven Plugin

[![License](badges/license-mit.svg)](LICENSE)
![JDK](badges/java-8.svg)

Maven plugin for [jlink](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jlink.html).

Unlike [maven-jlink-plugin](https://maven.apache.org/plugins/maven-jlink-plugin/) this plugin does not automatically
add project dependencies to the module paths.

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jlink-maven-plugin</artifactId>
    <version>1.4.0</version>
</plugin>
```

[Plugin Documentation](https://www.panteleyev.org/javadoc/jlink-maven-plugin/)

## Getting Started

The plugin's main goal is `jlink:jlink`, which is not bound by default to any build phase.

A simple configuration looks like this:

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jlink-maven-plugin</artifactId>

    <configuration>
        <output>${project.build.directory}/jlink</output>
        <modulePaths>
            <modulePath>${project.build.directory}/mods</modulePath>
        </modulePaths>
        <addModules>
            <addModule>ALL-MODULE-PATH</addModule>
        </addModules>
        <noHeaderFiles>true</noHeaderFiles>
        <noManPages>true</noManPages>
        <stripDebug>true</stripDebug>
    </configuration>
</plugin>
```

### Dependencies

The plugin assumes that all dependencies are collected in one or more directories.

This [example](src/site/markdown/examples/dependencies.md) shows how to use `maven-jar-plugin` and
`maven-dependency-plugin`.

If there are additional jmods that should be used, like JavaFX, they should be added to the `<modulePaths>`
configuration:

```xml
<modulePaths>
    <modulePath>${project.build.directory}/jmods</modulePath>
    <modulePath>${env.JAVAFX_JMODS}</modulePath>
</modulePaths>
```
