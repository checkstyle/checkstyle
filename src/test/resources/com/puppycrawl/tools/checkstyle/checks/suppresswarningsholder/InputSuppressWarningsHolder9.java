/*xml
<module name="Checker">
  <module name="SuppressWarningsFilter"/>
  <module name="TreeWalker">
    <module name="SuppressWarningsHolder"/>
    <module name="com.puppycrawl.tools.checkstyle.checks.coding.HiddenFieldCheck"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.suppresswarningsholder;

public class InputSuppressWarningsHolder9 {
    private int count;
    private int size;
    private int other;
    private int extra;

    public void setCount(@SuppressWarnings("checkstyle:hiddenfield") int count) {
        this.count = count;
        int size = 1; // violation ''size' hides a field.'
    }

    // violation below ''size' hides a field.'
    public void setSize(int size) {
        this.size = size;
    }

    public InputSuppressWarningsHolder9(@SuppressWarnings("checkstyle:hiddenfield") int count) {
        this.count = count;
    }

    // violation below ''count' hides a field.'
    public void setAnotherCount(int count) {
        this.count = count;
    }

    public void setFirstOfThree(
            @SuppressWarnings("checkstyle:hiddenfield") int count,
            int size, // violation ''size' hides a field.'
            int other) { // violation ''other' hides a field.'
        this.count = count;
        this.size = size;
        this.other = other;
    }

    public void setMiddleOfThree(
            int count, // violation ''count' hides a field.'
            @SuppressWarnings("checkstyle:hiddenfield") int size,
            int other) { // violation ''other' hides a field.'
        this.count = count;
        this.size = size;
        this.other = other;
    }

    public void setLastOfThree(
            int count, // violation ''count' hides a field.'
            int size, // violation ''size' hides a field.'
            @SuppressWarnings("checkstyle:hiddenfield") int other) {
        this.count = count;
        this.size = size;
        this.other = other;
        int count2 = 0;
        int size2 = count2;
        int extra = size2; // violation ''extra' hides a field.'
    }

    record RecordTest(int x, @SuppressWarnings("checkstyle:hiddenfield") int count) {
    }

    // violation below ''count' hides a field.'
    public void setThirdCount(int count) {
        this.count = count;
    }
}
