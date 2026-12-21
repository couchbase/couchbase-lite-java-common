//
// Copyright (c) 2020 Couchbase, Inc.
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
import androidx.annotation.VisibleForTesting;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Collections;
import java.util.FormatterClosedException;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.IllegalFormatException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.couchbase.lite.CouchbaseLiteException;
import com.couchbase.lite.LiteCoreException;
import com.couchbase.lite.LogDomain;
import com.couchbase.lite.LogLevel;
import com.couchbase.lite.internal.CouchbaseLiteInternal;
import com.couchbase.lite.internal.sockets.CBLSocketException;
import com.couchbase.lite.internal.utils.Internal;


/**
 * Couchbase Lite Internal Log Utility.
 * <p>
 * Log levels are as follows:
 * e: internal errors that are unrecoverable
 * w: internal errors that are recoverable; client errors that may not be recoverable
 * i: essential state info and client errors that are probably recoverable
 * v: used by core: please do not use in platform coded.
 * d: low-level debugging information
 */
@Internal("This class is not part of the public API")
@SuppressWarnings("PMD.TooManyMethods")
public final class Log {
    private Log() { } // Utility class

    public static final String LOG_HEADER = "[JAVA] ";

    private static final String DEFAULT_MSG = "Unknown error";

    private static volatile Map<String, String> errorMessages;

    /**
     * Setup logging.
     */
    public static void init() { setStandardErrorMessages(CouchbaseLiteInternal.loadErrorMessages()); }

    /**
     * Send a DEBUG message.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     */
    public static void d(@NonNull LogDomain domain, @NonNull String msg) { log(LogLevel.DEBUG, domain, null, msg); }

    /**
     * Send a DEBUG message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     * @param err    An exception to log
     */
    public static void d(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err) {
        log(LogLevel.DEBUG, domain, err, msg);
    }

    /**
     * Send a DEBUG message.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void d(@NonNull LogDomain domain, @NonNull String msg, Object... args) {
        log(LogLevel.DEBUG, domain, null, msg, args);
    }

    /**
     * Send a DEBUG message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param err    An exception to log
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void d(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err, Object... args) {
        log(LogLevel.DEBUG, domain, err, msg, args);
    }

    /**
     * Send an INFO message.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     */
    public static void i(@NonNull LogDomain domain, @NonNull String msg) { log(LogLevel.INFO, domain, null, msg); }

    /**
     * Send a INFO message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     * @param err    An exception to log
     */
    public static void i(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err) {
        log(LogLevel.INFO, domain, err, msg);
    }

    /**
     * Send an INFO message.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void i(@NonNull LogDomain domain, @NonNull String msg, Object... args) {
        log(LogLevel.INFO, domain, null, msg, args);
    }

    /**
     * Send a INFO message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param err    An exception to log
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void i(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err, Object... args) {
        log(LogLevel.INFO, domain, err, msg, args);
    }

    /**
     * Send a VERBOSE message.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     */
    public static void v(@NonNull LogDomain domain, @NonNull String msg) { log(LogLevel.VERBOSE, domain, null, msg); }

    /**
     * Send a VERBOSE message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     * @param err    An exception to log
     */
    public static void v(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err) {
        log(LogLevel.VERBOSE, domain, err, msg);
    }

    /**
     * Send a VERBOSE message.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void v(@NonNull LogDomain domain, @NonNull String msg, Object... args) {
        log(LogLevel.VERBOSE, domain, null, msg, args);
    }

    /**
     * Send a VERBOSE message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param err    An exception to log
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void v(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err, Object... args) {
        log(LogLevel.VERBOSE, domain, err, msg, args);
    }

    /**
     * Send a WARN message.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     */
    public static void w(@NonNull LogDomain domain, @NonNull String msg) { log(LogLevel.WARNING, domain, null, msg); }

    /**
     * Send a WARN message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     * @param err    An exception to log
     */
    public static void w(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err) {
        log(LogLevel.WARNING, domain, err, msg);
    }

