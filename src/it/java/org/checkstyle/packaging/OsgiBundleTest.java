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

package org.checkstyle.packaging;

import static com.google.common.truth.Truth.assertWithMessage;

import java.nio.file.Path;
import java.util.Map;

import org.eclipse.osgi.launch.EquinoxFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.osgi.framework.Bundle;
import org.osgi.framework.Constants;
import org.osgi.framework.launch.Framework;
import org.osgi.framework.wiring.BundleWiring;

public class OsgiBundleTest {

    /**
     * Verifies that Equinox can start the packaged bundle and load Checkstyle from it.
     *
     * @param storage the isolated framework storage directory
     * @throws Exception if the framework cannot start or load the bundle
     */
    @Test
    public void testPackagedBundleStarts(@TempDir Path storage) throws Exception {
        final Framework framework = new EquinoxFactory().newFramework(
                Map.of(Constants.FRAMEWORK_STORAGE, storage.toString()));
        framework.start();
        try {
            final String artifact = System.getProperty("checkstyle.osgi.bundle");
            final Bundle bundle = framework.getBundleContext()
                    .installBundle(Path.of(artifact).toUri().toString());
            bundle.start();
            assertWithMessage("Bundle did not start")
                    .that(bundle.getState())
                    .isEqualTo(Bundle.ACTIVE);
            assertWithMessage("Checker did not load from the installed bundle")
                    .that(bundle.loadClass("com.puppycrawl.tools.checkstyle.Checker")
                            .getClassLoader())
                    .isSameInstanceAs(bundle.adapt(BundleWiring.class).getClassLoader());
        }
        finally {
            framework.stop();
            framework.waitForStop(10_000);
        }
    }

}
