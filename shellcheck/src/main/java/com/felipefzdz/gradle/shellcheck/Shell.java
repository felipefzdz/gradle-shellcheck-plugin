package com.felipefzdz.gradle.shellcheck;

import org.gradle.api.logging.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

public class Shell {
    static String run(String command, File projectDir, Logger logger) throws IOException, InterruptedException {
        return run(asList(command.split("\\s+")), projectDir, logger);
    }
    static String run(List<String> command, File workingDir, Logger logger) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command)
                .directory(workingDir)
                .redirectOutput(ProcessBuilder.Redirect.PIPE)
                .redirectErrorStream(true);
        prepareEnvironment(logger, builder.environment());

        builder.redirectErrorStream(true);

        Process process = builder.start();

        StringBuilder processOutput = new StringBuilder();

        try (BufferedReader processOutputReader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String readLine;
            while ((readLine = processOutputReader.readLine()) != null) {
                processOutput.append(readLine).append(System.lineSeparator());
            }
            process.waitFor();
        }
        return processOutput.toString().trim();
    }

    private static void prepareEnvironment(Logger logger, final Map<String, String> environment) {
        final String path = findValue(environment, "PATH");
        final String home = findValue(environment, "HOME");
        environment.clear();
        if (path != null) {
            environment.put("PATH", path);
        }
        if (home != null) {
            environment.put("HOME", home);
        }
        logger.debug("Environment keys after preparing it for isolated Shellcheck execution: " + environment.keySet());
    }

    // Windows environment variable names are case-insensitive, so "Path" or
    // "Home" must be found as well as "PATH"/"HOME". Prefer an exact match
    // (the only form on case-sensitive systems) and fall back to a
    // case-insensitive match.
    private static String findValue(Map<String, String> environment, String name) {
        final String exact = environment.get(name);
        if (exact != null) {
            return exact;
        }
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue();
            }
        }
        return null;
    }
}
