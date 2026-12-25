/*
OpenjdkMethodParameterAlignment
tabWidth = 4


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.openjdkmethodparameteralignment;

public class InputOpenjdkMethodParameterAlignmentTabsWidthFourUnicode {

	/* 😀 */	void wrappedValid(int a, int b,
					int c) {
	}

	void ab(/* 😀😀 */	int a,
						int b) {
	}

	void bad(/* 😀😀 */	int a,
					  int b) {
		// violation 2 lines above 'Parameter should be aligned vertically or indented 8 spaces'
	}

	void wp(/* 😀 */	int a,
	/* 😀 */			int b) {
	}

	void badWrapped(/* 😀 */	int a,
	/* 😀 */			int b) {
		// violation 2 lines above 'Parameter should be aligned vertically or indented 8 spaces'
	}
}
