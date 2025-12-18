def workspace = System.getenv('WORKSPACE')
assert workspace : 'WORKSPACE is null – seed job chưa checkout SCM?'

def propsDir = new File(workspace, 'apps')
def seedDir  = new File(workspace, 'seed')

assert propsDir.exists() && propsDir.isDirectory() :
        "Directory not found: ${propsDir.absolutePath}"

propsDir.eachFileMatch(~/.*\.properties/) { file ->
    def props = new Properties()
    file.withInputStream { props.load(it) }

    def jobType = props.getProperty('job.type')
    assert jobType : "Missing job.type in ${file.name}"

    switch (jobType) {
        case 'folder':
            apply from: new File(seedDir, 'folder.groovy').path
            createFolder(props)
            break

        case 'pipeline':
            apply from: new File(seedDir, 'pipeline.groovy').path
            createPipeline(props)
            break

        case 'multibranch':
            apply from: new File(seedDir, 'multibranch.groovy').path
            createMultibranch(props)
            break

        default:
            error "Unsupported job.type='${jobType}' in ${file.name}"
    }
}
