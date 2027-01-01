def mvn(String args) {
    if (isUnix()) {
        sh "sh mvnw -B ${args}"
    } else {
        bat "mvnw.cmd -B ${args}"
    }
}

pipeline {
    agent any

    triggers {
        githubPush()
        pollSCM('H/5 * * * *')
    }

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 60, unit: 'MINUTES')
    }

    environment {
        DEPLOY_DIR = 'C:/eventify-deploy'
        DEPLOY_PORT = '8090'
        MAVEN_OPTS = '-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                script { mvn('clean compile') }
            }
        }

        stage('Unit Test') {
            steps {
                script { mvn('test') }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Integration Test') {
            steps {
                script { mvn('verify -DskipUnitTests=true') }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
                }
            }
        }

        stage('E2E Test') {
            steps {
                script { mvn('verify -DskipUnitTests=true -Dit.test=*E2E') }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/TEST-*E2E.xml'
                    archiveArtifacts artifacts: 'target/e2e-sayfa-kapsami.md', allowEmptyArchive: true
                }
            }
        }

        stage('Coverage') {
            steps {
                script { mvn('jacoco:report@rapor jacoco:check@kapsam-esigi') }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        stage('AI Coverage Agent') {
            steps {
                withCredentials([string(credentialsId: 'llm-api-key', variable: 'LLM_API_KEY')]) {
                    script { mvn('verify -DskipUnitTests=true -Dit.test=AiCoverageAgent -Dai.required=true') }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/TEST-*AiCoverageAgent.xml'
                    archiveArtifacts artifacts: 'target/ai-agent/kapsam-*.md, target/ai-agent/yeni-testler/**', allowEmptyArchive: true
                }
            }
        }

        stage('AI Agent Test') {
            steps {
                withCredentials([string(credentialsId: 'llm-api-key', variable: 'LLM_API_KEY')]) {
                    script { mvn('verify -DskipUnitTests=true -Dit.test=AiTestAgent -Dai.required=true') }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/TEST-*AiTestAgent.xml'
                    archiveArtifacts artifacts: 'target/ai-agent/*.md', allowEmptyArchive: true
                }
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $eskiPid = Get-NetTCPConnection -LocalPort $env:DEPLOY_PORT -State Listen -ErrorAction SilentlyContinue |
                        Select-Object -ExpandProperty OwningProcess -Unique
                    if ($eskiPid) {
                        Write-Output "Eski surum durduruluyor (PID $eskiPid)"
                        Stop-Process -Id $eskiPid -Force
                        Start-Sleep -Seconds 3
                    }

                    New-Item -ItemType Directory -Force -Path $env:DEPLOY_DIR | Out-Null
                    Copy-Item -Path "target/eventify-*.jar" -Destination "$env:DEPLOY_DIR/eventify.jar" -Force

                    $java = [IO.Path]::Combine($env:JAVA_HOME, "bin", "java.exe")
                    $komut = '"' + $java + '" -jar eventify.jar --server.port=' + $env:DEPLOY_PORT + ' --logging.file.name=app.log'
                    $sonuc = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
                        CommandLine = $komut
                        CurrentDirectory = $env:DEPLOY_DIR
                    }
                    if ($sonuc.ReturnValue -ne 0) {
                        throw "Uygulama baslatilamadi (kod $($sonuc.ReturnValue))"
                    }
                    Write-Output "Uygulama baslatildi (PID $($sonuc.ProcessId))"
                '''
            }
        }

        stage('Deploy Kontrol') {
            steps {
                powershell '''
                    $adres = "http://localhost:$env:DEPLOY_PORT/actuator/health"
                    for ($i = 1; $i -le 30; $i++) {
                        Start-Sleep -Seconds 2
                        try {
                            $cevap = Invoke-RestMethod -Uri $adres
                            if ($cevap.status -eq "UP") {
                                Write-Output "Uygulama calisiyor: http://localhost:$env:DEPLOY_PORT"
                                exit 0
                            }
                        } catch {
                            Write-Output "Bekleniyor... ($i/30)"
                        }
                    }
                    Get-Content "$env:DEPLOY_DIR/app.log" -Tail 40
                    throw "Uygulama 60 saniye icinde ayaga kalkmadi"
                '''
            }
        }
    }

    post {
        success {
            echo "Tum asamalar basarili, uygulama http://localhost:${env.DEPLOY_PORT} adresinde calisiyor."
        }
        failure {
            echo 'Pipeline basarisiz oldu, yeni surum deploy edilmedi. AI hata analizi hazirlaniyor.'
            catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                withCredentials([string(credentialsId: 'llm-api-key', variable: 'LLM_API_KEY')]) {
                    script { mvn('verify -DskipUnitTests=true -Dit.test=AiLogAnalyzer') }
                }
            }
            archiveArtifacts artifacts: 'target/ai-agent/*.md', allowEmptyArchive: true
        }
    }
}
