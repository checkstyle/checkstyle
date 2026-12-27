@Grapes(
        @Grab(group='org.codenarc', module='CodeNarc', version='3.4.0-groovy-4.0')
)
@GrabExclude('org.apache.groovy:groovy-xml')
import java.lang.Object

if (args.length == 1 && args[0] == '--versions') {
    println "CodeNarc ${org.codenarc.util.CodeNarcVersion.version}"
    println "Groovy ${GroovySystem.version}"
    println "Java ${System.getProperty('java.version')}"
    return
}

org.codenarc.CodeNarc.main([
        "-basedir=${args[0]}",
        "-includes=**/${args[1]}",
        '-rulesetfiles=./config/codenarc-rules.groovy.txt',
        '-report=console',
] as String[])