    /**
     * Send a WARN message.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void w(@NonNull LogDomain domain, @NonNull String msg, Object... args) {
        log(LogLevel.WARNING, domain, null, msg, args);
    }

    /**
     * Send a WARN message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param err    An exception to log
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void w(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err, Object... args) {
        log(LogLevel.WARNING, domain, err, msg, args);
    }

    /**
     * Send an ERROR message.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     */
    public static void e(@NonNull LogDomain domain, @NonNull String msg) { log(LogLevel.ERROR, domain, null, msg); }

    /**
     * Send a ERROR message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The message you would like logged.
     * @param err    An exception to log
     */
    public static void e(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err) {
        log(LogLevel.ERROR, domain, err, msg);
    }

    /**
     * Send a ERROR message.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void e(@NonNull LogDomain domain, @NonNull String msg, Object... args) {
        log(LogLevel.ERROR, domain, null, msg, args);
    }

    /**
     * Send a ERROR message and log the exception.
     *
     * @param domain The log domain.
     * @param msg    The string you would like logged plus format specifiers.
     * @param err    An exception to log
     * @param args   Variable number of Object args to be used as params to formatString.
     */
    public static void e(@NonNull LogDomain domain, @NonNull String msg, @Nullable Throwable err, Object... args) {
        log(LogLevel.ERROR, domain, err, msg, args);
    }

    @NonNull
    public static String lookupStandardMessage(@Nullable String msg) {
        if (msg == null) { return DEFAULT_MSG; }  // Don't let logging errors cause an abort
        final String message = (errorMessages == null) ? msg : errorMessages.get(msg);
        return (message == null) ? msg : message;
    }

    @NonNull
    public static String formatStandardMessage(@Nullable String msg, @NonNull Object... args) {
        return String.format(Locale.ENGLISH, lookupStandardMessage(msg), args);
    }

    // When user data is tagged, the message of the exception (and of each cause) is tagged as user data.
    // The class name, the stack and the error code (if toString() has it) stay readable.
    @NonNull
    public static String formatStackTrace(@NonNull Throwable err) {
        if (!LogTagging.isTagged(LogTagCategory.USER_DATA)) {
            final StringWriter sw = new StringWriter();
            err.printStackTrace(new PrintWriter(sw));
            return System.lineSeparator() + sw;
        }

        final StringBuilder buf = new StringBuilder();
        formatThrowable(
            buf,
            err,
            "",
            "",
            new StackTraceElement[0],
            Collections.newSetFromMap(new IdentityHashMap<>()));
        return buf.append(System.lineSeparator()).toString();
    }

    // Mark a value in a log message, for log redaction.  The wrapper adds the tags in toString(),
    // only if that category is tagged, so it costs nothing when the message isn't logged.
    @NonNull
    public static Object ud(@Nullable Object value) { return new TaggedValue(LogTagCategory.USER_DATA, value); }

    @NonNull
    public static Object sd(@Nullable Object value) { return new TaggedValue(LogTagCategory.SYSTEM_DATA, value); }

    @NonNull
    public static Object md(@Nullable Object value) { return new TaggedValue(LogTagCategory.METADATA, value); }

    @VisibleForTesting
    public static void setStandardErrorMessages(@NonNull Map<String, String> stdErrMsgs) {
        errorMessages = Collections.unmodifiableMap(new HashMap<>(stdErrMsgs));
    }

    /* <Unsupported API> Internal used for testing purpose. */
    public static void log(
        @NonNull LogLevel level,
        @NonNull LogDomain domain,
        @Nullable Throwable err,
        @NonNull String msg,
        @Nullable Object... args) {
        // Don't let logging errors cause a failure
        if (level == null) { level = LogLevel.INFO; }

        // only generate logs >= current priority.
        final LogSinksImpl logSinks = LogSinksImpl.getLogSinks();
        if ((logSinks == null) || (!logSinks.shouldLog(level, domain))) { return; }

        String message;
        if (msg == null) { message = ""; }
        else {
            message = lookupStandardMessage(msg);

            if ((args != null) && (args.length > 0)) { message = formatMessage(message, args); }
        }

        if (err != null) { message += formatStackTrace(err); }

        logSinks.writeToSinks(level, (domain != null) ? domain : LogDomain.DATABASE, LOG_HEADER + message);
    }

