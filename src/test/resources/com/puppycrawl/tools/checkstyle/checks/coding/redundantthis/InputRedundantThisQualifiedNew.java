/*
RedundantThis
checkMethods=true
allowAdjacentToRequiredThis=(default)true

*/

package com.puppycrawl.tools.checkstyle.checks.coding.redundantthis;

public class InputRedundantThisQualifiedNew {
    private int count;

    class Member {
        int value() {
            return 1;
        }
    }

    abstract class AbstractMember {
        abstract int value();
    }

    Object redundantField() {
        return this.count;
        // violation above 'Redundant "this", field 'count' can be accessed directly.'
    }

    Object qualifiedCreation() {
        return this.new Member();
    }

    Object qualifiedCreationAnonymous() {
        return this.new AbstractMember() {
            @Override
            int value() {
                return 2;
            }
        };
    }
}
