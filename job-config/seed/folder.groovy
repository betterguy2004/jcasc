/**
 * Create (nested) folders based on job.folder.
 *
 * Example:
 *   job.folder=apps/backend
 * -> creates:
 *   - apps
 *   - apps/backend
 */
def createFolder(Properties props) {
    def folderPath = props['job.folder']

    if (!folderPath) {
        println "[folder][WARN] 'job.folder' is empty, nothing to create."
        return
    }

    def segments = folderPath.split('/') as List<String>
    def currentPath = ''

    segments.eachWithIndex { segment, index ->
        if (!segment?.trim()) {
            return
        }

        currentPath = currentPath ? "${currentPath}/${segment}" : segment

        folder(currentPath) {
            displayName(segment)

            // Only set description on the deepest folder if provided
            if (index == segments.size() - 1 && props['job.description']) {
                description(props['job.description'])
            }
        }

        println "[folder] Ensured folder exists: ${currentPath}"
    }
}