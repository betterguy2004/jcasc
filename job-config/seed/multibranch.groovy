def createMultibranch(Map props) {
    def projectpath = props['gitlab.projectPath']
    def projectowner = props['gitlab.projectOwner']
    
    // Detect and split multiple paths
    def projectPaths = projectpath ? projectpath.split(',').collect { it.trim() }.findAll { it }.unique() : []
    
    if (projectPaths.size() > 1) {
        // Multi-path mode: create one job per path
        println "[gitlab-multibranch] Creating ${projectPaths.size()} jobs from multiple paths..."
        projectPaths.each { singlePath ->
            // If path doesn't contain '/', prepend projectOwner
            def fullPath = singlePath.contains('/') ? singlePath : "${projectowner}/${singlePath}"
            // Extract job name from last path segment
            def jobName = fullPath.split('/')[-1]
            def clonedProps = props.clone()
            clonedProps['gitlab.projectPath'] = fullPath
            clonedProps['job.name'] = jobName
            createSingleMultibranchJob(clonedProps)
        }
    } else {
        // Single-path mode: use provided job.name
        createSingleMultibranchJob(props)
    }
}

def createSingleMultibranchJob(Map props) {

    def folderPath = props['job.folder'] ?: ''
    def jobName    = props['job.name']

    if (!jobName) {
        println "[gitlab-multibranch][ERROR] 'job.name' is required."
        return
    }

    // Tách folder path thành từng level để tạo folder con
    def foldersToCreate = []
    if (folderPath) {
        def folderParts = folderPath.split('/')
        def currentPath = ''

        folderParts.each { folderPart ->
            currentPath = currentPath ? "${currentPath}/${folderPart}" : folderPart
            foldersToCreate << currentPath
        }
    }

    def fullName = folderPath ? "${folderPath}/${jobName}" : jobName

    // Tạo các folder trước
    foldersToCreate.each { folderName ->
        folder(folderName) {
            displayName(folderName)
            if (props['job.folder.description']) {
                description(props['job.folder.description'])
            }
        }
        println "[folder] Created folder: ${folderName}"
    }

    def servername        = props['gitlab.serverName']
    def projectowner      = props['gitlab.projectOwner']
    def projectpath       = props['gitlab.projectPath']
    def credentialsid     = props['gitlab.credentialsId']
    def branchid          = props['gitlab.branchId'] ?: '1510'
    def jenkinsfile       = props['jenkinsfile'] ?: 'Jenkinsfile'
    def alwaysBuildMROpen = props['gitlab.alwaysBuildMROpen']?.toBoolean() ?: true

    if (!servername || !projectowner || !projectpath || !credentialsid) {
        println "[gitlab-multibranch][ERROR] Missing required GitLab config for ${fullName}"
        println "  - serverName: ${servername}"
        println "  - projectOwner: ${projectowner}"
        println "  - projectPath: ${projectpath}"
        println "  - credentialsId: ${credentialsid}"
        return
    }

    multibranchPipelineJob(fullName) {

        if (props['job.description']) {
            description(props['job.description'])
        }

        branchSources {
            branchSource {
                source {
                    gitlab {
                        id(branchid)
                        serverName(servername)
                        projectOwner(projectowner)
                        projectPath(projectpath)
                        credentialsId(credentialsid)

                        traits {
                            gitLabBranchDiscovery {
                                strategyId(1)
                            }
                            gitLabOriginDiscovery {
                                strategyId(3)
                            }
                        }
                    }
                }
            }
        }

        factory {
            workflowBranchProjectFactory {
                scriptPath(jenkinsfile)
            }
        }
    }

    println "[gitlab-multibranch] Created: ${fullName}"
}
