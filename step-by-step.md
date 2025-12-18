## Objective

Create a minimal end-to-end Jenkins Seed Job setup using Job DSL, driven by `.properties` files, matching the architecture described in `guide.md`.

---

## 1. Prepare local repo structure

1. Create a folder (already done):
   - `jcasc/`
2. Inside `jcasc/`, ensure this structure exists:
   - `job-config/`
     - `Jenkinsfile`
     - `apps/`
       - `backend.properties` (and later more apps)
     - `seed/`
       - `seed.groovy`
       - `folder.groovy`
       - `pipeline.groovy`
       - `multibranch.groovy`
   - `guide.md`
   - `step-by-step.md` (this file)

---

## 2. Configure Jenkins (one-time)

1. Install Jenkins (>= 2.400).
2. Install plugins:
   - Job DSL
   - Git
   - Pipeline
3. Configure credentials for Git server:
   - ID: `gitlab-cred` (or adjust to your real ID, and keep it consistent with `Jenkinsfile` and `.properties`).

---

## 3. Create the Seed Job in Jenkins

1. In Jenkins UI: **New Item → Pipeline → `seed-job`**.
2. In the job configuration:
   - Set **Branch** and **Git URL** to your `job-config` repository.
   - Use the `Jenkinsfile` from the repo (either by SCM or by copying content if you use "Pipeline script").
3. Save the job.

Expected `Jenkinsfile` behavior:
- Checkout `job-config` repo.
- Run `jobDsl` with `targets: 'seed/seed.groovy'`.

---

## 4. Implement job-config logic

### 4.1 `apps/*.properties`

1. For each application, create a `.properties` file in `job-config/apps/`, for example `backend.properties`:

   ```properties
   job.type=multibranch
   job.folder=apps/backend
   job.name=backend-service

   git.url=https://gitlab.com/org/backend.git
   git.credentials=gitlab-cred
   git.branch=.*
   jenkinsfile=Jenkinsfile
   ```

2. Later you can add more files (e.g. `frontend.properties`) with the same keys but different values.

### 4.2 `seed/seed.groovy`

1. Implement the dispatcher script that:
   - Reads all `*.properties` files under `apps/`.
   - Loads them into a `Properties` object.
   - Switches on `job.type` and delegates to the correct helper script (`folder.groovy`, `pipeline.groovy`, `multibranch.groovy`).
2. Use the example pattern already copied into `seed.groovy` (from `guide.md`).

### 4.3 `folder.groovy`, `pipeline.groovy`, `multibranch.groovy`

1. In `folder.groovy` define function `createFolder(props)` that uses Job DSL `folder {}` to create nested folders based on `job.folder`.
2. In `pipeline.groovy` define function `createPipeline(props)` that:
   - Uses `pipelineJob(fullName) { ... }`.
   - Configures SCM with `git.url`, `git.credentials`, `git.branch`.
   - Points to `props['jenkinsfile']` for the pipeline script path.
3. In `multibranch.groovy` define function `createMultibranch(props)` similar to the example in `guide.md`:
   - Uses `multibranchPipelineJob(fullName) { ... }`.
   - Configures `branchSources { git { ... } }` with `includes(props['git.branch'])`.
   - Uses `workflowBranchProjectFactory { scriptPath(props['jenkinsfile']) }`.

---

## 5. Wire everything together in Jenkins

1. Commit and push the `job-config` repo (with `Jenkinsfile`, `apps/`, `seed/` code) to your Git server.
2. In Jenkins, configure `seed-job` to pull from this repo and branch.
3. Run **Build Now** on `seed-job`.
4. Check the console log for:
   - Checkout of `job-config`.
   - Job DSL execution without errors.

If successful, Jenkins will create:
- Folders under the root (e.g. `apps/backend`).
- Multibranch or pipeline jobs named based on `job.name`.

---

## 6. Verify and iterate

1. Open the generated Folder / Pipeline / Multibranch job in Jenkins.
2. Trigger a build manually for a branch to verify that:
   - Jenkins can fetch source from `git.url`.
   - The correct `Jenkinsfile` path is used.
3. If needed, adjust:
   - `.properties` values (e.g. folder path, job name, git branch regex).
   - The logic in `folder.groovy`, `pipeline.groovy`, `multibranch.groovy`.
4. Re-run `seed-job` each time you change configuration in `job-config`.

---

## 7. Extend the solution

When the basic flow works:

- Add more `.properties` files for other services.
- Add additional fields (e.g. `job.description`, `disableConcurrentBuilds`, `triggers`) and support them in the Groovy scripts.
- Optionally lock down the Seed Job with approvals and restricted access to avoid accidental mass changes.