    @NonNull
    private static String formatMessage(@NonNull String msg, @NonNull Object... args) {
        try { return String.format(Locale.ENGLISH, msg, args); }
        catch (IllegalFormatException | FormatterClosedException ignore) { }
        return msg;
    }

    // Same layout as Throwable.printStackTrace(), with the message tagged.
    private static void formatThrowable(
        @NonNull StringBuilder buf,
        @NonNull Throwable err,
        @NonNull String caption,
        @NonNull String prefix,
        @NonNull StackTraceElement[] enclosingTrace,
        @NonNull Set<Throwable> seen) {
        final String nl = System.lineSeparator();
        if (!seen.add(err)) {
            buf.append(nl).append(prefix).append(caption).append("[CIRCULAR REFERENCE: ")
                .append(tagMessage(err)).append(']');
            return;
        }

        // frames that are the same as the enclosing trace are printed as "... n more"
        final StackTraceElement[] trace = err.getStackTrace();
        int m = trace.length - 1;
        int n = enclosingTrace.length - 1;
        while ((m >= 0) && (n >= 0) && trace[m].equals(enclosingTrace[n])) {
            m--;
            n--;
        }
        final int framesInCommon = trace.length - 1 - m;

        buf.append(nl).append(prefix).append(caption).append(tagMessage(err));
        for (int i = 0; i <= m; i++) { buf.append(nl).append(prefix).append("\tat ").append(trace[i]); }
        if (framesInCommon > 0) {
            buf.append(nl).append(prefix).append("\t... ").append(framesInCommon).append(" more");
        }

        for (Throwable suppressed: err.getSuppressed()) {
            formatThrowable(buf, suppressed, "Suppressed: ", prefix + "\t", trace, seen);
        }

        final Throwable cause = err.getCause();
        if (cause != null) { formatThrowable(buf, cause, "Caused by: ", prefix, trace, seen); }
    }

    // The first line of an exception, as printStackTrace() writes it, with the message tagged.
    // It is built from the class name and the message: err.toString() isn't used, because a custom toString()
    // can add anything (SAXException adds its cause).  Only the domain and code that CouchbaseLiteException,
    // LiteCoreException and CBLSocketException add are kept, readable.
    @NonNull
    private static String tagMessage(@NonNull Throwable err) {
        // CouchbaseLiteException.toString() is "CouchbaseLiteException{domain, code: message".
        // Its getMessage() adds the domain, code and version, so the message is taken from toString().
        if (err instanceof CouchbaseLiteException) {
            final CouchbaseLiteException e = (CouchbaseLiteException) err;
            final String prefix = "CouchbaseLiteException{" + e.getDomain() + ", " + e.getCode() + ": ";
            final String desc = e.toString();
            if (desc.startsWith(prefix)) { return prefix + tagUserData(desc.substring(prefix.length())); }
        }

        final String name = err.getClass().getName();
        final String msg = err.getLocalizedMessage();
        final String desc = (msg == null) ? name : name + ": " + tagErrorMessage(err, msg);

        if (!(err instanceof CBLSocketException)) { return desc; }

        // CBLSocketException.toString() is "[domain, code]: " + Throwable.toString()
        final CBLSocketException e = (CBLSocketException) err;
        return "[" + e.getDomain() + ", " + e.getCode() + "]: " + desc;
    }

    // LiteCoreException.getMessage() is "message [domain, code]": the domain and code are kept, readable.
    @NonNull
    private static String tagErrorMessage(@NonNull Throwable err, @NonNull String msg) {
        if (err instanceof LiteCoreException) {
            final LiteCoreException e = (LiteCoreException) err;
            final String codes = " [" + e.getDomain() + ", " + e.getCode() + "]";
            if (msg.endsWith(codes)) { return tagUserData(msg.substring(0, msg.length() - codes.length())) + codes; }
        }
        return tagUserData(msg);
    }

    // Tags already in the message are removed: the whole message is user data.
    @NonNull
    private static String tagUserData(@NonNull String msg) {
        return LogTagCategory.USER_DATA.tag(LogTagCategory.removeTags(msg));
    }

    private static final class TaggedValue {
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
}
