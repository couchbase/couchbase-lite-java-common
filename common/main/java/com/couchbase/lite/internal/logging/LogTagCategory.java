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

import java.util.regex.Pattern;


/**
 * Categories of data that can be tagged in log messages, for log redaction.
 */
public enum LogTagCategory {
    USER_DATA("ud"),
    SYSTEM_DATA("sd"),
    METADATA("md");

    private static final Pattern TAGS = Pattern.compile("</?(ud|sd|md)>");

    // Remove all tags from a string, so it can be tagged as a whole, without nesting tags.
    @NonNull
    public static String removeTags(@NonNull String value) { return TAGS.matcher(value).replaceAll(""); }

    @NonNull
    private final String tag;

    LogTagCategory(@NonNull String tag) { this.tag = tag; }

    // A "</" inside the value is escaped as "<\/", so that the value can't end the tagged part early:
    // "a</ud>b" is tagged as "<ud>a<\/ud>b</ud>".  It is one pass, and it can't make a new "</".
    @NonNull
    public String tag(@NonNull String value) {
        return "<" + tag + ">" + value.replace("</", "<\\/") + "</" + tag + ">";
    }
}
