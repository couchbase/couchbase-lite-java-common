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
package com.couchbase.lite.internal

import com.couchbase.lite.BaseTest
import com.couchbase.lite.internal.core.CBLVersion
import org.junit.Assert
import org.junit.Test

class JavaPlatformInfoTest : BaseTest() {

    // Java's os.name maps to the OpenTelemetry os.type
    @Test
    fun testOsType() {
        Assert.assertEquals("darwin", JavaPlatformInfo.getOsType("Mac OS X"))
        Assert.assertEquals("windows", JavaPlatformInfo.getOsType("Windows 11"))
        Assert.assertEquals("windows", JavaPlatformInfo.getOsType("Windows Server 2022"))
        Assert.assertEquals("linux", JavaPlatformInfo.getOsType("Linux"))
        Assert.assertNull(JavaPlatformInfo.getOsType("FreeBSD"))
        Assert.assertNull(JavaPlatformInfo.getOsType(null))
    }

    // Comments and lines without '=' are skipped, and quotes are removed
    @Test
    fun testParseOsRelease() {
        val values = JavaPlatformInfo.parseOsRelease("# c\nNAME=\"Ubuntu\"\nVERSION_ID='22.04'\nID=ubuntu\nbad line\n")
        Assert.assertEquals("Ubuntu", values["NAME"])
        Assert.assertEquals("22.04", values["VERSION_ID"])
        Assert.assertEquals("ubuntu", values["ID"])
        Assert.assertEquals(3, values.size)
    }

    // T0014 Platform test 8: TestPlatformInfo
    @Test
    fun testPlatformInfo() {
        val info = CBLVersion.getPlatformInfo()
        Assert.assertEquals("Java", info.cblPlatform)
        Assert.assertEquals(CBLVersion.VERSION_NAME, info.cblVersion)
        Assert.assertTrue(info.osType in setOf("darwin", "windows", "linux"))
        Assert.assertNotNull(info.osName)
        Assert.assertNotNull(info.osVersion)
        Assert.assertNull(info.deviceModel)
    }
}
