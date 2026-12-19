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

package com.puppycrawl.tools.checkstyle.filters;

import static com.puppycrawl.tools.checkstyle.checks.coding.MagicNumberCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.checks.regexp.RegexpCheck.MSG_ILLEGAL_REGEXP;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.AbstractExamplesModuleTestSupport;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.coding.MagicNumberCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck;
import com.puppycrawl.tools.checkstyle.checks.regexp.RegexpCheck;
import com.puppycrawl.tools.checkstyle.checks.whitespace.NoWhitespaceAfterCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuppressionSingleFilterExamplesTest extends AbstractExamplesModuleTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressionsinglefilter";
    }

    @Test
    public void testExample1() throws Exception {
        final String[] expectedWithoutFilter = {
            "16:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
            "19:17: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "100"),
            "21:12: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "."),
            "25:9: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "int"),
        };

        verifyFilterWithInlineConfigParser(getPath("Example1.java"),
                expectedWithoutFilter, expectedWithoutFilter);
    }

    @Test
    public void testExample2() throws Exception {
        final String[] expectedWithoutFilter = {
            "21:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
            "24:17: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "100"),
            "26:12: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "."),
            "30:9: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "int"),
        };
        final String[] expectedWithFilter = {};

        verifyFilterWithInlineConfigParser(getPath("Example2.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample3() throws Exception {
        final String[] expectedWithoutFilter = {
            "22:12: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "."),
            "26:9: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "int"),
        };
        final String[] expectedWithFilter = {
            "26:9: " + getCheckMessage(NoWhitespaceAfterCheck.class,
                    NoWhitespaceAfterCheck.MSG_KEY, "int"),
        };

        verifyFilterWithInlineConfigParser(getPath("Example3.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample4() throws Exception {
        final String[] expectedWithoutFilter = {
            "4: " + getCheckMessage(RegexpCheck.class, MSG_ILLEGAL_REGEXP, "example"),
            "19: " + getCheckMessage(RegexpCheck.class, MSG_ILLEGAL_REGEXP, "example"),
            "28: " + getCheckMessage(RegexpCheck.class, MSG_ILLEGAL_REGEXP, "example"),
        };
        final String[] expectedWithFilter = {};

        verifyFilterWithInlineConfigParser(getPath("Example4.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample5() throws Exception {
        final String[] expectedWithoutFilter = {
            "18:15: " + getCheckMessage(MemberNameCheck.class, "name.invalidPattern",
                    "MyVariable", "^[a-z][a-zA-Z0-9]*$"),
        };
        final String[] expectedWithFilter = {};

        verifyFilterWithInlineConfigParser(getPath("Example5.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample6() throws Exception {
        final String[] expectedWithoutFilter = {
            "16:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
            "19:17: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "100"),
        };
        final String[] expectedWithFilter = {
            "16:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
        };

        verifyFilterWithInlineConfigParser(getPath("Example6.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample7() throws Exception {
        final String[] expectedWithoutFilter = {
            "15:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
            "18:17: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "100"),
        };
        final String[] expectedWithFilter = {};

        verifyFilterWithInlineConfigParser(getPath("Example7.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testUseCase1() throws Exception {
        final String[] expectedWithoutFilter = {
            "17:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "5"),
            "20:17: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "100"),
        };
        final String[] expectedWithFilter = {};

        verifyFilterWithInlineConfigParser(getPath("UseCase1.java"),
                expectedWithoutFilter, expectedWithFilter);
    }

    @Test
    public void testExample8() throws Exception {
        verifyUnusedFilterExample("Example8.java", 9);
    }

    @Test
    public void testExample9() throws Exception {
        verifyUnusedFilterExample("Example9.java", 5);
    }

    /**
     * Verifies an example of {@code reportUnused}. The configuration of the example is
     * written to a file, as unused filters are reported only for a configuration loaded
     * from a file. The DTD is put on the first line so that the lines of the file are
     * the lines of the configuration shown in the example.
     *
     * @param example the name of the example file.
     * @param line the line of the unused filter in the configuration.
     * @throws Exception if an error occurs.
     */
    private void verifyUnusedFilterExample(String example, int line) throws Exception {
        final String inputFile = getPath(example);
        final String content = Files.readString(new File(inputFile).toPath(),
                StandardCharsets.UTF_8);
        final String xml = "<!DOCTYPE module PUBLIC"
                + " \"-//Checkstyle//DTD Checkstyle Configuration 1.3//EN\""
                + " \"https://checkstyle.org/dtds/configuration_1_3.dtd\">"
                + content.substring(content.indexOf("<module"), content.indexOf("*/"));
        final File config = new File(temporaryFolder, "checkstyle.xml");
        Files.writeString(config.toPath(), xml, StandardCharsets.UTF_8);
        final Checker checker = createChecker(ConfigurationLoader.loadConfiguration(
                config.getAbsolutePath(), new PropertiesExpander(System.getProperties())));
        final String message = new Violation(0,
                "com.puppycrawl.tools.checkstyle.filters.messages",
                SuppressionSingleFilter.MSG_KEY_UNUSED, CommonUtil.EMPTY_OBJECT_ARRAY, null,
                SuppressionSingleFilter.class, null).getViolation();

        verify(checker, new File[] {new File(inputFile)}, Map.of(
                inputFile, List.of(),
                config.getAbsolutePath(), List.of(line + ": " + message)));
    }

}
