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

package com.puppycrawl.tools.checkstyle.api;

/**
 * Implemented by a {@link Filter} of {@code Checker} that reports violations of its own
 * when all files are processed, for example suppressions that did not suppress any violation.
 */
public interface ReportingFilter {

    /**
     * Called before any file is processed, at the start of every run of {@code Checker},
     * so that the filter can forget what it saw in an earlier run.
     */
    void beginProcessing();

    /**
     * Called when all files are processed. Reports the violations of the filter,
     * if any, to the given dispatcher. It is not called for a run in which a file
     * could not be processed, because the filter did not see all violations of that run.
     *
     * @param dispatcher the dispatcher to report the violations to.
     */
    void finishProcessing(MessageDispatcher dispatcher);

}
