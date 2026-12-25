#!/bin/bash

set -e

# Script requires GITHUB_TOKEN env variable
MENTIONED_ISSUES_GREP_OUTPUT=/tmp/mentioned_issues_grep_output
CLOSED_ISSUES=/tmp/failed_issues
MALFORMED_REFS=/tmp/malformed_refs

# Linked issues that are mentioned in the code
LINKED_ISSUES_MENTIONED=/tmp/linked_issues_mentioned
API_GITHUB_PREFIX="https://api.github.com/repos"
GITHUB_HOST="https://github.com"
MAIN_REPO="checkstyle/checkstyle"
DEFAULT_BRANCH="master"

# These are modified when event is of type pull_request
if [ -n "$PR_HEAD_REPO_NAME" ]; then
  MAIN_REPO=$PR_HEAD_REPO_NAME
  DEFAULT_BRANCH=$GITHUB_HEAD_REF
fi

# collect issues where full link is used, in "until <link>" style comments.
# Pull request links are normalized to the issues form, as the API returns
# the state of a pull request from the issues endpoint as well.
UNTIL_LINK_PATTERN="\b(until|till|til|after)\b:?\s+(<a href=\")?"
UNTIL_LINK_PATTERN+="$GITHUB_HOST/[\w.-]+/[\w.-]+/(issues|pull)/"
grep -i -IPonr "${UNTIL_LINK_PATTERN}\d+" . \
  | sed -e 's/:[a-zA-Z].*[Gg][Ii][Tt][Hh][Uu][Bb]\.[Cc][Oo][Mm]\//:/' -e 's|/pull/|/issues/|' \
  >> $MENTIONED_ISSUES_GREP_OUTPUT

# collect checkstyle issues where only hash sign is used
grep -i -IPonr "\b(until|till|til|after)\b:?\s+#\d+" . \
  | sed 's/:[a-zA-Z].*#/:checkstyle\/checkstyle\/issues\//' >> $MENTIONED_ISSUES_GREP_OUTPUT

# collect malformed references, where the link has no issue number
grep -i -IPonr "${UNTIL_LINK_PATTERN}(?!\d)" . \
  >> $MALFORMED_REFS || true

while IFS= read -r MENTIONED_ISSUES_GREP_OUTPUT_LINE \
      || [ -n "$MENTIONED_ISSUES_GREP_OUTPUT_LINE" ]; do
  ISSUE=${MENTIONED_ISSUES_GREP_OUTPUT_LINE#*[0-9]:}

  FILE_PATH=${MENTIONED_ISSUES_GREP_OUTPUT_LINE%:[0-9]*}
  FILE_PATH=${FILE_PATH:2}

  LINE_NUMBER=${MENTIONED_ISSUES_GREP_OUTPUT_LINE#*:}
  LINE_NUMBER=${LINE_NUMBER%:*}

  LINK="$GITHUB_HOST/$MAIN_REPO/blob/$DEFAULT_BRANCH/$FILE_PATH#L$LINE_NUMBER"

  STATE=$(curl --fail-with-body -s -H \
   "Authorization: token $GITHUB_TOKEN" "$API_GITHUB_PREFIX/$ISSUE" \
   | jq '.state' | xargs)
  if [ "$STATE" = "closed" ]; then
    echo "$LINK" >> $CLOSED_ISSUES
  fi
  if [ -f "$LINKED_ISSUES" ]; then
    while IFS= read -r LINKED_ISSUE || [ -n "$LINKED_ISSUE" ]; do
      if [ "$LINKED_ISSUE" = "$GITHUB_HOST/$ISSUE" ]; then
        echo "$LINK" >> $LINKED_ISSUES_MENTIONED
      fi
    done < "$LINKED_ISSUES"
  fi
done < "$MENTIONED_ISSUES_GREP_OUTPUT"

EXIT_CODE=0

if [ -f "$CLOSED_ISSUES" ]; then
    echo
    echo "Following lines are referencing closed issues."
    echo "Such lines should be removed or the issue should be examined:"
    echo
    cat $CLOSED_ISSUES
    EXIT_CODE=1
fi

if [ -s "$MALFORMED_REFS" ]; then
    echo
    echo "Following lines are referencing issues without a valid issue number."
    echo "Such lines should be fixed to use a full issue link:"
    echo
    cat $MALFORMED_REFS
    EXIT_CODE=1
fi

if [ -f "$LINKED_ISSUES_MENTIONED" ]; then
    echo
    echo "Following lines are referencing to issues linked to this PR."
    echo "Such lines should be removed or the issue should be examined:"
    echo
    cat $LINKED_ISSUES_MENTIONED
    EXIT_CODE=1
fi

exit $EXIT_CODE
