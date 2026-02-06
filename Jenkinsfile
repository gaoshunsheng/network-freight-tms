pipeline {
    agent {
        node {
            label 'maven'
        }
    }

    environment {
        // Project configuration
        REGISTRY = 'crpi-wthkr9oul3l0b0il.cn-beijing.personal.cr.aliyuncs.com'
        REGISTRY_NAMESPACE = 'tms_project'
        // Credentials ID in KubeSphere/Jenkins
        REGISTRY_CREDENTIAL_ID = 'aliyun-acr-credential'
        KUBECONFIG_CREDENTIAL_ID = 'demo-kubeconfig'
        
        // App versions
        APP_VERSION = '1.0.0-SNAPSHOT'
    }

    stages {
        stage('Checkout SCM') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                container('maven') {
                    sh 'mvn clean package -DskipTests -f network-freight-tms/pom.xml'
                }
            }
        }

        stage('Build & Push Images') {
            steps {
                container('maven') {
                    script {
                        def apps = ['tms-gateway', 'tms-user', 'tms-order', 'tms-finance']
                        
                        docker.withRegistry("https://${REGISTRY}", "${REGISTRY_CREDENTIAL_ID}") {
                            apps.each { app ->
                                def imageTag = "${REGISTRY}/${REGISTRY_NAMESPACE}/${app}:${APP_VERSION}-${BUILD_NUMBER}"
                                def latestTag = "${REGISTRY}/${REGISTRY_NAMESPACE}/${app}:latest"
                                
                                // Build image
                                sh "docker build -t ${imageTag} -f network-freight-tms/docker/backend/Dockerfile --build-arg JAR_FILE=${app}/target/${app}-${APP_VERSION}.jar network-freight-tms"
                                sh "docker tag ${imageTag} ${latestTag}"
                                
                                // Push image
                                sh "docker push ${imageTag}"
                                sh "docker push ${latestTag}"
                            }
                        }
                    }
                }
            }
        }

        stage('Deploy to K8s') {
            steps {
                container('maven') {
                    withCredentials([kubeconfigContent(credentialsId: "${KUBECONFIG_CREDENTIAL_ID}", variable: 'KUBECONFIG_CONTENT')]) {
                        script {
                            def apps = ['tms-gateway', 'tms-user', 'tms-order', 'tms-finance']
                            
                            // Create kubeconfig file
                            sh 'mkdir -p ~/.kube'
                            sh 'echo "$KUBECONFIG_CONTENT" > ~/.kube/config'
                            
                            apps.each { app ->
                                // Update image in deployment
                                // Note: This assumes deployments already exist. 
                                // For initial deploy, we might need 'kubectl apply -f ...'
                                // Here we just set the new image
                                sh "kubectl set image deployment/${app} ${app}=${REGISTRY}/${REGISTRY_NAMESPACE}/${app}:${APP_VERSION}-${BUILD_NUMBER} -n tms-dev"
                            }
                        }
                    }
                }
            }
        }
    }
}
