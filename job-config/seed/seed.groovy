def propsDir = new File(getClass().protectionDomain.codeSource.location.path).parent + '/../apps'


new File(propsDir).eachFileMatch(~/.*\.properties/) { file ->
    def props = new Properties()
    file.withInputStream { props.load(it) }


    switch (props['job.type']) {
        case 'folder':
            apply from: 'folder.groovy'
            createFolder(props)
            break
        case 'pipeline':
            apply from: 'pipeline.groovy'
            createPipeline(props)
            break
        case 'multibranch':
            apply from: 'multibranch.groovy'
            createMultibranch(props)
            break
    }
}