# 🧪 LAB: Jenkins Seed Job (End-to-End)

## 🎯 Mục tiêu


* Tạo repo Git / cập nhật repo cấu hình
* Sinh file `.properties`
* Jenkins Seed Job đọc properties
* Tạo **Folder / Pipeline / Multibranch Job**

---

## 🏗️ Kiến trúc tổng thể

```
Developer
   |
   v

GitLab Repo (job-config)
   |
   v
Jenkins Seed Job
   |
   v
Folder / Pipeline / Multibranch Job
```

---

## 1️⃣ Chuẩn bị môi trường

### Yêu cầu

| Thành phần      | Phiên bản              |
| --------------- | ---------------------- |
| Jenkins         | >= 2.400               |
| Plugin          | Job DSL, Git, Pipeline |
| NodeJS          | >= 18                  |
| GitLab / GitHub | Tuỳ chọn               |

---

## 2️⃣ Jenkins – Tạo Seed Job

### 2.1 Cài plugin

Vào **Manage Jenkins → Plugins** và cài:

* Job DSL
* Git
* Pipeline

---

### 2.2 Tạo Jenkins Seed Job

**New Item → Pipeline → `seed-job`**

#### Jenkinsfile

```groovy
pipeline {
    agent any

    stages {
        stage('Checkout job-config') {
            steps {
                git branch: 'main',
                    url: 'https://gitlab.com/org/job-config.git',
                    credentialsId: 'gitlab-cred'
            }
        }

        stage('Run Job DSL') {
            steps {
                jobDsl(
                    targets: 'seed/seed.groovy',
                    removedJobAction: 'DELETE',
                    removedViewAction: 'DELETE'
                )
            }
        }
    }
}
```

---

## 3️⃣ Repository `job-config`

### 3.1 Cấu trúc thư mục

```text
job-config/
 ├── apps/
 │    ├── backend.properties
 │    └── frontend.properties
 └── seed/
      ├── seed.groovy
      ├── folder.groovy
      ├── pipeline.groovy
      └── multibranch.groovy
```

---

### 3.2 Ví dụ file `.properties`

```properties
job.type=multibranch
job.folder=apps/backend
job.name=backend-service

git.url=https://gitlab.com/org/backend.git
git.credentials=gitlab-cred
git.branch=.*
jenkinsfile=Jenkinsfile
```

---

### 3.3 `seed.groovy` – Dispatcher

```groovy
def propsDir = 'apps'

new File(propsDir).eachFileMatch(~/.*\.properties/) { file ->
    def props = new Properties()
    file.withInputStream { props.load(it) }

    switch (props['job.type']) {
        case 'folder':
            apply from: 'seed/folder.groovy'
            createFolder(props)
            break
        case 'pipeline':
            apply from: 'seed/pipeline.groovy'
            createPipeline(props)
            break
        case 'multibranch':
            apply from: 'seed/multibranch.groovy'
            createMultibranch(props)
            break
    }
}
```

---

### 3.4 Ví dụ `multibranch.groovy`

```groovy
def createMultibranch(props) {
    def fullName = "${props['job.folder']}/${props['job.name']}"

    multibranchPipelineJob(fullName) {
        branchSources {
            git {
                id(UUID.randomUUID().toString())
                remote(props['git.url'])
                credentialsId(props['git.credentials'])
                includes(props['git.branch'] ?: '*')
            }
        }

        factory {
            workflowBranchProjectFactory {
                scriptPath(props['jenkinsfile'] ?: 'Jenkinsfile')
            }
        }
    }
}
```

---

