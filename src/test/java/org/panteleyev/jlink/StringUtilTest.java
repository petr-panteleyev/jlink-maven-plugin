// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.jlink;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

public class StringUtilTest {
    private static List<Arguments> testEmptyNotEmptyArguments() {
        return Arrays.asList(
                argumentSet("null", null, true),
                argumentSet("Empty string", "", true),
                argumentSet("Blank string", "     ", true),
                argumentSet("Not blank", "123", false)
        );
    }

    @ParameterizedTest
    @MethodSource("testEmptyNotEmptyArguments")
    public void testEmptyNotEmpty(String value, boolean expectedIsEmpty) {
        boolean empty = StringUtil.isEmpty(value);
        boolean notEmpty = StringUtil.isNotEmpty(value);

        assertThat(empty).isEqualTo(expectedIsEmpty);
        assertThat(notEmpty).isNotEqualTo(expectedIsEmpty);
    }
}
