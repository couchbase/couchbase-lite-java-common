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
package com.couchbase.lite.internal.core;

import androidx.annotation.Nullable;


/**
 * The keys that Couchbase Lite adds to the installation metadata (Installation ID spec 2.3).
 * A null value means unknown: the key is left out.
 */
public final class C4PlatformInfo {
    @Nullable
    private final String cblPlatform;
    @Nullable
    private final String cblVersion;
    @Nullable
    private final String osType;
    @Nullable
    private final String osName;
    @Nullable
    private final String osVersion;
    @Nullable
    private final String deviceModel;

    public C4PlatformInfo(
        @Nullable String cblPlatform,
        @Nullable String cblVersion,
        @Nullable String osType,
        @Nullable String osName,
        @Nullable String osVersion,
        @Nullable String deviceModel) {
        this.cblPlatform = emptyToNull(cblPlatform);
        this.cblVersion = emptyToNull(cblVersion);
        this.osType = emptyToNull(osType);
        this.osName = emptyToNull(osName);
        this.osVersion = emptyToNull(osVersion);
        this.deviceModel = emptyToNull(deviceModel);
    }

    @Nullable
    public String getCblPlatform() { return cblPlatform; }

    @Nullable
    public String getCblVersion() { return cblVersion; }

    @Nullable
    public String getOsType() { return osType; }

    @Nullable
    public String getOsName() { return osName; }

    @Nullable
    public String getOsVersion() { return osVersion; }

    @Nullable
    public String getDeviceModel() { return deviceModel; }

    @Nullable
    private static String emptyToNull(@Nullable String str) {
        if (str == null) { return null; }
        final String trimmed = str.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
