/*
TextBlockGoogleStyleFormatting


*/

package com.puppycrawl.tools.checkstyle.checks.coding.textblockgooglestyleformatting;

public class InputTextBlockGoogleStyleFormatting9 {

    // violation 2 lines below 'Opening quotes (""") of text-block must be on the new line'
    @SuppressWarnings({"membername"})
    String STRING1 = """
            string""";
    // violation 2 lines above 'Each line of text in the text block must be indented'
    // 2 violations 2 lines above:
    //   'Closing quotes (""") of text-block should not be preceded by non'
    //   'Text-block quotes are not vertically aligned'

    // violation 3 lines below 'Opening quotes (""") of text-block must be on the new line'
    @SuppressWarnings({
    "membername"})
    String STRING2 = """
        string""";
    // violation 2 lines above 'Each line of text in the text block must be indented'
    // 2 violations 2 lines above:
    //   'Closing quotes (""") of text-block should not be preceded by non'
    //   'Text-block quotes are not vertically aligned'

    // violation 5 lines below 'Opening quotes (""") of text-block must be on the new line'
    // violation 4 lines below 'Each line of text in the text block must be indented'
    @SuppressWarnings({
        "checkstyle:membername"
    })
    String STRING3 = """
        string
        """; // violation 'Text-block quotes are not vertically aligned'

    @SuppressWarnings({
        "checkstyle:misspelled"
    })
    String STRING4 =
        """
        string
        """;
}
