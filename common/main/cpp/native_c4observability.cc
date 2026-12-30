//
// native_c4observability.cc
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
#ifdef COUCHBASE_ENTERPRISE

#include "native_glue.hh"
#include "com_couchbase_lite_internal_core_impl_NativeC4Observability.h"

using namespace litecore;
using namespace litecore::jni;

static void throwUnimplemented(JNIEnv *env) {
    throwError(env, c4error_make(LiteCoreDomain, kC4ErrorUnimplemented, C4STR("Not connected to LiteCore yet")));
}

extern "C" {

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setInstallationDirectory
 * Signature: (Ljava/lang/String;)V
 */
JNIEXPORT void JNICALL
Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setInstallationDirectory(JNIEnv *env, jclass ignore, jstring jpath) {
    // TODO: CBL-9602, call c4_setInstallationDirectory
    throwUnimplemented(env);
}

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    getInstallationId
 * Signature: ()Ljava/lang/String;
 */
JNIEXPORT jstring JNICALL
Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_getInstallationId(JNIEnv *env, jclass ignore) {
    // TODO: CBL-9602, call c4_getInstallationID
    throwUnimplemented(env);
    return nullptr;
}

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setApplicationInfo
 * Signature: (Ljava/lang/String;Ljava/lang/String;[B)V
 */
JNIEXPORT void JNICALL
Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setApplicationInfo(
        JNIEnv *env,
        jclass ignore,
        jstring jname,
        jstring jversion,
        jbyteArray jmetadata) {
    // TODO: CBL-9602, call c4_setApplicationInfo
    throwUnimplemented(env);
}

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setPlatformInfo
 * Signature: (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
 */
JNIEXPORT void JNICALL
Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setPlatformInfo(
        JNIEnv *env,
        jclass ignore,
        jstring jcblPlatform,
        jstring jcblVersion,
        jstring josType,
        jstring josName,
        jstring josVersion,
        jstring jdeviceModel) {
    // TODO: CBL-9602, call c4_setPlatformInfo
    throwUnimplemented(env);
}
}

#endif
