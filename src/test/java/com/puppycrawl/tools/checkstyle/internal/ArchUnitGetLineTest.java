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

package com.puppycrawl.tools.checkstyle.internal;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

public class ArchUnitGetLineTest {

    /**
     * Resource holding existing methods using {@link AbstractCheck#getLine(int)} that are
     * temporarily suppressed as the #10924 backlog.
     */
    private static final String SUPPRESSED_METHODS_RESOURCE =
            "archunitgetline/InputArchUnitGetLineSuppressedMethods.txt";

    /**
     * Existing methods using {@link AbstractCheck#getLine(int)} temporarily suppressed as the
     * #10924 backlog.
     */
    // until https://github.com/checkstyle/checkstyle/issues/10924
    private static final Set<String> SUPPRESSED_METHODS = loadSuppressedMethods();

    /**
     * Loads methods that use {@link AbstractCheck#getLine(int)} from the suppression resource.
     *
     * @return full names of suppressed methods
     */
    private static Set<String> loadSuppressedMethods() {
        final Set<String> suppressed = new HashSet<>();
        final String content;
        try (InputStream stream = ArchUnitGetLineTest.class
                .getResourceAsStream(SUPPRESSED_METHODS_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "No " + SUPPRESSED_METHODS_RESOURCE + " resource found");
            }
            content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to load " + SUPPRESSED_METHODS_RESOURCE, exception);
        }
        for (String line : content.lines().toList()) {
            final String methodName = line.trim();
            if (!methodName.isEmpty() && !methodName.startsWith("#")) {
                suppressed.add(methodName);
            }
        }
        return suppressed;
    }

    /**
     * Ensures production check methods do not introduce new uses of
     * {@link AbstractCheck#getLine(int)}.
     */
    @Test
    public void testMethodsShouldNotUseAbstractCheckGetLine() {
        final JavaClasses checkClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.puppycrawl.tools.checkstyle.checks");

        final ArchConditionWithSuppression<JavaMethod> notUseGetLineOrBeSuppressed =
            new ArchConditionWithSuppression<>(notUseAbstractCheckGetLine(),
                    SUPPRESSED_METHODS);

        final ArchRule methodsShouldNotUseGetLine = methods()
                .should(notUseGetLineOrBeSuppressed);

        methodsShouldNotUseGetLine.check(checkClasses);

        assertWithMessage("Outdated suppressions (can be removed)")
                .that(notUseGetLineOrBeSuppressed.getSuppressions())
                .containsExactlyElementsIn(notUseGetLineOrBeSuppressed.getUsedSuppressions());
    }

    /**
     * Creates a condition that rejects uses of {@link AbstractCheck#getLine(int)}.
     *
     * @return condition rejecting uses of AbstractCheck#getLine(int)
     */
    private static ArchCondition<JavaMethod> notUseAbstractCheckGetLine() {
        return new NotUseAbstractCheckGetLineCondition();
    }

    /**
     * Condition that rejects uses of {@link AbstractCheck#getLine(int)}.
     */
    private static final class NotUseAbstractCheckGetLineCondition
            extends ArchCondition<JavaMethod> {

        private NotUseAbstractCheckGetLineCondition() {
            super("not use AbstractCheck#getLine(int)");
        }

        /**
         * Checks whether a method is {@link AbstractCheck#getLine(int)}.
         *
         * @param method method to check
         * @return true if the method is AbstractCheck#getLine(int)
         */
        private static boolean isAbstractCheckGetLine(JavaMethod method) {
            return method.getOwner().isEquivalentTo(AbstractCheck.class)
                    && "getLine".equals(method.getName())
                    && method.getRawParameterTypes().size() == 1
                    && method.getRawParameterTypes().getFirst().isEquivalentTo(int.class);
        }

        @Override
        public void check(JavaMethod item, ConditionEvents events) {
            final boolean usesGetLine = item.getMethodCallsFromSelf().stream()
                    .anyMatch(call -> {
                        return call.getTarget().resolveMember()
                                .filter(NotUseAbstractCheckGetLineCondition::isAbstractCheckGetLine)
                                .isPresent();
                    })
                    || item.getMethodReferencesFromSelf().stream()
                    .anyMatch(reference -> {
                        return reference.getTarget().resolveMember()
                                .filter(NotUseAbstractCheckGetLineCondition::isAbstractCheckGetLine)
                                .isPresent();
                    });
            if (usesGetLine) {
                final String message = String.format(Locale.ROOT,
                        "<%s> uses AbstractCheck#getLine(int)", item.getFullName());
                events.add(SimpleConditionEvent.violated(item, message));
            }
        }

    }

}
