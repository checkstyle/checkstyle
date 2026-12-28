/*
RedundantThis
checkMethods=(default)false
allowAdjacentToRequiredThis=(default)true

*/

// non-compiled with javac: Compilable with Java25

int a;

void main() {
    System.out.println(this.a);
    // violation above, 'Redundant "this", field 'a' can be accessed directly.'
}
