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

package com.puppycrawl.tools.checkstyle;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.ByteArrayOutputStream;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean.OutputStreamOptions;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class AuditEventDefaultFormatterTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/auditeventdefaultformatter";
    }

    @Test
    public void testFormatFullyQualifiedModuleNameContainsCheckSuffix() throws Exception {
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final DefaultLogger logger = new DefaultLogger(outputStream, OutputStreamOptions.CLOSE);

        verifyWithInlineConfigParserAndDefaultLogger(
                getPath("InputAuditEventDefaultFormatterCheckSuffix.java"),
                getPath("ExpectedAuditEventDefaultFormatterCheckSuffix.txt"),
                logger, outputStream);
    }

    @Test
    public void testFormatFullyQualifiedModuleNameDoesNotContainCheckSuffix() throws Exception {
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final DefaultLogger logger = new DefaultLogger(outputStream, OutputStreamOptions.CLOSE);

        verifyWithInlineConfigParserAndDefaultLogger(
                getPath("InputAuditEventDefaultFormatterNoCheckSuffix.java"),
                getPath("ExpectedAuditEventDefaultFormatterNoCheckSuffix.txt"),
                logger, outputStream);
    }

    @Test
    public void testFormatModuleWithModuleId() throws Exception {
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final DefaultLogger logger = new DefaultLogger(outputStream, OutputStreamOptions.CLOSE);

        verifyWithInlineConfigParserAndDefaultLogger(
                getPath("InputAuditEventDefaultFormatterModuleId.java"),
                getPath("ExpectedAuditEventDefaultFormatterModuleId.txt"),
                logger, outputStream);
    }

    /**
     * Verifies the initial {@link StringBuilder} capacity returned by private helper
     * {@code initStringBuilderWithOptimalBuffer}, which is excluded from PITest in
     * {@code pom.xml} and cannot be observed through {@code verify*} output checks.
     *
     * @throws Exception if reflection invocation fails.
     */
    @Test
    public void testCalculateBufferLength() throws Exception {
        final Violation violation = new Violation(1, 1,
                "messages.properties", "key", null, SeverityLevel.ERROR, null,
                getClass(), null);
        final AuditEvent auditEvent = new AuditEvent(new Object(), "fileName", violation);
        final StringBuilder result = TestUtil.invokeStaticMethod(AuditEventDefaultFormatter.class,
                "initStringBuilderWithOptimalBuffer", StringBuilder.class,
                auditEvent, SeverityLevel.ERROR.toString());

        assertWithMessage("Buffer length is not expected")
                .that(result.capacity())
                .isEqualTo(56);
    }

}
