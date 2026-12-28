/*
com.puppycrawl.tools.checkstyle.checks.imports.ImportControlCheck
file = (file)InputPkgImportRuleRegexp.xml
path = (default).*


*/

package com.puppycrawl.tools.checkstyle.checks.imports.pkgimportrule;

import java.io.File; // violation 'Disallowed import - java.io.File'
import java.lang.ref.Reference;
import java.lang.reflect.Method; // violation 'Disallowed import - java.lang.reflect.Method'
import java.nio.Buffer;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.CRC32;

public class InputPkgImportRuleRegexp {
}
