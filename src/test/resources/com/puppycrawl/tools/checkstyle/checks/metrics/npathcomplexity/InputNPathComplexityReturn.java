/*
NPathComplexity
max = 1


*/

package com.puppycrawl.tools.checkstyle.checks.metrics.npathcomplexity;

public class InputNPathComplexityReturn {
    // NP = 2
    public boolean getResult(boolean a, boolean b, boolean c) {
        // violation above 'NPath Complexity is 2 (max allowed is 1)'
        // NP(return-statement) = (expr=2) = 2
        return a || b || c;
    }

    // NP = 1
    public boolean oneOperator(boolean a, boolean b) {
        // NP(return-statement) = (expr=1) = 1
        return a || b;
    }

    // NP = 1
    public boolean noOperator(boolean a) {
        // NP(return-statement) = (expr=0), at least 1 = 1
        return a;
    }

    // NP = 1
    public void noExpression() {
        // NP(return-statement) = 1
        return;
    }
}
