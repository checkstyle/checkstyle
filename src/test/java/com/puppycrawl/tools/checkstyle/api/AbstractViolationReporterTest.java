///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.api;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.util.SortedSet;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

/**
 * Tests to ensure that default message bundle is determined correctly.
 *
 */
public class AbstractViolationReporterTest {

    private final AbstractCheck emptyCheck = new EmptyCheck();

    protected static DefaultConfiguration createModuleConfig(Class<?> clazz) {
        return new DefaultConfiguration(clazz.getName());
    }

    /**
     * Verifies the message bundle name for a class in a package. A verify method is not used, as
     * the reporter is configured and called directly instead of running a check over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetMessageBundleWithPackage() throws Exception {
        assertWithMessage("violation bundle differs from expected")
                .that(TestUtil.invokeStaticMethod(AbstractViolationReporter.class,
                        "getMessageBundle", String.class,
                        "com.mycompany.checks.MyCoolCheck"))
                .isEqualTo("com.mycompany.checks.messages");
    }

    /**
     * Verifies the message bundle name for a class without a package. A verify method is not used,
     * as the reporter is configured and called directly instead of running a check over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetMessageBundleWithoutPackage() throws Exception {
        assertWithMessage("violation bundle differs from expected")
                .that(TestUtil.invokeStaticMethod(AbstractViolationReporter.class,
                        "getMessageBundle", String.class, "MyCoolCheck"))
                .isEqualTo("messages");
    }

    /**
     * Verifies that a custom id is used in the violation. A verify method is not used, as the
     * reporter is configured and called directly instead of running a check over a file.
     */
    @Test
    public void testCustomId() {
        emptyCheck.setId("MyId");
        assertWithMessage("Id differs from expected")
                .that(emptyCheck.getId())
                .isEqualTo("MyId");
    }

    /**
     * Verifies that the severity of the reporter is used in the violation. A verify method is not
     * used, as the reporter is configured and called directly instead of running a check over a
     * file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testSeverity() throws Exception {
        final DefaultConfiguration config = createModuleConfig(emptyCheck.getClass());
        config.addMessage("severity", "error");
        emptyCheck.configure(config);

        assertWithMessage("Invalid severity level")
                .that(emptyCheck.getSeverityLevel())
                .isEqualTo(SeverityLevel.ERROR);
        assertWithMessage("Invalid severity")
                .that(emptyCheck.getSeverity())
                .isEqualTo("error");
    }

    /**
     * Verifies that a custom message replaces the default one. A verify method is not used, as the
     * reporter is configured and called directly instead of running a check over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomMessage() throws Exception {
        final DefaultConfiguration config = createModuleConfig(emptyCheck.getClass());
        config.addMessage("msgKey", "This is a custom violation.");
        emptyCheck.configure(config);

        emptyCheck.log(1, "msgKey");

        final SortedSet<Violation> violations = emptyCheck.getViolations();

        assertWithMessage("Amount of messages differs from expected")
                .that(violations)
                .hasSize(1);
        assertWithMessage("violation differs from expected")
                .that(violations.getFirst().getViolation())
                .isEqualTo("This is a custom violation.");
    }

    /**
     * Verifies that a custom message gets its parameters. A verify method is not used, as the
     * reporter is configured and called directly instead of running a check over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomMessageWithParameters() throws Exception {
        final DefaultConfiguration config = createModuleConfig(emptyCheck.getClass());
        config.addMessage("msgKey", "This is a custom violation with {0}.");
        emptyCheck.configure(config);

        emptyCheck.log(1, "msgKey", "TestParam");
        final SortedSet<Violation> violations = emptyCheck.getViolations();

        assertWithMessage("Amount of messages differs from expected")
                .that(violations)
                .hasSize(1);

        assertWithMessage("violation differs from expected")
                .that(violations.getFirst().getViolation())
                .isEqualTo("This is a custom violation with TestParam.");
    }

    /**
     * Verifies the error for a custom message with an invalid parameter. A verify method is not
     * used, as the reporter is configured and called directly instead of running a check over a
     * file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomMessageWithParametersNegative() throws Exception {
        final DefaultConfiguration config = createModuleConfig(emptyCheck.getClass());
        config.addMessage("msgKey", "This is a custom violation {0.");
        emptyCheck.configure(config);

        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    emptyCheck.log(1, "msgKey", "TestParam");
                }, "exception expected");
        assertWithMessage("Error violation is unexpected")
                .that(exc.getMessage())
                .isEqualTo("Unmatched braces in the pattern.");
    }

    /**
     * Verifies that the configured severity is used. A verify method is not used, as the reporter
     * is configured and called directly instead of running a check over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testSetSeverity() throws Exception {
        final DefaultConfiguration config = createModuleConfig(EmptyCheck.class);
        final String severity = "warning";
        config.addProperty("severity", severity);
        emptyCheck.configure(config);

        assertWithMessage("Invalid severity level")
                .that(emptyCheck.getSeverityLevel())
                .isEqualTo(SeverityLevel.WARNING);
        assertWithMessage("Invalid severity")
                .that(emptyCheck.getSeverity())
                .isEqualTo(severity);
    }

    public static class EmptyCheck extends AbstractCheck {

        @Override
        public int[] getDefaultTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getAcceptableTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getRequiredTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

    }

}
