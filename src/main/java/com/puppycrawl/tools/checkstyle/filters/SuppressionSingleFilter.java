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

package com.puppycrawl.tools.checkstyle.filters;

import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.api.Filter;
import com.puppycrawl.tools.checkstyle.api.MessageDispatcher;
import com.puppycrawl.tools.checkstyle.api.ReportingFilter;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

/**
 * <div>
 * Filter {@code SuppressionSingleFilter} suppresses audit events for Checks violations in the
 * specified file, class, checks, message, module id, lines, and columns.
 * </div>
 *
 * <p>
 * Rationale: To allow users to use suppressions configured in the same config as other modules.
 * {@code SuppressionFilter} and {@code SuppressionXpathFilter} require a separate file.
 * </p>
 *
 * <p>
 * Advice: If checkstyle configuration is used for several projects, single suppressions on common
 * files/folders is better to put in checkstyle configuration as common rule. All suppression that
 * are for specific file names is better to keep in project specific config file.
 * </p>
 *
 * <p>
 * Attention: This filter only supports single suppression, and will need multiple instances if
 * users wants to suppress multiple violations.
 * </p>
 *
 * <p>
 * Notes:
 * {@code SuppressionSingleFilter} can suppress Checks that have {@code Treewalker} or
 * {@code Checker} as parent module.
 * </p>
 *
 * <p>
 * When {@code reportUnused} is {@code true} and the filter did not suppress any violation, it is
 * reported once all files are processed, at the line of its {@code module} element in the
 * configuration file. The report is not passed to the filters, so no suppression can hide it, and
 * it has the severity set by the {@code severity} property.
 * Use it only when the configuration belongs to the audited project and all its files are audited
 * in one run: a configuration shared by several projects, a run over part of the files, or files
 * skipped by the cache file give false reports. A violation that another filter of
 * {@code Checker} suppresses may not reach this filter, so the filter can also be reported.
 * It is reported only for a configuration loaded from a file on the file system, not from a URL
 * or from inside a jar, and the line is the one where the start tag of the {@code module} element
 * ends in the configuration that was loaded, which can be a copy made by a build tool.
 * </p>
 *
 * @since 8.23
 */
