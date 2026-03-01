///usr/bin/env jbang "$0" "$@" ; exit $0
//DEPS org.kohsuke:github-api:1.313
//DEPS com.fasterxml.jackson.core:jackson-databind:2.15.2
//DEPS com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.15.2
//DEPS info.picocli:picocli:4.7.5
//DEPS org.jfree:jfreechart:1.5.5
//DEPS dev.langchain4j:langchain4j-ollama:1.3.0
//SOURCES src/**/*.java

import picocli.CommandLine;

public class fetch_and_analyze {
    public static void main(String[] args) {
        int exit = new CommandLine(new quarkus.issues.cli.FetchAndAnalyze()).execute(args);
        System.exit(exit);
    }
}
