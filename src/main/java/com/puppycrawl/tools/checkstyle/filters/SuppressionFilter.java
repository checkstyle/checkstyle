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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.ExternalResourceHolder;
import com.puppycrawl.tools.checkstyle.api.Filter;
import com.puppycrawl.tools.checkstyle.api.FilterSet;
import com.puppycrawl.tools.checkstyle.api.MessageDispatcher;
import com.puppycrawl.tools.checkstyle.api.ReportingFilter;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.FilterUtil;
import com.puppycrawl.tools.checkstyle.utils.UnmodifiableCollectionUtil;

/**
 * <div>
 * Filter {@code SuppressionFilter} rejects audit events for Check violations according to a
 * <a href="https://checkstyle.org/dtds/suppressions_1_2.dtd">suppressions XML document</a>
 * in a file. If there is no configured suppressions file or the optional is set to true and
 * suppressions file was not found the Filter accepts all audit events.
 * </div>
 *
 * <p>
 * Notes:
 * A <a href="https://checkstyle.org/dtds/suppressions_1_2.dtd">suppressions XML document</a>
 * contains a set of {@code suppress} elements, where each {@code suppress}
 * element can have the following attributes:
 * </p>
 * <ul>
 * <li>
 * {@code files} - a <a href="https://checkstyle.org/property-types.html#Pattern">
 * Pattern</a> matched against the file name associated with an audit event.
 * It is optional. If unmatched, all Unix path separators (/)
 * are converted to Windows separators (\) and retried.
 * </li>
 * <li>
 * {@code checks} - a <a href="https://checkstyle.org/property-types.html#Pattern">
 * Pattern</a> matched against the name of the check associated with an audit event.
 * Optional as long as {@code id} or {@code message} is specified.
 * </li>
 * <li>
 * {@code message} - a <a href="https://checkstyle.org/property-types.html#Pattern">
 * Pattern</a> matched against the message of the check associated with an audit event.
 * Optional as long as {@code checks} or {@code id} is specified.
 * </li>
 * <li>
 * {@code id} - a <a href="https://checkstyle.org/property-types.html#String">String</a>
 * matched against the <a href="https://checkstyle.org/config.html#Id">check id</a>
 * associated with an audit event.
 * Optional as long as {@code checks} or {@code message} is specified.
 * </li>
 * <li>
 * {@code lines} - a comma-separated list of values, where each value is an
 * <a href="https://checkstyle.org/property-types.html#int">int</a>
 * or a range of integers denoted by integer-integer.
 * It is optional.
 * </li>
 * <li>
 * {@code columns} - a comma-separated list of values, where each value is an
 * <a href="https://checkstyle.org/property-types.html#int">int</a>
 * or a range of integers denoted by integer-integer.
 * It is optional.
 * </li>
 * </ul>
 *
 * <p>
 * Each audit event is checked against each {@code suppress} element.
 * It is suppressed if all specified attributes match against the audit event.
 * </p>
 *
 * <p>
 * ATTENTION: filtering by message is dependent on runtime locale.
 * If project is running in different languages it is better to avoid filtering by message.
 * </p>
 *
 * <p>
 * You can download template of empty suppression filter
 * <a href="https://checkstyle.org/files/suppressions_none.xml">here</a>.
 * </p>
 *
 * <p>
 * Location of the file defined in {@code file} property is checked in the following order:
 * </p>
 * <ol>
 * <li>
 * as a filesystem location
 * </li>
 * <li>
 * if no file found, and the location starts with either {@code http://} or {@code https://},
 * then it is interpreted as a URL
 * </li>
 * <li>
 * if no file found, then passed to the {@code ClassLoader.getResource()} method.
 * </li>
 * </ol>
 *
 * <p>
 * SuppressionFilter can suppress Checks that have Treewalker or Checker as parent module.
 * </p>
 *
 * <p>
 * When {@code reportUnused} is {@code true}, each {@code suppress} element that did not suppress
 * any violation is reported, at the line and column where its start tag ends, once all files are
 * processed. A {@code suppress} element that comes from an external entity is reported in the file
 * of that entity.
 * A {@code suppress} element that repeats an earlier one is reported too, but not one that
 * comes again from an external entity that is included more than once. The reports are not
 * passed to the filters, so no suppression can hide them, and they have the severity set by the
 * {@code severity} property. Do not set {@code severity} to {@code ignore}: the command line
 * leaves out every module with that severity unless option {@code -E} is given, so the whole
 * filter and all its suppressions would be left out. Set {@code reportUnused} to {@code false}
 * to turn the reports off.
 * Use it only when the suppressions file belongs to the audited project and all its files are
 * audited in one run: a suppressions file shared by several projects, a run over part of the files,
 * or files skipped by the cache file give false reports. A violation that another filter of
 * {@code Checker} suppresses may not reach this filter, so a {@code suppress} element for it can
 * also be reported. The same happens for a violation that a filter of {@code TreeWalker}
 * suppresses, or that its check reports with the {@code ignore} severity, as such violations never
 * reach this filter. Unused suppressions are reported only for a suppressions file on the file
 * system, given as a path or a {@code file:} URL, not for another URL or a classpath resource.
 * Nothing is reported for a run in which a file could not be processed, because the
 * violations of that file are not known.
 * </p>
 *
 * @since 3.2
 */