public class SuppressionSingleFilter extends AbstractAutomaticBean
        implements Filter, ReportingFilter {

    /** A key is pointing to the warning message text in "messages.properties" file. */
    public static final String MSG_KEY_UNUSED = "unused.suppression";

    /** Name of the resource bundle with the messages of the filters. */
    private static final String MESSAGE_BUNDLE =
        "com.puppycrawl.tools.checkstyle.filters.messages";

    /**
     * SuppressFilterElement instance.
     */
    private SuppressFilterElement filter;
    /**
     * Define the RegExp for matching against the file name associated with an audit event.
     */
    private Pattern files;
    /**
     * Define the RegExp for matching against the name of the check associated with an audit event.
     */
    private Pattern checks;
    /**
     * Define the RegExp for matching against the message of the check associated with an audit
     * event.
     */
    private Pattern message;
    /**
     * Specify a string matched against the ID of the check associated with an audit event.
     */
    private String id;
    /**
     * Specify a comma-separated list of values, where each value is an integer or a range of
     * integers denoted by integer-integer.
     */
    private String lines;
    /**
     * Specify a comma-separated list of values, where each value is an integer or a range of
     * integers denoted by integer-integer.
     */
    private String columns;
    /**
     * Control whether to report the filter if it did not suppress any violation when all
     * files are processed.
     */
    private boolean reportUnused;
    /** Specify the severity level of the report of an unused filter. */
    private SeverityLevel severity = SeverityLevel.ERROR;
    /** Whether the filter suppressed at least one violation in the current run. */
    private boolean used;

    /**
     * Creates a new {@code SuppressionSingleFilter} instance.
     */
    public SuppressionSingleFilter() {
        // no code by default
    }

    /**
     * Setter to define the RegExp for matching against the file name associated with an audit
     * event.
     *
     * @param files regular expression for filtered file names
     * @since 8.23
     */
    public void setFiles(Pattern files) {
        this.files = files;
    }

    /**
     * Setter to define the RegExp for matching against the name of the check associated with an
     * audit event.
     * The pattern is matched against the fully qualified class name of the Check.
     *
     * @param checks the name of the check
     * @since 8.23
     */
    public void setChecks(String checks) {
        this.checks = Pattern.compile(checks);
    }

    /**
     * Setter to define the RegExp for matching against the message of the check associated with
     * an audit event.
     *
     * @param message the message of the check
     * @since 8.23
     */
    public void setMessage(Pattern message) {
        this.message = message;
    }

    /**
     * Setter to specify a string matched against the ID of the check associated with an audit
     * event.
     *
     * @param id the ID of the check
     * @since 8.23
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Setter to specify a comma-separated list of values, where each value is an integer or a
     * range of integers denoted by integer-integer.
     *
     * @param lines the lines of the check
     * @since 8.23
     */
    public void setLines(String lines) {
        this.lines = lines;
    }

    /**
     * Setter to specify a comma-separated list of values, where each value is an integer or a
     * range of integers denoted by integer-integer.
     *
     * @param columns the columns of the check
     * @since 8.23
     */
    public void setColumns(String columns) {
        this.columns = columns;
    }

    /**
     * Setter to control whether to report the filter if it did not suppress any violation
     * when all files are processed.
     *
     * @param reportUnused whether to report the filter if it is unused.
     * @since 14.6.0
     */
    public void setReportUnused(boolean reportUnused) {
        this.reportUnused = reportUnused;
    }

    /**
     * Setter to specify the severity level of the report of an unused filter.
     *
     * @param severity the severity level of the report of an unused filter.
     * @since 14.6.0
     */
    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    @Override
    protected void finishLocalSetup() {
        filter = new SuppressFilterElement(files, checks, message, id, lines, columns);
    }

    /**
     * Checks the event against the suppression, and records that the filter was used when
     * it suppresses the event.
     *
     * @param event the audit event.
     * @return true if the suppression does not suppress the event.
     */
    @Override
    public boolean accept(AuditEvent event) {
        final boolean accepted = filter.accept(event);
        if (!accepted) {
            used = true;
        }
        return accepted;
    }

    /**
     * Forgets whether the filter was used in an earlier run.
     */
    @Override
    public void beginProcessing() {
        used = false;
    }

    @Override
    public void finishProcessing(MessageDispatcher dispatcher) {
        if (reportUnused && !used) {
            getModuleLocation().ifPresent(location -> {
                final SortedSet<Violation> violations = new TreeSet<>();
                violations.add(new Violation(location.line(), MESSAGE_BUNDLE, MSG_KEY_UNUSED,
                    CommonUtil.EMPTY_OBJECT_ARRAY, severity, null, getClass(), null));
                final String fileName = location.file().toString();
                dispatcher.fireFileStarted(fileName);
                dispatcher.fireErrors(fileName, violations);
                dispatcher.fireFileFinished(fileName);
            });
        }
    }

    /**
     * Gets where the module element of this filter is, if it was loaded from a file on the
     * file system.
     *
     * @return the absolute path of the configuration file and the line of the module
     *     element, or empty if they are not known.
     */
    private Optional<ModuleLocation> getModuleLocation() {
        Optional<ModuleLocation> moduleLocation = Optional.empty();
        final Configuration configuration = getConfiguration();
        if (configuration instanceof final DefaultConfiguration defaultConfiguration) {
            final Optional<Path> file = getLocalFile(defaultConfiguration.getLocation());
            if (file.isPresent()) {
                moduleLocation = Optional.of(
                    new ModuleLocation(file.get(), defaultConfiguration.getLineNumber()));
            }
        }
        return moduleLocation;
    }

    /**
     * Gets the absolute path of a document from its system identifier, if it is a file
     * on the file system.
     *
     * @param systemId the system identifier of the document, or {@code null}.
     * @return the absolute path, or empty for a URL, a file in a jar or an unknown document.
     */
    private static Optional<Path> getLocalFile(String systemId) {
        Optional<Path> localFile = Optional.empty();
        if (systemId != null) {
            try {
                final URI uri = URI.create(systemId);
                if ("file".equals(uri.getScheme())) {
                    localFile = Optional.of(Path.of(uri));
                }
            }
            catch (IllegalArgumentException ignored) {
                // not a usable file URI, the module location is unknown
            }
        }
        return localFile;
    }

    /**
     * The location of the module element of the filter.
     *
     * @param file the absolute path of the configuration file.
     * @param line the line of the module element.
     */
    private record ModuleLocation(Path file, int line) {
    }

}
