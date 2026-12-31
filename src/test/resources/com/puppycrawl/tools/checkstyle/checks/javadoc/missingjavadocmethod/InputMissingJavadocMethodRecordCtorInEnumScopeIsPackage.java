/*
MissingJavadocMethod
minLineCount = (default)-1
allowedAnnotations = (default)Override
scope = package
excludeScope = (default)null
allowMissingPropertyJavadoc = (default)false
ignoreMethodNamesRegex = (default)null
tokens = (default)METHOD_DEF, CTOR_DEF, ANNOTATION_FIELD_DEF, COMPACT_CTOR_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.missingjavadocmethod;

public enum InputMissingJavadocMethodRecordCtorInEnumScopeIsPackage {

    FIRST;

    InputMissingJavadocMethodRecordCtorInEnumScopeIsPackage() {
    }

    record InEnum(int value) {

        // package-private, unlike the implicitly private constructor of the enum
        InEnum(String text) { // violation 'Missing a Javadoc comment.'
            this(text.length());
        }

        private InEnum(long number) {
            this((int) number);
        }

        enum Nested {

            ONLY;

            Nested() {
            }
        }
    }

    static class InClass {

        enum NestedInClass {

            ONLY;

            NestedInClass() {
            }

            record InNestedEnum(int value) {

                InNestedEnum(String text) { // violation 'Missing a Javadoc comment.'
                    this(text.length());
                }
            }
        }
    }
}
