/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = (default)true


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisArrangementAfterNestedBlocks {

    private String field1;

    public InputRequireThisArrangementAfterNestedBlocks(String field1) {
        field1 = field1;
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        for (int count = 0; count < 1; count++) { String text = "a";
            text = text + count; }
        try { String text = "a";
            text = text + "b"; }
        catch (Exception exception) { String text = "c";
            text = text + "d"; }
        { String text = "a";
            text = text + "b"; }
        synchronized (this) { String text = "a";
            text = text + "b"; }
        this.field1 = field1;
    }

    void foo1(String field1) {
        field1 = field1;
        boolean flag = true;
        if (flag) { String text = "a";
            text = text + "b"; }
        else { String text = "c";
            text = text + "d"; }
        while (flag) { flag = false; }
        synchronized (this) { String text = "a";
            text = text + "b"; }
        { String text = "a";
            text = text + "b"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        this.field1 = field1;
    }

    void foo2(String field1) {
        field1 = field1;
        switch (field1) { case "a": String text = "a";
            text = text + "b"; break;
            default: break; }
        boolean flag = true;
        do { flag = false; } while (flag);
        try { String text = "a";
            text = text + "b"; }
        catch (Exception exception) { String text = "c";
            text = text + "d"; }
        finally { String text = "e";
            text = text + "f"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        this.field1 = field1;
    }

    void foo3(String field1) {
        field1 = field1;
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        if (field1 != null) { String text = "a";
            text = text + "b"; }
        { String text = "a";
            text = text + "b"; }
        this.field1 = field1;
    }

    void foo4(String field1) {
        field1 = field1;
        for (int count = 0; count < 1; count++) { String text = "a";
            text = text + count; }
        for (int count = 0; count < 1; count++) { String text = "a";
            text = text + count; }
        for (int count = 0; count < 1; count++) { String text = "a";
            text = text + count; }
        for (int count = 0; count < 1; count++) { String text = "a";
            text = text + count; }
        boolean flag = true;
        while (flag) { flag = false; }
        { String text = "a";
            text = text + "b"; }
        this.field1 = field1;
    }
}
