/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="MissingJavadocModule"/>
  </module>
</module>
*/

// non-compiled with javac: Compilable with Java21 individually

// xdoc section - start
module com.example { // violation 'Missing javadoc for module declaration.'
}
// xdoc section - end
