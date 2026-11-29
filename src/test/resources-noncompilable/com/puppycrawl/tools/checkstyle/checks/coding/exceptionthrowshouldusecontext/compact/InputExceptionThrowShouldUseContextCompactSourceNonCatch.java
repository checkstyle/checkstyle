/*
ExceptionThrowShouldUseContext


*/

// non-compiled with javac: Compilable with Java25

void main() {
}

String field = "context";

void method1(String someParameter) {
    if (someParameter.length() > 5) {
        // violation below 'Exception throw should always use context variables.'
        throw new IllegalStateException("too long");
    }
}

void method2(String someParameter) {
    if (someParameter == null) {
        // ok, uses 'someParameter'
        throw new IllegalStateException("missing: " + someParameter);
    }
}

void method3(String someParameter) {
    if (someParameter == null) {
        // ok, message names 'someParameter'
        throw new IllegalStateException("someParameter can not be null");
    }
}
