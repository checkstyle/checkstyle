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

package com.puppycrawl.tools.checkstyle;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import com.google.common.base.Splitter;
import com.google.common.io.BaseEncoding;
import com.google.common.io.ByteStreams;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class PropertyCacheFileTest extends AbstractPathTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/propertycachefile";
    }

    /**
     * Verifies the ctor case of {@code PropertyCacheFile}. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testCtor() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    final Object test = new PropertyCacheFile(null, "");
                    assertWithMessage("exception expected but got %s", test).fail();
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("config can not be null");
        final Configuration config = new DefaultConfiguration("myName");
        final IllegalArgumentException exc2 =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    final Object test = new PropertyCacheFile(config, null);
                    assertWithMessage("exception expected but got %s", test).fail();
                });
        assertWithMessage("Invalid exception message")
            .that(exc2.getMessage())
            .isEqualTo("fileName can not be null");
    }

    /**
     * Verifies the in cache case of {@code PropertyCacheFile}. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testInCache() {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());
        cache.put("myFile", 1);
        assertWithMessage("Should return true when file is in cache")
                .that(cache.isInCache("myFile", 1))
                .isTrue();
        assertWithMessage("Should return false when file is not in cache")
                .that(cache.isInCache("myFile", 2))
                .isFalse();
        assertWithMessage("Should return false when file is not in cache")
                .that(cache.isInCache("myFile1", 1))
                .isFalse();
    }

    /**
     * Verifies the reset if file does not exist case of {@code PropertyCacheFile}. A verify method
     * is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testResetIfFileDoesNotExist() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final PropertyCacheFile cache = new PropertyCacheFile(config, "fileDoesNotExist.txt");

        cache.load();

        assertWithMessage("Config hash key should not be null")
            .that(cache.get(PropertyCacheFile.CONFIG_HASH_KEY))
            .isNotNull();
    }

    /**
     * Verifies the populate details case of {@code PropertyCacheFile}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testPopulateDetails() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final PropertyCacheFile cache = new PropertyCacheFile(config,
                getPath("InputPropertyCacheFile"));
        cache.load();

        final String hash = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Config hash key should not be null")
            .that(hash)
            .isNotNull();
        assertWithMessage("Should return null if key is not in cache")
            .that(cache.get("key"))
            .isNull();

        cache.load();

        assertWithMessage("Invalid config hash key")
            .that(cache.get(PropertyCacheFile.CONFIG_HASH_KEY))
            .isEqualTo(hash);
        assertWithMessage("Invalid cache value")
            .that(cache.get("key"))
            .isEqualTo("value");
        assertWithMessage("Config hash key should not be null")
            .that(cache.get(PropertyCacheFile.CONFIG_HASH_KEY))
            .isNotNull();
    }

    /**
     * Verifies the config hash on reset case of {@code PropertyCacheFile}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testConfigHashOnReset() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());

        cache.load();

        final String hash = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Config hash key should not be null")
            .that(hash)
            .isNotNull();

        cache.reset();

        assertWithMessage("Invalid config hash key")
            .that(cache.get(PropertyCacheFile.CONFIG_HASH_KEY))
            .isEqualTo(hash);
    }

    /**
     * Verifies the config hash remains on reset external resources case of
     * {@code PropertyCacheFile}. A verify method is not used, as the class is used directly and no
     * check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testConfigHashRemainsOnResetExternalResources() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "file_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());

        // create cache with one file
        cache.load();
        cache.put("myFile", 1);

        final String hash = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Config hash key should not be null")
            .that(hash)
            .isNotNull();

        // apply new external resource to clear cache
        final Set<String> resources = new HashSet<>();
        resources.add("dummy");
        cache.putExternalResources(resources);

        assertWithMessage("Invalid config hash key")
            .that(cache.get(PropertyCacheFile.CONFIG_HASH_KEY))
            .isEqualTo(hash);
        assertWithMessage("Should return false in file is not in cache")
                .that(cache.isInCache("myFile", 1))
                .isFalse();
    }

    /**
     * Verifies the cache remains when external resource the same case of {@code PropertyCacheFile}.
     * A verify method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testCacheRemainsWhenExternalResourceTheSame() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String externalFile = "junit_" + UUID.randomUUID() + ".java";
        final File externalResourcePath = new File(temporaryFolder, externalFile);
        externalResourcePath.createNewFile();
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        filePath.createNewFile();
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());

        // pre-populate with cache with resources

        cache.load();

        final Set<String> resources = new HashSet<>();
        resources.add(externalResourcePath.toString());
        cache.putExternalResources(resources);

        cache.persist();

        // test cache with same resources and new file

        cache.load();
        cache.put("myFile", 1);
        cache.putExternalResources(resources);

        assertWithMessage("Should return true in file is in cache")
                .that(cache.isInCache("myFile", 1))
                .isTrue();
    }

    /**
     * Verifies the external resource is saved in cache case of {@code PropertyCacheFile}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testExternalResourceIsSavedInCache() throws Exception {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());

        cache.load();

        final Set<String> resources = new HashSet<>();
        final String pathToResource = getPath("InputPropertyCacheFileExternal.properties");
        resources.add(pathToResource);
        cache.putExternalResources(resources);

        final MessageDigest digest = MessageDigest.getInstance("SHA-1");
        final URI uri = CommonUtil.getUriByFilename(pathToResource);
        final byte[] input =
                ByteStreams.toByteArray(new BufferedInputStream(uri.toURL().openStream()));
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(input);
        }
        digest.update(out.toByteArray());
        final String expected = BaseEncoding.base16().upperCase().encode(digest.digest());

        assertWithMessage("Hashes are not equal")
            .that(cache.get("module-resource*?:" + pathToResource))
            .isEqualTo(expected);
    }

    /**
     * Verifies the cache directory does not exist and should be created case of
     * {@code PropertyCacheFile}. A verify method is not used, as the class is used directly and no
     * check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testCacheDirectoryDoesNotExistAndShouldBeCreated() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String filePath = temporaryFolder + File.separator + "temp"
            + File.separator + "cache.temp";
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath);

        // no exception expected, cache directory should be created
        cache.persist();

        assertWithMessage("cache exists in directory")
                .that(new File(filePath).exists())
                .isTrue();
    }

    /**
     * Verifies the path to cache contains only file name case of {@code PropertyCacheFile}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testPathToCacheContainsOnlyFileName() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String fileName = "temp.cache";
        final Path filePath = Path.of(fileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, fileName);

        deleteDirectoryRecursively(filePath);

        // no exception expected
        cache.persist();

        assertWithMessage("Cache file does not exist")
                .that(Files.exists(filePath))
                .isTrue();
        Files.delete(filePath);
    }

    /**
     * Verifies the persist with symbolic link to directory case of {@code PropertyCacheFile}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @DisabledOnOs(OS.WINDOWS)
    @Test
    public void testPersistWithSymbolicLinkToDirectory() throws IOException {
        final Path tempDirectory = temporaryFolder.toPath();
        final Path symbolicLinkDirectory = temporaryFolder.toPath()
                .resolve("symbolicLink");
        Files.createSymbolicLink(symbolicLinkDirectory, tempDirectory);

        final Configuration config = new DefaultConfiguration("myName");
        final String cacheFilePath = symbolicLinkDirectory.resolve("cache.temp").toString();
        final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFilePath);

        cache.persist();

        final Path expectedFilePath = tempDirectory.resolve("cache.temp");
        assertWithMessage("Cache file should be created in the actual directory")
                .that(Files.exists(expectedFilePath))
                .isTrue();
    }

    /**
     * Verifies the symbolic link resolution case of {@code PropertyCacheFile}. A verify method is
     * not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @DisabledOnOs(OS.WINDOWS)
    @Test
    public void testSymbolicLinkResolution() throws IOException {
        final Path tempDirectory = temporaryFolder.toPath();
        final Path symbolicLinkDirectory = temporaryFolder.toPath()
                .resolve("symbolicLink");
        Files.createSymbolicLink(symbolicLinkDirectory, tempDirectory);

        final Configuration config = new DefaultConfiguration("myName");
        final String cacheFilePath = symbolicLinkDirectory.resolve("cache.temp").toString();
        final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFilePath);

        cache.persist();

        final Path expectedFilePath = tempDirectory.resolve("cache.temp");
        assertWithMessage(
                "Cache file should be created in the actual directory.")
                .that(Files.exists(expectedFilePath))
                .isTrue();
    }

    /**
     * Verifies the symbolic link to non directory case of {@code PropertyCacheFile}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @DisabledOnOs(OS.WINDOWS)
    @Test
    public void testSymbolicLinkToNonDirectory() throws IOException {
        final String uniqueFileName = "tempFile_" + UUID.randomUUID() + ".java";
        final File tempFile = new File(temporaryFolder, uniqueFileName);
        tempFile.createNewFile();
        final Path symbolicLinkDirectory = temporaryFolder.toPath();
        final Path symbolicLink = symbolicLinkDirectory.resolve("symbolicLink");
        Files.createSymbolicLink(symbolicLink, tempFile.toPath());

        final Configuration config = new DefaultConfiguration("myName");
        final String cacheFilePath = symbolicLink.resolve("cache.temp").toString();
        final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFilePath);

        final IOException thrown = getExpectedThrowable(IOException.class, cache::persist);

        final String expectedMessage = "Resolved symbolic link " + symbolicLink
                + " is not a directory.";

        assertWithMessage(
                "Expected IOException when symbolicLink is not a directory")
                .that(thrown.getMessage())
                .contains(expectedMessage);
    }

    /**
     * Verifies the multiple symbolic link resolution case of {@code PropertyCacheFile}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @DisabledOnOs(OS.WINDOWS)
    @Test
    public void testMultipleSymbolicLinkResolution() throws IOException {
        final Path actualDirectory = temporaryFolder.toPath();
        final Path firstSymbolicLink = temporaryFolder.toPath()
                .resolve("firstLink");
        Files.createSymbolicLink(firstSymbolicLink, actualDirectory);

        final Path secondSymbolicLink = temporaryFolder.toPath()
                .resolve("secondLink");
        Files.createSymbolicLink(secondSymbolicLink, firstSymbolicLink);

        final Configuration config = new DefaultConfiguration("myName");
        final String cacheFilePath = secondSymbolicLink.resolve("cache.temp").toString();
        final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFilePath);

        cache.persist();

        final Path expectedFilePath = actualDirectory.resolve("cache.temp");
        assertWithMessage("Cache file should be created in the final actual directory")
                .that(Files.exists(expectedFilePath))
                .isTrue();
    }

    /**
     * Verifies the change in config case of {@code PropertyCacheFile}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testChangeInConfig() throws Exception {
        final DefaultConfiguration config = new DefaultConfiguration("myConfig");
        config.addProperty("attr", "value");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File cacheFile = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFile.getPath());
        cache.load();

        final String expectedInitialConfigHash = "1386DB509CDA7B5EFAB6A2A8926F0A850F4020" + "EF";
        final String actualInitialConfigHash = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Invalid config hash")
            .that(actualInitialConfigHash)
            .isEqualTo(expectedInitialConfigHash);

        cache.persist();

        final Properties details = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(cacheFile.toPath())) {
            details.load(reader);
        }
        assertWithMessage("Invalid details size")
            .that(details)
            .hasSize(1);

        // change in config
        config.addProperty("newAttr", "newValue");

        final PropertyCacheFile cacheAfterChangeInConfig =
            new PropertyCacheFile(config, cacheFile.getPath());
        cacheAfterChangeInConfig.load();

        final String expectedConfigHashAfterChange = "97A5805714F3C1E184AAC215A46F22577CBA57B3";
        final String actualConfigHashAfterChange =
            cacheAfterChangeInConfig.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Invalid config hash")
            .that(actualConfigHashAfterChange)
            .isEqualTo(expectedConfigHashAfterChange);

        cacheAfterChangeInConfig.persist();

        final Properties detailsAfterChangeInConfig = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(cacheFile.toPath())) {
            detailsAfterChangeInConfig.load(reader);
        }
        assertWithMessage("Invalid cache size")
            .that(detailsAfterChangeInConfig)
            .hasSize(1);
    }

    /**
     * Verifies the non existent resource case of {@code PropertyCacheFile}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testNonExistentResource() throws IOException {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());

        // create cache with one file
        cache.load();
        final String myFile = "myFile";
        cache.put(myFile, 1);

        final String hash = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
        assertWithMessage("Config hash key should not be null")
                .that(hash)
                .isNotNull();

        // apply new external resource to clear cache
        final Set<String> resources = new HashSet<>();
        final String resource = getPath("InputPropertyCacheFile.header");
        resources.add(resource);
        cache.putExternalResources(resources);

        assertWithMessage("Should return false in file is not in cache")
                .that(cache.isInCache(myFile, 1))
                .isFalse();

        assertWithMessage("Should return false in file is not in cache")
                .that(cache.isInCache(resource, 1))
                .isFalse();
    }

    /**
     * Verifies the exception no such algorithm exception case of {@code PropertyCacheFile}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testExceptionNoSuchAlgorithmException() {
        final Configuration config = new DefaultConfiguration("myName");
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File filePath = new File(temporaryFolder, uniqueFileName);
        final PropertyCacheFile cache = new PropertyCacheFile(config, filePath.toString());
        cache.put("myFile", 1);

        try (MockedStatic<MessageDigest> messageDigest = mockStatic(MessageDigest.class)) {
            messageDigest.when(() -> MessageDigest.getInstance("SHA-1"))
                    .thenThrow(NoSuchAlgorithmException.class);

            final ReflectiveOperationException ex =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    TestUtil.invokeVoidStaticMethod(PropertyCacheFile.class,
                            "getHashCodeBasedOnObjectContent", config);
                });
            assertWithMessage("Invalid exception cause")
                .that(ex)
                    .hasCauseThat()
                        .hasCauseThat()
                        .isInstanceOf(NoSuchAlgorithmException.class);
            assertWithMessage("Invalid exception message")
                .that(ex)
                    .hasCauseThat()
                        .hasMessageThat()
                        .isEqualTo("Unable to calculate hashcode for "
                                + config.getClass().getName());
        }
    }

    /**
     * Recursively deletes the specified directory and all its contents.
     *
     * <p>
     * This method walks through all files and subdirectories inside the given directory,
     * and deletes them in reverse order (children before parents) to ensure complete deletion.
     * It throws an {@link IOException} if any file or directory cannot be deleted.
     * </p>
     *
     * @param directory the path to the directory to be deleted
     * @throws IOException if an I/O error occurs during walking or deleting the directory
     */
    private static void deleteDirectoryRecursively(Path directory) throws IOException {
        if (Files.exists(directory) && Files.isDirectory(directory)) {
            // collect all paths inside the directory
            try (Stream<Path> walkedPathsStream = Files.walk(directory)
                        .sorted(Comparator.reverseOrder())) {
                final Iterator<Path> iterator = walkedPathsStream.iterator();
                while (iterator.hasNext()) {
                    Files.delete(iterator.next());
                }
            }
        }
    }

    /**
     * This test invokes {@code putExternalResources} twice to invalidate cache.
     * And asserts that two different exceptions produces different content,
     * but two exceptions with same message produces one shared content.
     *
     * @param rawMessages exception messages separated by ';'
     */
    @ParameterizedTest
    @ValueSource(strings = {"First;Second", "Same;Same"})
    public void testPutNonExistentExternalResource(String rawMessages) throws Exception {
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File cacheFile = new File(temporaryFolder, uniqueFileName);
        final List<String> messages = Splitter.on(';').splitToList(rawMessages);
        // We mock getUriByFilename method of CommonUtil to guarantee that it will
        // throw CheckstyleException with the specific content.
        try (MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class)) {
            final int numberOfRuns = messages.size();
            final String[] configHashes = new String[numberOfRuns];
            final String[] externalResourceHashes = new String[numberOfRuns];
            for (int index = 0; index < numberOfRuns; index++) {
                commonUtil.when(() -> CommonUtil.getUriByFilename(any(String.class)))
                        .thenThrow(new CheckstyleException(messages.get(index)));
                final Configuration config = new DefaultConfiguration("myConfig");
                final PropertyCacheFile cache = new PropertyCacheFile(config, cacheFile.getPath());
                cache.load();

                configHashes[index] = cache.get(PropertyCacheFile.CONFIG_HASH_KEY);
                assertWithMessage("Config hash key should not be null")
                        .that(configHashes[index])
                        .isNotNull();

                final Set<String> nonExistentExternalResources = new HashSet<>();
                final String externalResourceFileName = "non_existent_file.xml";
                nonExistentExternalResources.add(externalResourceFileName);
                cache.putExternalResources(nonExistentExternalResources);

                externalResourceHashes[index] = cache.get(
                        PropertyCacheFile.EXTERNAL_RESOURCE_KEY_PREFIX
                                + externalResourceFileName);
                assertWithMessage("External resource hashes should not be null")
                        .that(externalResourceHashes[index])
                        .isNotNull();

                cache.persist();

                final Properties cacheDetails = new Properties();
                try (BufferedReader reader = Files.newBufferedReader(cacheFile.toPath())) {
                    cacheDetails.load(reader);
                }

                assertWithMessage("Unexpected number of objects in cache")
                        .that(cacheDetails)
                        .hasSize(2);
            }

            assertWithMessage("Invalid config hash")
                    .that(configHashes[0])
                    .isEqualTo(configHashes[1]);
            final boolean sameException = messages.getFirst().equals(messages.get(1));
            assertWithMessage("Invalid external resource hashes")
                    .that(externalResourceHashes[0].equals(externalResourceHashes[1]))
                    .isEqualTo(sameException);
        }
    }

}
