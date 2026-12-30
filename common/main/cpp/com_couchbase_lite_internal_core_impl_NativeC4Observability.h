/* Header for class com_couchbase_lite_internal_core_impl_NativeC4Observability */

#include <jni.h>

#ifndef _Included_com_couchbase_lite_internal_core_impl_NativeC4Observability
#define _Included_com_couchbase_lite_internal_core_impl_NativeC4Observability
#ifdef __cplusplus
extern "C" {
#endif

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setInstallationDirectory
 * Signature: (Ljava/lang/String;)V
 */
JNIEXPORT void
JNICALL Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setInstallationDirectory
        (JNIEnv *, jclass, jstring);

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    getInstallationId
 * Signature: ()Ljava/lang/String;
 */
JNIEXPORT jstring
JNICALL Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_getInstallationId
        (JNIEnv *, jclass);

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setApplicationInfo
 * Signature: (Ljava/lang/String;Ljava/lang/String;[B)V
 */
JNIEXPORT void
JNICALL Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setApplicationInfo
        (JNIEnv *, jclass, jstring, jstring, jbyteArray);

/*
 * Class:     com_couchbase_lite_internal_core_impl_NativeC4Observability
 * Method:    setPlatformInfo
 * Signature: (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
 */
JNIEXPORT void
JNICALL Java_com_couchbase_lite_internal_core_impl_NativeC4Observability_setPlatformInfo
        (JNIEnv *, jclass, jstring, jstring, jstring, jstring, jstring, jstring);

#ifdef __cplusplus
}
#endif
#endif
