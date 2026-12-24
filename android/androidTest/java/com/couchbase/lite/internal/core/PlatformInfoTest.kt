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
package com.couchbase.lite.internal.core

import android.os.Build
import com.couchbase.lite.BaseTest
import com.couchbase.lite.BuildConfig
import org.junit.Assert
import org.junit.Test

class PlatformInfoTest : BaseTest() {

    // T0014 Platform test 8: TestPlatformInfo
    @Test
    fun testPlatformInfo() {
        val info = CBLVersion.getPlatformInfo()
        Assert.assertEquals("Android", info.cblPlatform)
        Assert.assertEquals(BuildConfig.VERSION_NAME, info.cblVersion)
        Assert.assertEquals("linux", info.osType)
        Assert.assertEquals("Android", info.osName)
        Assert.assertEquals(Build.VERSION.RELEASE, info.osVersion)
        Assert.assertEquals(Build.MODEL, info.deviceModel)
    }
}
