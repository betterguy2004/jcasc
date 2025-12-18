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