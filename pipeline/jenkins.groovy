pipeline {
    agent any

    environment {
        REPO = 'https://github.com/zero23-eu/kbot-task'
        BRANCH = 'develop'
    }

    parameters {
        choice(name: 'OS', choices: ['linux', 'darwin', 'windows', 'all'], description: 'Target OS')
        choice(name: 'ARCH', choices: ['amd64', 'arm64', 'all'], description: 'Target architecture')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: 'Skip tests')
    }

    stages {
        stage('Example') {
            steps {
                echo "Build for platform ${params.OS}"
                echo "Build for arch: ${params.ARCH}"
            }
        }

        stage('Clone') {
            steps {
                git branch: "${BRANCH}", url: "${REPO}"
            }
        }

        stage('Test') {
            when { expression { !params.SKIP_TESTS } }
            steps {
                sh 'make test'
            }
        }

        stage('Build') {
            steps {
                script {
                    def oses = params.OS == 'all' ? ['linux', 'darwin', 'windows'] : [params.OS]
                    def arches = params.ARCH == 'all' ? ['amd64', 'arm64'] : [params.ARCH]
                    for (o in oses) {
                        for (a in arches) {
                            sh "make build TARGETOS=${o} TARGETARCH=${a}"
                        }
                    }
                }
            }
        }

        stage('Image') {
            steps {
                sh "make image TARGETOS=${params.OS == 'all' ? 'linux' : params.OS} TARGETARCH=${params.ARCH == 'all' ? 'amd64' : params.ARCH}"
            }
        }
    }
}
