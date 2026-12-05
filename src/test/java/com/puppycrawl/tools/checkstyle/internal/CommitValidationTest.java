///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.internal;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Validate commit message has proper structure.
 *
 * <p>Commits to check are resolved from different places according
 * to type of commit in current HEAD. If current HEAD commit is
 * non-merge commit , previous commits are resolved due to current
 * HEAD commit. Otherwise if it is a merge commit, it will invoke
 * resolving previous commits due to commits which was merged.</p>
 *
 * <p>After calculating commits to start with ts resolves previous
 * commits according to COMMITS_RESOLUTION_MODE variable.
 * At default(BY_LAST_COMMIT_AUTHOR) it checks first commit author
 * and return all consecutive commits with same author. Second
 * mode(BY_COUNTER) makes returning first PREVIOUS_COMMITS_TO_CHECK_COUNT
 * commits after starter commit.</p>
 *
 * <p>Resolved commits are filtered according to author. If commit author
 * belong to list USERS_EXCLUDED_FROM_VALIDATION then this commit will not be validated.</p>
 *
 * <p>Filtered commit list is checked if their messages has proper structure.</p>
 *
 */
public class CommitValidationTest {

    private static final List<String> USERS_EXCLUDED_FROM_VALIDATION =
            Collections.singletonList("dependabot[bot]");

    private static final String ISSUE_COMMIT_MESSAGE_REGEX_PATTERN = "^Issue #\\d+: .*$";
    private static final String PR_COMMIT_MESSAGE_REGEX_PATTERN = "^Pull #\\d+: .*$";
    private static final String RELEASE_COMMIT_MESSAGE_REGEX_PATTERN =
            "^\\[maven-release-plugin] .*$";
    private static final String REVERT_COMMIT_MESSAGE_REGEX_PATTERN =
            "^Revert .*$";
    private static final String OTHER_COMMIT_MESSAGE_REGEX_PATTERN =
            "^(minor|config|infra|doc|spelling|dependency|supplemental): .*$";

    private static final String ACCEPTED_COMMIT_MESSAGE_REGEX_PATTERN =
              "(" + ISSUE_COMMIT_MESSAGE_REGEX_PATTERN + ")|"
              + "(" + PR_COMMIT_MESSAGE_REGEX_PATTERN + ")|"
              + "(" + RELEASE_COMMIT_MESSAGE_REGEX_PATTERN + ")|"
              + "(" + OTHER_COMMIT_MESSAGE_REGEX_PATTERN + ")";

    private static final Pattern ACCEPTED_COMMIT_MESSAGE_PATTERN =
            Pattern.compile(ACCEPTED_COMMIT_MESSAGE_REGEX_PATTERN);

    private static final Pattern INVALID_POSTFIX_PATTERN = Pattern.compile("^.*[. \\t]$");

    private static final int PREVIOUS_COMMITS_TO_CHECK_COUNT = 10;

    private static final CommitsResolutionMode COMMITS_RESOLUTION_MODE =
            CommitsResolutionMode.BY_LAST_COMMIT_AUTHOR;

