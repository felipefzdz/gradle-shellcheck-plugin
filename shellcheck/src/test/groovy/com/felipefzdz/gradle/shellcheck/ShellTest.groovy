package com.felipefzdz.gradle.shellcheck

import org.gradle.api.logging.Logger
import spock.lang.Specification

class ShellTest extends Specification {

    private void prepareEnvironment(Map<String, String> environment) {
        def method = Shell.getDeclaredMethod("prepareEnvironment", Logger, Map)
        method.accessible = true
        method.invoke(null, Mock(Logger), environment)
    }

    def "preserves PATH and HOME when Windows uses Path and Home capitalization"() {
        given:
        def environment = new LinkedHashMap<String, String>([
                "Path" : "C:\\Windows\\System32",
                "Home" : "C:\\Users\\tester",
                "OTHER": "dropped"
        ])

        when:
        prepareEnvironment(environment)

        then:
        environment == ["PATH": "C:\\Windows\\System32", "HOME": "C:\\Users\\tester"]
    }

    def "preserves exact PATH and HOME and drops other variables"() {
        given:
        def environment = new LinkedHashMap<String, String>([
                "PATH" : "/usr/bin",
                "HOME" : "/home/tester",
                "OTHER": "dropped"
        ])

        when:
        prepareEnvironment(environment)

        then:
        environment == ["PATH": "/usr/bin", "HOME": "/home/tester"]
    }

    def "does not insert null-valued entries when PATH and HOME are absent"() {
        given:
        def environment = new LinkedHashMap<String, String>(["OTHER": "dropped"])

        when:
        prepareEnvironment(environment)

        then:
        environment.isEmpty()
        !environment.values().contains(null)
    }
}
