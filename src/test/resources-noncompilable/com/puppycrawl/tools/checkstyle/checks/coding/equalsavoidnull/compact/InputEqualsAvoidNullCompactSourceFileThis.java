/*
EqualsAvoidNull
ignoreEqualsIgnoreCase = (default)false


*/

// non-compiled with javac: Compilable with Java25

String name = "checkstyle";
Object object = "checkstyle";

void checkField(Object name) {
    this.name.equals("checkstyle"); // violation 'left .* of .* equals'
    this.name.equalsIgnoreCase("CHECKSTYLE"); // violation 'left .* of .* equalsIgnoreCase'
    this.object.equals("checkstyle");
    name.equals("checkstyle");
}

void checkFieldDeclaredLater() {
    later.equals("checkstyle"); // violation 'left .* of .* equals'
    this.later.equals("checkstyle"); // violation 'left .* of .* equals'
}

String later = "later";

void main() {
}
