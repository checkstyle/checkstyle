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
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.DefaultLocale;

import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class LocalizedMessageTest {

    private static final Locale DEFAULT_LOCALE = Locale.ENGLISH;

    /**
     * Verifies the null args case of {@code LocalizedMessage}. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @DefaultLocale("en")
    @Test
    public void testNullArgs() {
        final LocalizedMessage messageClass = new LocalizedMessage(Definitions.CHECKSTYLE_BUNDLE,
                DefaultLogger.class, "DefaultLogger.addException", "myFile");
        assertWithMessage("Violation should contain exception info")
                .that(messageClass.getMessage())
                .contains("Error auditing myFile");

        final LocalizedMessage nullClass = new LocalizedMessage(Definitions.CHECKSTYLE_BUNDLE,
                DefaultLogger.class, "DefaultLogger.addException");
        final String outputForNullArgs = nullClass.getMessage();
        assertWithMessage("Violation should contain exception info")
                .that(outputForNullArgs)
                .contains("Error auditing {0}");
    }

    /**
     * Verifies the language is valid case of {@code LocalizedMessage}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @Test
    public void testLanguageIsValid() {
        final String language = DEFAULT_LOCALE.getLanguage();
        assumeFalse(language.isEmpty(), "Locale not set");
        assertWithMessage("Invalid language")
                .that(Locale.getISOLanguages())
                .asList()
                .contains(language);
    }

    /**
     * Verifies that the country specified with the system property {@code user.country} exists.
     */
    @Test
    public void testCountryIsValid() {
        final String country = DEFAULT_LOCALE.getCountry();
        assumeFalse(country.isEmpty(), "Locale not set");
        assertWithMessage("Invalid country")
                .that(Locale.getISOCountries())
                .asList()
                .contains(country);
    }

    /**
     * Verifies the message in french case of {@code LocalizedMessage}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @Test
    public void testMessageInFrench() {
        final LocalizedMessage violation = createSampleViolation();
        LocalizedMessage.setLocale(Locale.FRENCH);

        assertWithMessage("Invalid violation")
            .that(violation.getMessage())
            .isEqualTo("Instruction vide.");
    }

    /**
     * Verifies the enforce english language by setting united states locale case of
     * {@code LocalizedMessage}. A verify method is not used, as the class is used directly and no
     * check runs over a file.
     */
    @DefaultLocale("fr")
    @Test
    public void testEnforceEnglishLanguageBySettingUnitedStatesLocale() {
        LocalizedMessage.setLocale(Locale.US);
        final LocalizedMessage violation = createSampleViolation();

        assertWithMessage("Invalid violation")
            .that(violation.getMessage())
            .isEqualTo("Empty statement.");
    }

    /**
     * Verifies the enforce english language by setting root locale case of
     * {@code LocalizedMessage}. A verify method is not used, as the class is used directly and no
     * check runs over a file.
     */
    @DefaultLocale("fr")
    @Test
    public void testEnforceEnglishLanguageBySettingRootLocale() {
        LocalizedMessage.setLocale(Locale.ROOT);
        final LocalizedMessage violation = createSampleViolation();

        assertWithMessage("Invalid violation")
            .that(violation.getMessage())
            .isEqualTo("Empty statement.");
    }

    private static LocalizedMessage createSampleViolation() {
        return new LocalizedMessage("com.puppycrawl.tools.checkstyle.checks.coding.messages",
                LocalizedMessage.class, "empty.statement");
    }

    /**
     * Verifies the args field is set to null when args is null case of {@code LocalizedMessage}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testArgsFieldIsSetToNullWhenArgsIsNull() {
        final LocalizedMessage message = new LocalizedMessage(Definitions.CHECKSTYLE_BUNDLE,
                DefaultLogger.class, "DefaultLogger.addException", (Object[]) null);
        final Object[] args = TestUtil.getInternalState(message, "args", Object[].class);

        assertWithMessage("Args field should be null when null args are passed")
                .that(args)
                .isNull();
    }

    @AfterEach
    public void tearDown() {
        LocalizedMessage.setLocale(DEFAULT_LOCALE);
    }

}
