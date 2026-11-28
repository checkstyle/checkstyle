# Accessibility

Checkstyle is an open-source development tool that helps programmers write Java
code that adheres to a coding standard. We want everyone, including developers
and contributors who use assistive technologies, keyboard-only navigation, or
custom display settings, to be able to read our documentation, run Checkstyle,
and contribute to the project.

This document outlines our accessibility goals, contributor expectations, how
to report barriers, and known limitations across the
[Checkstyle website][website], [command-line interface (CLI)][cmdline], and
Abstract Syntax Tree (AST) GUI viewer.

## Priorities

We aim to make our documentation website and tools as usable as possible. For
the [Checkstyle documentation website][website], we treat WCAG 2.1 Level AA as
an **aspirational goal** rather than a verified conformance claim, because the
site has not undergone a formal accessibility audit.

Our primary focus areas are:

- **Documentation readability:** Clear heading structure, descriptive link
  text, accessible tables, and readable code examples.
- **Keyboard navigation:** Ensuring documentation pages, navigation menus, and
  search controls work without a mouse.
- **Screen reader compatibility:** Using semantic HTML and meaningful
  alternative text for diagrams and images.
- **Clear CLI output:** Keeping command-line output, error messages, and
  reports (`-f plain`, `xml`, and `sarif`) structured and easy for screen
  readers and terminal tools to parse.

## Contributor expectations

When contributing changes that affect the documentation website, CLI output, or
GUI viewer, please follow the [Contributing Guide][contributing] and keep these
practices in mind:

- **Use semantic markup:** In website source files
  (`src/site/xdoc/**/*.xml.template`) and Markdown files, use heading levels in
  order, avoid tables for layout, and write descriptive link text instead of
  "click here".
- **Provide text alternatives:** Add concise `alt` text to new images and
  diagrams.
- **Check keyboard access:** If you change website templates, CSS, or
  interactive elements, verify that all controls can be reached and activated
  using only a keyboard.
- **Keep CLI output clear:** Avoid relying only on color or visual formatting
  to convey meaning in terminal output.
- **Include testing notes:** When opening a [pull request][pulls] with
  user-facing changes, briefly note how you checked readability or keyboard
  usability (for example, building the site locally with `./mvnw` and tabbing
  through the changed page).

## Reporting accessibility issues

If you encounter a barrier while using Checkstyle or its documentation, please
report it by opening a [new GitHub issue][new-issue].

To help us understand and fix the problem, please include as much of the
following as you feel comfortable sharing:

- What you were trying to do (for example, searching for a Checkstyle module or
  reading a report).
- The page URL, CLI command, or tool component where the issue occurred.
- What happened compared to what you expected to happen.
- Your operating system, browser, terminal, or assistive technology (such as
  NVDA, VoiceOver, or JAWS).

Screenshots or screen recordings are optional, and you never need to disclose a
disability to report an issue or ask for help.

### Severity

Checkstyle does not use separate severity labels on GitHub issues. During
triage, maintainers informally weigh how strongly a barrier affects a user's
ability to complete a task (reporters do not need to assign a level):

- **Blocking:** Prevents completing a core task with no practical workaround
  (for example, a documentation page or CLI output that a screen reader cannot
  read).
- **High:** Makes a core task much harder or requires a difficult workaround
  (for example, keyboard focus getting trapped in a navigation menu).
- **Medium:** Causes friction or confusion, but a straightforward workaround
  exists (for example, missing `alt` text on a diagram or low contrast on
  secondary text).
- **Low:** Minor polish issues that do not block comprehension or navigation.

### How we respond

Checkstyle is maintained by volunteers, so response times depend on maintainer
availability. When you report an accessibility issue, you can expect:

- **Acknowledgement and triage:** A maintainer will review the issue, ask
  clarifying questions if needed, and apply standard repository labels.
- **Workarounds:** Where possible, we will share an immediate workaround (such
  as a CLI flag or raw documentation file on GitHub) while a fix is developed.
- **Updates and verification:** Progress is tracked publicly on the
  [GitHub issue][issues]. When a pull request is opened to fix the barrier, we
  welcome the reporter to test the change and confirm that it resolves the
  issue.

## Ownership and maintenance

Accessibility practices and this document are maintained by the
[Checkstyle core maintainers][team] on [GitHub][repo]. Maintainers triage
accessibility reports, review user-facing pull requests for obvious barriers,
and update this document when the website or tools change.

We review this document periodically during major documentation or UI updates.
If maintainer responsibilities shift, ownership transfers alongside general
repository maintainership.

## Supported environments

Checkstyle is used across a wide range of environments:

- **Command-line interface (CLI):** Supported on Linux, macOS, and Windows
  terminals running a supported Java version.
- **Documentation website ([checkstyle.org][website]):** Intended to work in
  current versions of major desktop and mobile browsers (Chrome, Firefox,
  Safari, and Edge).
- **AST GUI Viewer:** Built with Java Swing and supported on desktop operating
  systems running a supported JDK.

Full compatibility across every combination of browser, operating system, and
assistive technology (such as screen readers, voice control tools, or
magnifiers) has not yet been evaluated.

## Known limitations

Known accessibility barriers and workarounds currently include:

- **No native dark mode or high-contrast theme on the website:** The
  documentation site currently uses a fixed light theme, which can cause eye
  strain or readability issues for users who rely on dark mode or high-contrast
  settings. This is tracked in [issue #21434][issue-21434]. *Workaround:* Use
  your browser's built-in reader mode, OS high-contrast settings, or a
  dark-mode browser extension.
- **Limited assistive technology support in the Java Swing AST GUI viewer:**
  The visual AST tree viewer relies on standard Java Swing components, which
  can have inconsistent keyboard navigation and screen reader support depending
  on the operating system and JDK. *Workaround:* Use the
  [Checkstyle CLI][cmdline] with the `-t`, `-T`, `-j`, or `-J` flags to output
  the syntax or Javadoc parse tree as plain text in your terminal.

## Feedback and improvements

If you have suggestions for improving this document or our accessibility
practices, please start a conversation in [GitHub Discussions][discussions] or
open a [pull request][pulls] against `ACCESSIBILITY.md`.

For active accessibility barriers, please use the
[GitHub issue tracker][new-issue] described above.

[cmdline]: https://checkstyle.org/cmdline.html
[contributing]:
https://github.com/checkstyle/checkstyle/blob/master/.github/CONTRIBUTING.md
[discussions]: https://github.com/checkstyle/checkstyle/discussions
[issue-21434]: https://github.com/checkstyle/checkstyle/issues/21434
[issues]: https://github.com/checkstyle/checkstyle/issues
[new-issue]: https://github.com/checkstyle/checkstyle/issues/new/choose
[pulls]: https://github.com/checkstyle/checkstyle/pulls
[repo]: https://github.com/checkstyle/checkstyle
[team]: https://checkstyle.org/team.html
[website]: https://checkstyle.org/