    /**
     * Verifies that there are commits to validate. A verify method is not used, as this validates
     * commit messages and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testHasCommits() throws Exception {
        final List<RevCommit> lastCommits = getCommitsToCheck();

        assertWithMessage("must have at least one commit to validate")
                .that(lastCommits)
                .isNotEmpty();
    }

    /**
     * Verifies the commit message rules on sample messages. A verify method is not used, as this
     * validates commit messages and no check runs over a file.
     */
    @Test
    public void testCommitMessage() {
        assertWithMessage("should not accept commit message with periods on end")
            .that(validateCommitMessage("minor: Test. Test."))
            .isEqualTo(3);
        assertWithMessage("should not accept commit message with spaces on end")
            .that(validateCommitMessage("minor: Test. "))
            .isEqualTo(3);
        assertWithMessage("should not accept commit message with tabs on end")
            .that(validateCommitMessage("minor: Test.\t"))
            .isEqualTo(3);
        assertWithMessage("should not accept commit message with period on end, ignoring new line")
            .that(validateCommitMessage("minor: Test.\n"))
            .isEqualTo(3);
        assertWithMessage("should not accept commit message with missing prefix")
            .that(validateCommitMessage("Test. Test"))
            .isEqualTo(1);
        assertWithMessage("should not accept commit message with missing prefix")
            .that(validateCommitMessage("Test. Test\n"))
            .isEqualTo(1);
        assertWithMessage("should not accept commit message with multiple lines with text")
            .that(validateCommitMessage("minor: Test.\nTest"))
            .isEqualTo(2);
        assertWithMessage("should accept commit message with a new line on end")
            .that(validateCommitMessage("minor: Test\n"))
            .isEqualTo(0);
        assertWithMessage("should accept commit message with multiple new lines on end")
            .that(validateCommitMessage("minor: Test\n\n"))
            .isEqualTo(0);
        assertWithMessage("should accept commit message that ends properly")
            .that(validateCommitMessage("minor: Test. Test"))
            .isEqualTo(0);
        assertWithMessage("should accept commit message with less than or equal to 200 characters")
            .that(validateCommitMessage("minor: Test Test Test Test Test"
                + "Test Test Test Test Test Test Test Test Test Test Test Test Test Test "
                + "Test Test Test Test Test Test Test Test Test Test Test Test Test Test Test Test "
                + "Test Test Test Test Test Test Test  Test Test Test Test Test Test"))
            .isEqualTo(4);
    }

    /**
     * Verifies that release commit messages are accepted. A verify method is not used, as this
     * validates commit messages and no check runs over a file.
     */
    @Test
    public void testReleaseCommitMessage() {
        assertWithMessage("should accept release commit message for preparing release")
                .that(validateCommitMessage("[maven-release-plugin] "
                        + "prepare release checkstyle-10.8.0"))
                .isEqualTo(0);
        assertWithMessage("should accept release commit message for preparing for "
                + "next development iteration")
                .that(validateCommitMessage("[maven-release-plugin] prepare for next "
                        + "development iteration"))
                .isEqualTo(0);
    }

    /**
     * Verifies that revert commit messages are accepted. A verify method is not used, as this
     * validates commit messages and no check runs over a file.
     */
    @Test
    public void testRevertCommitMessage() {
        assertWithMessage("should accept proper revert commit message")
                .that(validateCommitMessage(
                        """
                        Revert "doc: release notes for 10.8.0"\

                        This reverts commit ff873c3c22161656794c969bb28a8cb09595f.
                        """))
                .isEqualTo(0);
        assertWithMessage("should accept proper revert commit message")
                .that(validateCommitMessage("Revert \"doc: release notes for 10.8.0\""))
                .isEqualTo(0);
        assertWithMessage("should not accept revert commit message with invalid prefix")
                .that(validateCommitMessage("This reverts commit "
                        + "ff873c3c22161656794c969bb28a8cb09595f.\n"))
                .isEqualTo(1);
    }

    /**
     * Verifies that the supplemental prefix is accepted. A verify method is not used, as this
     * validates commit messages and no check runs over a file.
     */
    @Test
    public void testSupplementalPrefix() {
        assertWithMessage("should accept commit message with supplemental prefix")
                .that(0)
                .isEqualTo(validateCommitMessage("supplemental: Test message for supplemental for"
                        + " Issue #9999"));
        assertWithMessage("should not accept commit message with periods on end")
                .that(3)
                .isEqualTo(validateCommitMessage("supplemental: Test. Test."));
        assertWithMessage("should not accept commit message with spaces on end")
                .that(3)
                .isEqualTo(validateCommitMessage("supplemental: Test. "));
        assertWithMessage("should not accept commit message with tabs on end")
                .that(3)
                .isEqualTo(validateCommitMessage("supplemental: Test.\t"));
        assertWithMessage("should not accept commit message with period on end, ignoring new line")
                .that(3)
                .isEqualTo(validateCommitMessage("supplemental: Test.\n"));
        assertWithMessage("should not accept commit message with multiple lines with text")
                .that(2)
                .isEqualTo(validateCommitMessage("supplemental: Test.\nTest"));
        assertWithMessage("should accept commit message with a new line on end")
                .that(0)
                .isEqualTo(validateCommitMessage("supplemental: Test\n"));
        assertWithMessage("should accept commit message with multiple new lines on end")
                .that(0)
                .isEqualTo(validateCommitMessage("supplemental: Test\n\n"));
    }

