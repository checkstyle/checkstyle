/*
RequireThis
checkFields = (default)true
checkMethods = false
validateOnlyOverlapping = false


*/

// non-compiled with javac: Compilable with Java25

String p = "";

void test(Object o) {
    if (o instanceof String p) {
        p.length();
    }
    p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
}
