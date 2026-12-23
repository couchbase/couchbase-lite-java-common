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
import androidx.annotation.Nullable;


// A value in a log message.  The tags are added in toString(), only if its category is tagged,
// so it costs nothing when the message isn't logged.
final class TaggedValue {
    @NonNull
    private final LogTagCategory category;
    @Nullable
    private final Object value;

    TaggedValue(@NonNull LogTagCategory category, @Nullable Object value) {
        this.category = category;
        this.value = value;
    }

    @NonNull
    @Override
    public String toString() {
        final String str = String.valueOf(value);
        return LogTagging.isTagged(category) ? category.tag(str) : str;
    }
}
