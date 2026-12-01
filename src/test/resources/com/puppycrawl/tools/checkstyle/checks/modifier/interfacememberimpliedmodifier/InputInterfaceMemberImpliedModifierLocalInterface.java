/*
InterfaceMemberImpliedModifier
violateImpliedPublicField = (default)true
violateImpliedStaticField = (default)true
violateImpliedFinalField = (default)true
violateImpliedPublicMethod = (default)true
violateImpliedAbstractMethod = (default)true
violateImpliedPublicNested = (default)true
violateImpliedStaticNested = (default)true


*/

package com.puppycrawl.tools.checkstyle.checks.modifier.interfacememberimpliedmodifier;

public class InputInterfaceMemberImpliedModifierLocalInterface {

    interface Member {
        int CONST = 1;
        // 3 violations above:
        //     'Implied modifier 'final' should be explicit.'
        //     'Implied modifier 'public' should be explicit.'
        //     'Implied modifier 'static' should be explicit.'
    }

    void method() {
        interface Local {
            int CONST = 1;
            // 3 violations above:
            //     'Implied modifier 'final' should be explicit.'
            //     'Implied modifier 'public' should be explicit.'
            //     'Implied modifier 'static' should be explicit.'
        }
    }

}
