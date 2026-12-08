// Java/Android common pre-commit check
// Runs the Java EE unit tests from couchbase-lite-java-ee-root, with this PR in the common submodule.

def TOOLS_DIR = "bin"
def CBDEP_ROOT = "https://packages.couchbase.com/cbdep/cbdep"

pipeline {
    agent { label 'mobile-lite-android24' }
    options { timestamps() }

    stages {
        stage('Setup') {
            environment {
                BIN_DIR = "${WORKSPACE}/${TOOLS_DIR}"
                JAVA_HOME="${BIN_DIR}/openjdk-17.0.7+7"
                PATH="${JAVA_HOME}/bin:${BIN_DIR}:${PATH}"
                CBDEP_URL="${CBDEP_ROOT}-linux-x86_64"
            }
            steps {
                script {
                    currentBuild.displayName = "cbl-java-common-${env.JOB_BASE_NAME} #${env.CHANGE_ID}"
                    currentBuild.description = "${env.CHANGE_TITLE ?: env.BRANCH_NAME}"
                }

                sh """
                    echo "======== Tools: ${WORKSPACE}"
                    rm -rf "${BIN_DIR}"
                    mkdir -p "${BIN_DIR}"
                    curl "${CBDEP_URL}" -o "${BIN_DIR}/cbdep"
                    chmod a+x "${BIN_DIR}/cbdep"

                    # install openjdk 17
                    cbdep install -d "${BIN_DIR}" openjdk 17.0.7+7

                    echo "======== Environment"
                    uname -s -r -p
                    javac -version
                """
            }
        }

        stage('Download source') {
            steps {
                // ee-root is not public: clone it over SSH with the agent's GitHub key, as LiteCore and .NET do
                sh '''#!/bin/bash
                    echo "======== Checkout ee-root"
                    rm -rf ee-root
                    # Use an ee-root branch with the same name as this PR's branch, if there is one, else the PR target
                    # (BRANCH_NAME for a branch build)
                    for b in "${CHANGE_BRANCH:-${BRANCH_NAME}}" "${CHANGE_TARGET:-${BRANCH_NAME}}"; do
                        git clone --depth 1 --branch "${b}" git@github.com:couchbaselabs/couchbase-lite-java-ee-root.git ee-root \
                            && echo "======== ee-root branch: ${b}" && break
                    done
                    cd ee-root || exit 1
                    git submodule update --init --recursive || exit 1

                    echo "======== Put this PR in the common submodule"
                    cd common
                    git fetch "${WORKSPACE}" HEAD || exit 1
                    git checkout --detach FETCH_HEAD || exit 1
                    cd ..

                    touch ee/java/local.properties
                    git log -n 1
                    git submodule status --recursive
                '''
            }
        }

        stage('Download Core') {
            steps {
                dir('ee-root') {
                    sh """
                        echo "======== Download release Core (the debug build is ASAN on some branches)"
                        etc/jenkins/fetch_core.sh -e EE -p linux
                        find common/lite-core
                    """
                }
            }
        }

        stage('Unit Test') {
            environment {
                BIN_DIR = "${WORKSPACE}/${TOOLS_DIR}"
                JAVA_HOME="${BIN_DIR}/openjdk-17.0.7+7"
                PATH="${JAVA_HOME}/bin:${BIN_DIR}:${PATH}"
                LD_LIBRARY_PATH="${WORKSPACE}/ee-root/common/lite-core/linux/x86_64/lib"
            }
            steps {
                // Time limit in the shell: a timeout step would abort the build, which catchError does not catch
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    dir('ee-root/ee/java') {
                        sh '''#!/bin/bash
                            echo "======== UNIT TEST Couchbase Lite Java EE (${CHANGE_BRANCH}) ${CHANGE_URL}"
                            timeout --kill-after=2m 60m ./gradlew ciTest --console=plain || exit 1
                            echo "======== UNIT TEST COMPLETE"
                        '''
                    }
                }
            }
            post {
                always {
                    junit testResults: 'ee-root/ee/java/lib/build/test-results/test/*.xml', allowEmptyResults: true, skipMarkingBuildUnstable: true
                }
            }
        }
    }
}
