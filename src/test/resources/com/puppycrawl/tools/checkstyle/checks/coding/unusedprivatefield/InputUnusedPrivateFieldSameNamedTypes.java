/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

public class InputUnusedPrivateFieldSameNamedTypes {

    static class First {
        static class Node {
            private int left; // ok, used in First.read
            private int unused; // violation 'Unused private field 'unused'.'
            private int node; // violation 'Unused private field 'node'.'
        }

        int read(Node node) {
            return node.left;
        }
    }

    static class Second {
        static class Node {
            private int right; // ok, used in Second.read
            private int left; // false negative, only First.Node.left is read
            private int viaVar; // ok, used in Second.readVar
        }

        int read(Node node) {
            return node.right;
        }

        int readVar() {
            var node = new Node();
            return node.viaVar;
        }
    }

    static class Third {
        private Third third; // ok, read in the iterable of the loop
        private Third[] children; // ok, read in the iterable of the loop
        private int[] items; // ok, read in the iterable of the loop
        private int total; // violation 'Unused private field 'total'.'

        void visit() {
            for (Third third : third.children) {
            }
            for (int items : items) {
            }
            for (int total : items) {
                total++;
            }
        }
    }

    static class Fourth {
        private int[] data; // ok, read after the block that declares a local 'data'

        int size(int offset) {
            {
                int[] data = {offset};
                Runnable task = new Runnable() {
                    @Override
                    public void run() {
                    }
                };
            }
            return data.length + offset;
        }
    }
}
