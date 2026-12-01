/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="ImportControl">
      <property name="file" value="${config.folder}/import-control11.xml"/>
    </module>
  </module>
</module>
*/

// xdoc section - start
package com.puppycrawl.tools.checkstyle.checks.imports.importcontrol.someImports;

import javax.swing.Action;

import java.awt.Image;
import java.util.Date;    // violation 'Disallowed import - java.util.Date'
import java.util.List;    // violation 'Disallowed import - java.util.List'

import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.xml.xpath.XPath; // violation 'Disallowed import - javax.xml.xpath.XPath'

public class UseCase8 {}
// xdoc section - end
