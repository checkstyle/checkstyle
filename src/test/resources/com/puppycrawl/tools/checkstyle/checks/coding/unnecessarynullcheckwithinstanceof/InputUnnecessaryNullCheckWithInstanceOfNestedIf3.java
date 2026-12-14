/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfNestedIf3 {
    private Object obj;

    public void elseIfPlacement(Object obj, boolean flag) {
        if (obj != null) {
            System.out.println(obj);
        } else if (obj instanceof String) {
            String str = (String) obj;
        }
        if (obj instanceof String) {
            System.out.println(obj);
        } else if (obj != null) {
            System.out.println(obj);
        }
        if (obj != null) {
            if (flag) {
                System.out.println(flag);
            } else if (obj instanceof String) {
                String str = (String) obj;
            }
        }
        if (obj instanceof String) {
            if (flag) {
                System.out.println(flag);
            } else if (obj != null) {
                System.out.println(obj);
            }
        }
    }

    public void additionalStatements(Object obj) {
        if (obj != null) {
            if (obj instanceof String) {
                String str = (String) obj;
            }
            System.out.println("after");
        }
        if (obj instanceof String) {
            System.out.println("before");
            if (obj != null) {
                String str = (String) obj;
            }
        }
    }

    public void negatedConditions(Object obj) {
        if (!(obj != null)) {
            if (obj instanceof String) {
                String str = (String) obj;
            }
        }
        if (!(obj == null)) {
            if (obj instanceof String) {
                String str = (String) obj;
            }
        }
        if (!(obj instanceof String)) {
            if (obj != null) {
                System.out.println(obj);
            }
        }
        if (obj != null) {
            if (!(obj instanceof String)) {
                System.out.println(obj);
            }
        }
        if (obj instanceof String) {
            if (!(obj != null)) {
                System.out.println(obj);
            }
        }
    }

    public void sameNamedDifferentScope(Object obj) {
        if (this.obj != null) {
            if (obj instanceof String) {
                String str = (String) obj;
            }
        }
        if (obj != null) {
            if (this.obj instanceof String) {
                String str = (String) this.obj;
            }
        }
        if (obj != null) {
            Runnable task = new Runnable() {
                @Override
                public void run() {
                    Object obj = "";
                    if (obj instanceof String) {
                        String str = (String) obj;
                    }
                }
            };
            task.run();
        }
    }
}
