# Accessibility

Checkstyle is an open-source development tool that helps programmers write Java code that adheres to a coding standard. We want everyone—including developers and contributors who use assistive technologies, keyboard-only navigation, or custom display settings—to be able to read our documentation, run Checkstyle, and contribute to the project.

This document outlines our accessibility goals, what we expect from contributors, how to report barriers, and known limitations across the [Checkstyle website](https://checkstyle.org/), command-line interface (CLI), and AST GUI viewer.

## Priorities

We aim to make our documentation website and tools as usable as possible. For the [Checkstyle documentation website](https://checkstyle.org/), we treat WCAG 2.1 Level AA as an **aspirational goal** rather than a verified conformance claim, as the site has not undergone a formal accessibility audit.

Our primary focus areas are:

* **Documentation readability:** Clear heading structure, descriptive link text, accessible tables, and readable code examples.
* **Keyboard navigation:** Ensuring documentation pages, navigation menus, and search controls can be used without a mouse.
* **Screen reader compatibility:** Using semantic HTML and meaningful alternative text for diagrams or images.
* **Clear CLI output:** Keeping command-line output, error messages, and reports plain, structured, and easy for screen readers or terminal tools to parse.

## Contributor expectations

When contributing changes that affect the documentation website, CLI output, or GUI viewer, please follow the [Contributing Guide](https://github.com/checkstyle/checkstyle/blob/master/CONTRIBUTING.md) and keep these practices in mind:

* **Use semantic markup:** In xdoc/Markdown documentation files, use proper heading levels in order, avoid using tables solely for layout, and write descriptive link text instead of "click here."
* **Provide text alternatives:** Add concise `alt` text to any new images or diagrams.
* **Check keyboard access:** If you modify website templates, CSS, or interactive components, verify that all controls can be reached and activated using only a keyboard.
* **Keep CLI output clear:** Avoid relying solely on color or visual formatting to convey meaning in terminal output.
* **Include testing notes:** When opening a [pull request](https://github.com/checkstyle/checkstyle/pulls) with user-facing changes, briefly note how you verified readability or keyboard usability (for example, building the site locally with Maven and tabbing through the changed page).

## Reporting accessibility issues

If you encounter a barrier while using Checkstyle or its documentation, please report it by opening a [new GitHub issue](https://github.com/checkstyle/checkstyle/issues/new/choose).

To help us understand and fix the problem, please include as much of the following as you feel comfortable sharing:

* What you were trying to do (for example, searching for a Checkstyle module or reading a report).
* The page URL, CLI command, or tool component where the issue occurred.
* What happened versus what you expected to happen.
* Your operating system, browser, terminal, or assistive technology (such as NVDA, VoiceOver, or JAWS).

Screenshots or screen recordings are optional, and you never need to disclose a disability to report an issue or ask for help.

### Severity

Maintainers assign severity during triage based on how strongly a barrier affects a user's ability to complete a task (reporters do not need to assign a level):

* **Blocking:** Prevents a user from completing a core task with no practical workaround (for example, a documentation page or CLI output that is completely unreadable by a screen reader).
* **High:** Makes a core task significantly harder or requires a difficult workaround (for example, keyboard focus getting trapped in a navigation menu).
* **Medium:** Causes friction or confusion, but a straightforward workaround exists (for example, missing `alt` text on a supplementary diagram or poor color contrast on secondary text).
* **Low:** Minor polish issues that do not block comprehension or navigation.

### How we respond

Checkstyle is maintained by volunteers, so response times vary depending on maintainer availability. When you report an accessibility issue, you can expect:

* **Acknowledgement and triage:** A maintainer will review the issue, ask clarifying questions if needed, and label it appropriately.
* **Workarounds:** Where possible, we will share an immediate workaround (such as an equivalent CLI flag or raw documentation file on GitHub) while a permanent fix is being developed.
* **Updates and verification:** Progress is tracked publicly on the [GitHub issue](https://github.com/checkstyle/checkstyle/issues). When a pull request is opened to fix the barrier, we welcome the reporter to test the change and confirm that it resolves the issue.

## Ownership and maintenance

Accessibility practices and this document are maintained by the Checkstyle core maintainers on [GitHub](https://github.com/checkstyle/checkstyle). Maintainers are responsible for triaging accessibility reports, reviewing user-facing pull requests for obvious barriers, and updating this statement when the website or tools change.

We review this document periodically—at least once a year or during major documentation and UI updates. If maintainer responsibilities shift, ownership transfers alongside general repository maintainership.

## Supported environments

Checkstyle is used across a wide range of setups:

* **Command-line interface (CLI):** Supported on Linux, macOS, and Windows terminals running a supported Java version.
* **Documentation website ([checkstyle.org](https://checkstyle.org/)):** Intended to work in current versions of major desktop and mobile browsers (Chrome, Firefox, Safari, Edge).
* **AST GUI Viewer:** Built with Java Swing and supported on desktop operating systems running a supported JDK.

Because Checkstyle has not been formally audited across specific browser and assistive technology combinations, full compatibility with every screen reader, voice control tool, or magnifier has not yet been verified.

## Known limitations

We have not yet conducted a formal third-party accessibility audit. Known barriers currently include:

* **No native dark mode or high-contrast theme on the website:** The documentation site currently uses a fixed light theme, which can cause eye strain or readability issues for users who rely on dark mode or high-contrast settings. This is tracked in [issue #21434](https://github.com/checkstyle/checkstyle/issues/21434). *Workaround:* Use your browser's built-in reader mode, OS high-contrast settings, or a dark-mode browser extension.
* **Limited assistive technology support in the Java Swing AST GUI viewer:** The visual AST tree viewer relies on standard Java Swing components, which can have inconsistent keyboard navigation and screen reader support depending on the operating system and JDK. *Workaround:* Use the Checkstyle CLI with the `-t`, `-T`, or `-J` flags to output the AST as plain text in your terminal.

## Feedback and improvements

If you have suggestions for improving this document or our accessibility practices, please start a conversation in [GitHub Discussions](https://github.com/checkstyle/checkstyle/discussions) or open a [pull request](https://github.com/checkstyle/checkstyle/pulls) directly against `ACCESSIBILITY.md`.

For active accessibility barriers, please use the [GitHub issue tracker](https://github.com/checkstyle/checkstyle/issues/new/choose) described above.
