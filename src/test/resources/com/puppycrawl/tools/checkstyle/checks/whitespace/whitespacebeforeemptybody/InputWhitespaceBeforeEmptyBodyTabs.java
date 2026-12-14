/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="WhitespaceBeforeEmptyBody">
      <property name="tabWidth" value="4"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespacebeforeemptybody;

public class InputWhitespaceBeforeEmptyBodyTabs {

	class A	{}

	class B	{	}

	class C{} // violation ''{' is not preceded with whitespace'

	class	D	{	}

	class	E{	} // violation ''{' is not preceded with whitespace'

	class Ü	{	}

	class α{	} // violation ''{' is not preceded with whitespace'

	class 𝒜	{	}

	class 𝒟{	} // violation ''{' is not preceded with whitespace'

	void m()	{	}

	void n(){	} // violation ''{' is not preceded with whitespace'
}
