/*
ExceptionThrowShouldUseContext


*/

// non-compiled with javac: Compilable with Java25

static String label = "x";

static final String FIXED = "fixed";

static String value = switch (label) {
    case "a" -> "a";
    // violation below 'Exception throw should always use context variables.'
    default -> throw new IllegalStateException("bad");
};

void qualifiedMessage() {
    String name = "n";
    if (name.length() > 3) {
        // ok, there is no enclosing class to qualify the constant
        throw new IllegalStateException(Other.FIXED);
    }
}

void main() {
}

class Other {

    static final String FIXED = "fixed";
}

static Object helper = new Object() {

    {
        try {
            throw new IllegalStateException("init failed");
        }
        catch (IllegalStateException ignored) {
        }
    }
};
