//
// Copyright (c) 2026 Couchbase, Inc All rights reserved.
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
package com.couchbase.lite.internal.logging;

import androidx.annotation.NonNull;


/**
 * Categories of data that can be tagged in log messages, for log redaction.
 */
public enum LogTagCategory {
    USER_DATA("ud", 0x01),
    SYSTEM_DATA("sd", 0x02),
    METADATA("md", 0x04);

    @NonNull
    private final String tag;
    private final int c4Flag;

    LogTagCategory(@NonNull String tag, int c4Flag) {
        this.tag = tag;
        this.c4Flag = c4Flag;
    }

    public int getC4Flag() { return c4Flag; }

    // A "</" inside the value is escaped as "<\/", so that the value can't end the tagged part early:
    // "a</ud>b" is tagged as "<ud>a<\/ud>b</ud>".  It is one pass, and it can't make a new "</".
    @NonNull
    public String tag(@NonNull String value) {
        return "<" + tag + ">" + value.replace("</", "<\\/") + "</" + tag + ">";
    }
}
