//
// Copyright (c) 2026 Couchbase, Inc.
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
// http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
//
package com.couchbase.lite.internal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.couchbase.lite.LogDomain;
import com.couchbase.lite.internal.core.C4PlatformInfo;
import com.couchbase.lite.internal.logging.Log;


public final class JavaPlatformInfo {
    private static final String CBL_PLATFORM = "Java";

    // OpenTelemetry os.type values
    private static final String OS_TYPE_DARWIN = "darwin";
    private static final String OS_TYPE_WINDOWS = "windows";
    private static final String OS_TYPE_LINUX = "linux";

    // _os_name values from the spec
    private static final String OS_NAME_MACOS = "macOS";
    private static final String OS_NAME_WINDOWS = "Windows";
    private static final String OS_NAME_LINUX = "Linux";

    private static final String PROP_OS_NAME = "os.name";
    private static final String PROP_OS_VERSION = "os.version";

    private static final String[] OS_RELEASE_FILES = {"/etc/os-release", "/usr/lib/os-release"};
    private static final String OS_RELEASE_NAME = "NAME";
    private static final String OS_RELEASE_VERSION = "VERSION_ID";

    private JavaPlatformInfo() {
    }

    @NonNull
    public static C4PlatformInfo create(@NonNull String cblVersion) {
        final String osType = getOsType(System.getProperty(PROP_OS_NAME));
        // On Linux, the spec wants the distribution's name and version, not the kernel's
        final Map<String, String> distro = OS_TYPE_LINUX.equals(osType) ? readOsRelease() : Collections.emptyMap();
        return new C4PlatformInfo(
            CBL_PLATFORM,
            cblVersion,
            osType,
            distro.getOrDefault(OS_RELEASE_NAME, getOsName(osType)),
            // On Linux only the distro's VERSION_ID: rolling distros have none, and the kernel's version isn't it
            OS_TYPE_LINUX.equals(osType) ? distro.get(OS_RELEASE_VERSION) : System.getProperty(PROP_OS_VERSION),
            null);
    }

    // Maps Java's os.name to an OpenTelemetry os.type value
    @VisibleForTesting
    @Nullable
    static String getOsType(@Nullable String javaOsName) {
        if (javaOsName == null) {
            return null;
        }
        final String name = javaOsName.toLowerCase(Locale.ROOT);
        if (name.startsWith("mac")) {
            return OS_TYPE_DARWIN;
        }
        if (name.startsWith("windows")) {
            return OS_TYPE_WINDOWS;
        }
        if (name.startsWith("linux")) {
            return OS_TYPE_LINUX;
        }
        return null;
    }

    @Nullable
    private static String getOsName(@Nullable String osType) {
        if (OS_TYPE_DARWIN.equals(osType)) {
            return OS_NAME_MACOS;
        }
        if (OS_TYPE_WINDOWS.equals(osType)) {
            return OS_NAME_WINDOWS;
        }
        if (OS_TYPE_LINUX.equals(osType)) {
            return OS_NAME_LINUX;
        }
        return null;
    }

    @VisibleForTesting
    @NonNull
    static Map<String, String> parseOsRelease(@NonNull String text) {
        final Map<String, String> values = new HashMap<>();
        for (String rawLine: text.split("\n")) {
            final String line = rawLine.trim();
            final int eq = line.indexOf('=');
            if (line.startsWith("#") || (eq <= 0)) {
                continue;
            }
            String value = line.substring(eq + 1).trim();
            if ((value.length() >= 2)
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
                value = value.substring(1, value.length() - 1);
            }
            values.put(line.substring(0, eq).trim(), value);
        }
        return values;
    }

    @NonNull
    private static Map<String, String> readOsRelease() {
        for (String path: OS_RELEASE_FILES) {
            final File file = new File(path);
            // A SecurityManager can block the read: this info is optional, so it must not fail init
            try {
                if (!file.canRead()) {
                    continue;
                }
                return parseOsRelease(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            }
            catch (IOException | SecurityException e) {
                Log.w(LogDomain.DATABASE, "Failed reading " + path, e);
            }
        }
        return Collections.emptyMap();
    }
}
