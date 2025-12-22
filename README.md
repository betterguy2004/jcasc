# Jenkins Job Configuration as Code (JCasC)

Hệ thống tự động tạo và quản lý Jenkins jobs thông qua Job DSL, sử dụng file properties để định nghĩa cấu hình.

## 📋 Tổng quan

Dự án này cho phép bạn quản lý Jenkins jobs như code bằng cách:
- Định nghĩa jobs thông qua file `.properties`
- Tự động sinh Job DSL từ properties
- Hỗ trợ tạo Folders, Pipeline và Multibranch Pipeline jobs
- Quản lý jobs qua Git repository

## 🏗️ Cấu trúc thư mục

```
jcasc/
├── README.md                      # File tài liệu này
├── guide.md                       # Hướng dẫn chi tiết
├── step-by-step.md               # Hướng dẫn từng bước
└── job-config/
    ├── Jenkinsfile               # Seed job pipeline (Scripted Groovy)
    ├── apps/                     # Chứa file properties cho từng job
    │   ├── backend.properties
    │   ├── folder.properties
    │   └── frontend.properties
    └── seed/                     # Chứa template Job DSL
        ├── folder.groovy
        ├── multibranch.groovy
        └── seed.groovy
```

##  Cách sử dụng

### 1. Yêu cầu

- **Plugins cần thiết**:
  - Job DSL Plugin
  - Git Plugin
  - Pipeline Plugin
  - GitLab Plugin (nếu dùng GitLab)

### 2. Tạo Seed Job

1. Trong Jenkins, tạo **Pipeline Job** mới (ví dụ: `seed-job`)
2. Cấu hình **Pipeline**:
   - **Definition**: Pipeline script from SCM
   - **SCM**: Git
   - **Repository URL**: URL của repo này
   - **Script Path**: `job-config/Jenkinsfile`

### 3. Tạo Job mới

#### 3.1 Tạo Folder

Tạo file `job-config/apps/my-folder.properties`:

```properties
job.type=folder
job.folder=apps/my-team
job.name=my-team-root
job.description=Folder cho team của tôi
```

#### 3.2 Tạo Multibranch Pipeline

Tạo file `job-config/apps/my-service.properties`:

```properties
job.type=multibranch
job.folder=apps/backend
job.name=my-service
gitlab.serverName=gitlab-server
gitlab.projectOwner=my-group
gitlab.projectPath=my-group/my-repo
gitlab.credentials=gitlab-credentials-id
gitlab.branch=.*
```

**Đa project**: Tách bằng dấu phẩy để tạo nhiều jobs:
```properties
gitlab.projectPath=group/repo1,group/repo2,group/repo3
```

#### 3.3 Tạo Pipeline Job

Tạo file `job-config/apps/my-pipeline.properties`:

```properties
job.type=pipeline
job.folder=apps/ci-cd
job.name=build-pipeline
job.description=Pipeline build ứng dụng
```

### 4. Chạy Seed Job

1. Commit và push file properties lên Git
2. Chạy Seed Job trong Jenkins
3. Seed Job sẽ tự động:
   - Đọc tất cả file `.properties` trong `job-config/apps/`
   - Generate Job DSL tương ứng
   - Tạo/cập nhật Jenkins jobs


## 📝 Ví dụ

### Ví dụ 1: Tạo cấu trúc folder

```properties
# apps/folder-apps.properties
job.type=folder
job.folder=apps
job.description=Root folder for all applications
```

### Ví dụ 2: Tạo multibranch cho nhiều service

```properties
# apps/backend-services.properties
job.type=multibranch
job.folder=apps/backend
job.name=backend-services
gitlab.serverName=gitlab-webhook
gitlab.projectOwner=my-team
gitlab.projectPath=my-team/service-a,my-team/service-b,my-team/service-c
gitlab.credentials=gitlab-cred
gitlab.branch=master|develop|feature/.*
```

→ Sẽ tạo 3 Multibranch Pipeline jobs:
- `apps/backend/service-a`
- `apps/backend/service-b`
- `apps/backend/service-c`