public class SuppressionFilter
        extends AbstractAutomaticBean
        implements Filter, ReportingFilter, ExternalResourceHolder {

    /** A key is pointing to the warning message text in "messages.properties" file. */
    public static final String MSG_KEY_UNUSED = "unused.suppression";

    /** The URI scheme of a file on the file system. */
    private static final String FILE_SCHEME = "file";

    /**
     * The ASCII characters that a URI does not allow but the parser accepts in a
     * {@code file:} URL, such as braces. They are quoted before the URL is read as a URI.
     */
    private static final String ILLEGAL_URI_CHARACTERS = "{}[]|\\^`<> \"";

    /** Name of the resource bundle with the messages of the filters. */
    private static final String MESSAGE_BUNDLE =
        "com.puppycrawl.tools.checkstyle.filters.messages";

    /** Set of individual suppresses. */
    private final FilterSet filters = new FilterSet();
    /** The individual suppresses with their locations, in the order of the file. */
    private final List<SuppressLocation> suppressLocations =
        new ArrayList<>();
    /** Locations of the suppresses that repeat an earlier suppress. */
    private final List<SuppressLocation> repeatedLocations =
        new ArrayList<>();
    /** Individual suppresses that suppressed at least one violation. */
    private final Set<Filter> usedSuppressions = new HashSet<>();
    /** Specify the location of the <em>suppressions XML document</em> file. */
    private String file;
    /**
     * Control what to do when the file is not existing. If {@code optional} is
     * set to {@code false} the file must exist, or else it ends with error.
     * On the other hand if optional is {@code true} and file is not found,
     * the filter accept all audit events.
     */
    private boolean optional;
    /**
     * Control whether to report the {@code suppress} elements that did not suppress
     * any violation when all files are processed.
     */
    private boolean reportUnused;
    /**
     * Specify the severity level of the reported unused suppressions. Do not use
     * {@code ignore}, which makes the command line leave out the whole filter.
     */
    private SeverityLevel severity = SeverityLevel.ERROR;

    /**
     * Creates a new {@code SuppressionFilter} instance.
     */
    public SuppressionFilter() {
        // no code by default
    }

    /**
     * Setter to specify the location of the <em>suppressions XML document</em> file.
     *
     * @param fileName name of the suppressions file.
     * @since 3.2
     */
    public void setFile(String fileName) {
        file = fileName;
    }

    /**
     * Setter to control what to do when the file is not existing.
     * If {@code optional} is set to {@code false} the file must exist, or else
     * it ends with error. On the other hand if optional is {@code true}
     * and file is not found, the filter accept all audit events.
     *
     * @param optional tells if config file existence is optional.
     * @since 6.15
     */
    public void setOptional(boolean optional) {
        this.optional = optional;
    }

    /**
     * Setter to control whether to report the {@code suppress} elements that did not
     * suppress any violation when all files are processed.
     *
     * @param reportUnused whether to report unused suppressions.
     * @since 14.6.0
     */
    public void setReportUnused(boolean reportUnused) {
        this.reportUnused = reportUnused;
    }

    /**
     * Setter to specify the severity level of the reported unused suppressions. Do not use
     * {@code ignore}, which makes the command line leave out the whole filter.
     *
     * @param severity the severity level of the reported unused suppressions.
     * @since 14.6.0
     */
    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    /**
     * Checks the event against the individual suppresses. When unused suppressions are
     * reported, every suppress is checked and each one that suppresses the event is
     * recorded, so that a suppress is not reported as unused only because another
     * suppress also matches the event.
     *
     * @param event the audit event.
     * @return true if no individual suppress suppresses the event.
     */
    @Override
    public boolean accept(AuditEvent event) {
        boolean accepted = true;
        if (reportUnused) {
            for (final Filter suppression : filters.getFilters()) {
                if (!suppression.accept(event)) {
                    usedSuppressions.add(suppression);
                    accepted = false;
                }
            }
        }
        else {
            accepted = filters.accept(event);
        }
        return accepted;
    }

    /**
     * Forgets which suppressions were used in an earlier run, keeping the loaded suppressions.
     */
    @Override
    public void beginProcessing() {
        usedSuppressions.clear();
    }

    @Override
    public void finishProcessing(MessageDispatcher dispatcher) {
        if (reportUnused && file != null && isLocalFile(file)) {
            reportUnusedSuppressions(dispatcher);
        }
    }

    /**
     * Checks whether the suppressions file is a file on the file system, given either as
     * a path or as a {@code file:} URL.
     *
     * @param fileName the location of the suppressions file.
     * @return {@code false} for another URL or a classpath resource.
     */
    private static boolean isLocalFile(String fileName) {
        boolean localFile = false;
        if (CommonUtil.getWebOrFileProtocolUri(fileName) == null) {
            try {
                localFile = Files.isRegularFile(Path.of(fileName));
            }
            catch (IllegalArgumentException ignored) {
                // not a path on this file system, for example a classpath resource on Windows
            }
        }
        else {
            localFile = getFileUrlPath(fileName).filter(Files::isRegularFile).isPresent();
        }
        return localFile;
    }

    /**
     * Gets the path that a {@code file:} URL names: the location of the suppressions file,
     * or the system identifier that the parser reported for the document a suppress comes
     * from, which is another file for a suppress that comes from an external entity.
     * The URL may be relative, such as {@code file:suppressions.xml}, which names a path
     * relative to the current directory, and it may contain characters that a URI does
     * not allow, such as braces, as the parser accepts them.
     *
     * @param url the URL.
     * @return the absolute path, or empty for a URL that is not a {@code file:} URL or does
     *     not name a path on this file system.
     */
    private static Optional<Path> getFileUrlPath(String url) {
        Optional<Path> path = Optional.empty();
        try {
            final URI uri = URI.create(quoteIllegalCharacters(url));
            if (FILE_SCHEME.equalsIgnoreCase(uri.getScheme())) {
                final Path filePath;
                if (uri.isOpaque()) {
                    filePath = Path.of(uri.getSchemeSpecificPart());
                }
                else {
                    filePath = Path.of(uri);
                }
                path = Optional.of(filePath.toAbsolutePath());
            }
        }
        catch (IllegalArgumentException ignored) {
            // not a URL, or a file URL that names no path on this file system, for example
            // one with a host name on a file system that has no network paths
        }
        return path;
    }

    /**
     * Quotes the ASCII characters that a URI does not allow, keeping the characters that
     * are already quoted.
     *
     * @param url the URL.
     * @return the URL with those characters quoted.
     */
    private static String quoteIllegalCharacters(String url) {
        final int length = url.length();
        final StringBuilder quoted = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            final char character = url.charAt(index);
            if (ILLEGAL_URI_CHARACTERS.indexOf(character) >= 0) {
                quoted.append(String.format(Locale.ROOT, "%%%02X", (int) character));
            }
            else {
                quoted.append(character);
            }
        }
        return quoted.toString();
    }

    /**
     * Reports each individual suppress that did not suppress any violation, at its
     * line and column in the file it comes from. A suppress that repeats an earlier one
     * is reported too, because the earlier one already suppresses its violations.
     *
     * @param dispatcher the dispatcher to report the violations to.
     */
    private void reportUnusedSuppressions(MessageDispatcher dispatcher) {
        final List<SuppressLocation> unused = new ArrayList<>();
        for (final SuppressLocation location : suppressLocations) {
            if (!usedSuppressions.contains(location.element())) {
                unused.add(location);
            }
        }
        unused.addAll(repeatedLocations);

        final Map<String, SortedSet<Violation>> violationsByFile = new TreeMap<>();
        for (final SuppressLocation location : unused) {
            getFileUrlPath(location.systemId()).ifPresent(path -> {
                violationsByFile.computeIfAbsent(path.toString(), key -> new TreeSet<>())
                    .add(createUnusedViolation(location));
            });
        }
        violationsByFile.forEach((fileName, violations) -> {
            dispatcher.fireFileStarted(fileName);
            dispatcher.fireErrors(fileName, violations);
            dispatcher.fireFileFinished(fileName);
        });
    }

    /**
     * Creates the violation for an unused suppress at its location.
     *
     * @param location the location of the suppress.
     * @return the violation.
     */
    private Violation createUnusedViolation(SuppressLocation location) {
        return new Violation(location.line(), location.column(), MESSAGE_BUNDLE,
            MSG_KEY_UNUSED, CommonUtil.EMPTY_OBJECT_ARRAY, severity, null, getClass(), null);
    }

    @Override
    protected void finishLocalSetup() throws CheckstyleException {
        if (file != null && (!optional || FilterUtil.isFileExists(file))) {
            final List<SuppressLocation> loaded =
                SuppressionsLoader.loadSuppressLocations(file);
            final Map<Filter, SuppressLocation> firstLocations = new HashMap<>();
            for (final SuppressLocation location : loaded) {
                final SuppressFilterElement element = location.element();
                final SuppressLocation first = firstLocations.putIfAbsent(element, location);
                if (first == null) {
                    filters.addFilter(element);
                    suppressLocations.add(location);
                }
                // an external entity that is included more than once gives the same
                // suppress at the same place, which is not a repeat that can be removed
                else if (!first.equals(location)) {
                    repeatedLocations.add(location);
                }
            }
        }
    }

    @Override
    public Set<String> getExternalResourceLocations() {
        return UnmodifiableCollectionUtil.singleton(file);
    }

}
