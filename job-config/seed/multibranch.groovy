import java.util.Properties

/**
 * Create a Multibranch Pipeline Job based on properties.
 *
 * Expected keys in props:
 *   job.type=multibranch
 *   job.folder=apps/backend
 *   job.name=backend-service
 *
 *   git.url=https://gitlab.com/org/backend.git
 *   git.credentials=gitlab-cred
 *   git.branch=.*
 *   jenkinsfile=Jenkinsfile
 */
def createMultibranch(Properties props) {
    def folderPath = props['job.folder'] ?: ''
    def jobName    = props['job.name']

    if (!jobName) {
        println "[multibranch][ERROR] 'job.name' is required."
        return
    }

    def fullName = folderPath ? "${folderPath}/${jobName}" : jobName

    def gitUrl        = props['git.url']
    def gitCredId     = props['git.credentials']
    def gitBranchSpec = props['git.branch'] ?: '*'
    def jenkinsfile   = props['jenkinsfile'] ?: 'Jenkinsfile'

    if (!gitUrl) {
        println "[multibranch][ERROR] 'git.url' is required for ${fullName}."
        return
    }

    multibranchPipelineJob(fullName) {
        // Optional description from props
        if (props['job.description']) {
            description(props['job.description'])
        }

        branchSources {
            git {
                id(UUID.randomUUID().toString())
                remote(gitUrl)

                if (gitCredId) {
                    credentialsId(gitCredId)
                }

                includes(gitBranchSpec)
            }
        }

        factory {
            workflowBranchProjectFactory {
                scriptPath(jenkinsfile)
            }
        }

        orphanedItemStrategy {
            discardOldItems {
                numToKeep(20)
            }
        }
    }

    println "[multibranch] Ensured multibranch pipeline exists: ${fullName}"
}