    /**
     * Verifies the structure of the latest commit messages. A verify method is not used, as this
     * validates commit messages and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCommitMessageHasProperStructure() throws Exception {
        final List<RevCommit> lastCommits = getCommitsToCheck();
        for (RevCommit commit : filterValidCommits(lastCommits)) {
            final String commitMessage = commit.getFullMessage();
            final int error = validateCommitMessage(commitMessage);

            if (error != 0) {
                final String commitId = commit.getId().getName();

                assertWithMessage(
                        getInvalidCommitMessageFormattingError(commitId, commitMessage) + error)
                        .fail();
            }
        }
    }

    private static int validateCommitMessage(String commitMessage) {
        final String message = commitMessage.replace("\r", "").replace("\n", "");
        final String trimRight = commitMessage.replaceAll("[\\r\\n]+$", "");
        final int result;

        if (message.matches(REVERT_COMMIT_MESSAGE_REGEX_PATTERN)) {
            // revert commits are excluded from validation
            result = 0;
        }
        else if (!ACCEPTED_COMMIT_MESSAGE_PATTERN.matcher(message).matches()) {
            // improper prefix
            result = 1;
        }
        else if (!trimRight.equals(message)) {
            // single-line of text (multiple new lines are allowed on end because of
            // git (1 new line) and GitHub's web ui (2 new lines))
            result = 2;
        }
        else if (INVALID_POSTFIX_PATTERN.matcher(message).matches()) {
            // improper postfix
            result = 3;
        }
        else if (message.length() > 200) {
            // commit message has more than 200 characters
            result = 4;
        }
        else {
            result = 0;
        }

        return result;
    }

    private static List<RevCommit> getCommitsToCheck() throws Exception {
        Assumptions.assumeTrue(new File(".git").exists(),
            "Project is not a git repository (likely a zip download), skipping commit validation");
        final List<RevCommit> commits;
        try (Repository repo = new FileRepositoryBuilder().findGitDir().build()) {
            final RevCommitsPair revCommitsPair = resolveRevCommitsPair(repo);
            if (COMMITS_RESOLUTION_MODE == CommitsResolutionMode.BY_COUNTER) {
                commits = getCommitsByCounter(revCommitsPair.first());
                commits.addAll(getCommitsByCounter(revCommitsPair.second()));
            }
            else {
                commits = getCommitsByLastCommitAuthor(revCommitsPair.first());
                commits.addAll(getCommitsByLastCommitAuthor(revCommitsPair.second()));
            }
        }
        return commits;
    }

    private static List<RevCommit> filterValidCommits(List<RevCommit> revCommits) {
        final List<RevCommit> filteredCommits = new ArrayList<>();
        for (RevCommit commit : revCommits) {
            final String commitAuthor = commit.getAuthorIdent().getName();
            if (!USERS_EXCLUDED_FROM_VALIDATION.contains(commitAuthor)) {
                filteredCommits.add(commit);
            }
        }
        return filteredCommits;
    }

    private static RevCommitsPair resolveRevCommitsPair(Repository repo) {
        RevCommitsPair revCommitIteratorPair;

        try (RevWalk revWalk = new RevWalk(repo);
             Git git = new Git(repo)) {
            final Iterator<RevCommit> first;
            final Iterator<RevCommit> second;
            final ObjectId headId = repo.resolve(Constants.HEAD);
            final RevCommit headCommit = revWalk.parseCommit(headId);

            if (isMergeCommit(headCommit)) {
                final RevCommit firstParent = headCommit.getParent(0);
                final RevCommit secondParent = headCommit.getParent(1);
                first = git.log().add(firstParent).call().iterator();
                second = git.log().add(secondParent).call().iterator();
            }
            else {
                first = git.log().call().iterator();
                second = Collections.emptyIterator();
            }

            revCommitIteratorPair =
                    new RevCommitsPair(new OmitMergeCommitsIterator(first),
                            new OmitMergeCommitsIterator(second));
        }
        catch (GitAPIException | IOException ignored) {
            revCommitIteratorPair = new RevCommitsPair();
        }

        return revCommitIteratorPair;
    }

    private static boolean isMergeCommit(RevCommit currentCommit) {
        return currentCommit.getParentCount() > 1;
    }

    private static List<RevCommit> getCommitsByCounter(
            Iterator<RevCommit> previousCommitsIterator) {
        final Spliterator<RevCommit> spliterator =
            Spliterators.spliteratorUnknownSize(previousCommitsIterator, Spliterator.ORDERED);
        return StreamSupport.stream(spliterator, false).limit(PREVIOUS_COMMITS_TO_CHECK_COUNT)
            .toList();
    }

    private static List<RevCommit> getCommitsByLastCommitAuthor(
            Iterator<RevCommit> previousCommitsIterator) {
        final List<RevCommit> commits = new ArrayList<>();

        if (previousCommitsIterator.hasNext()) {
            final RevCommit lastCommit = previousCommitsIterator.next();
            final String lastCommitAuthor = lastCommit.getAuthorIdent().getName();
            commits.add(lastCommit);

            boolean wasLastCheckedCommitAuthorSameAsLastCommit = true;
            while (wasLastCheckedCommitAuthorSameAsLastCommit
                    && previousCommitsIterator.hasNext()) {
                final RevCommit currentCommit = previousCommitsIterator.next();
                final String currentCommitAuthor = currentCommit.getAuthorIdent().getName();
                if (currentCommitAuthor.equals(lastCommitAuthor)) {
                    commits.add(currentCommit);
                }
                else {
                    wasLastCheckedCommitAuthorSameAsLastCommit = false;
                }
            }
        }

        return commits;
    }

    private static String getRulesForCommitMessageFormatting() {
        final String template =
            """
            Proper commit message should adhere to the following rules:
                1) Must match one of the following patterns:
                    %s
                    %s
                    %s
                2) It contains only one line of text
                3) Must not end with a period, space, or tab
                4) Commit message should be less than or equal to 200 characters

            The rule broken was: \
            """;
        return String.format(Locale.ROOT, template,
                ISSUE_COMMIT_MESSAGE_REGEX_PATTERN,
                PR_COMMIT_MESSAGE_REGEX_PATTERN,
                OTHER_COMMIT_MESSAGE_REGEX_PATTERN);
    }

    private static String getInvalidCommitMessageFormattingError(String commitId,
            String commitMessage) {
        return "Commit " + commitId + " message: \""
                + commitMessage.replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t")
                + "\" is invalid\n" + getRulesForCommitMessageFormatting();
    }

    private enum CommitsResolutionMode {

        BY_COUNTER,
        BY_LAST_COMMIT_AUTHOR,

    }

    /**
     * Pair of rev commits for testing.
     *
     * @param first First iterator of rev commits.
     * @param second Second iterator of rev commits.
     */
    private record RevCommitsPair(Iterator<RevCommit> first, Iterator<RevCommit> second) {

        private RevCommitsPair() {
            this(Collections.emptyIterator(), Collections.emptyIterator());
        }

    }

    private record OmitMergeCommitsIterator(Iterator<RevCommit>
                                            revCommitIterator) implements Iterator<RevCommit> {

        @Override
        public boolean hasNext() {
            return revCommitIterator.hasNext();
        }

        @Override
        public RevCommit next() {
            RevCommit currentCommit = revCommitIterator.next();
            while (isMergeCommit(currentCommit)) {
                currentCommit = revCommitIterator.next();
            }
            return currentCommit;
        }

    }

}
