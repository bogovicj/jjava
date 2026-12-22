package org.dflib.jjava.distro;

import org.dflib.jjava.jupyter.kernel.util.PathsHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines environment variables supported by the kernel.
 */
final class Env {

    public static final String JJAVA_COMPILER_OPTS = "JJAVA_COMPILER_OPTS";
    public static final String JJAVA_TIMEOUT = "JJAVA_TIMEOUT";
    public static final String JJAVA_CLASSPATH = "JJAVA_CLASSPATH";
    public static final String JJAVA_STARTUP_SCRIPTS_PATH = "JJAVA_STARTUP_SCRIPTS_PATH";

    /**
     * A snippet of Java code to run when the kernel starts up.
     */
    public static final String JJAVA_STARTUP_SCRIPT = "JJAVA_STARTUP_SCRIPT";
    public static final String JJAVA_LOAD_EXTENSIONS = "JJAVA_LOAD_EXTENSIONS";

    // not used by JJava, but rather by the kernel launcher script
    public static final String JJAVA_JVM_OPTS = "JJAVA_JVM_OPTS";

    public static final String JJAVA_CLASS_OUTPUT_DIR = "JJAVA_CLASS_OUTPUT_DIR";

    public static String timeout() {
        return System.getenv(Env.JJAVA_TIMEOUT);
    }

    public static boolean extensionsEnabled() {
        String envValue = System.getenv(Env.JJAVA_LOAD_EXTENSIONS);
        if (envValue == null) {
            return true;
        }

        String envValueTrimmed = envValue.trim();
        return !envValueTrimmed.isEmpty()
                && !envValueTrimmed.equals("0")
                && !envValueTrimmed.equalsIgnoreCase("false");
    }

    public static List<String> compilerOpts() {
        String optsString = System.getenv(Env.JJAVA_COMPILER_OPTS);
        return optsString != null ? Opts.splitOpts(optsString) : java.util.List.of();
    }

    /**
     * @return a directory to dump the bytecode of notebook-defined classes into, or null if not configured
     */
    public static java.nio.file.Path classOutputDir() {
        String dir = System.getenv(Env.JJAVA_CLASS_OUTPUT_DIR);
        return dir != null && !dir.isBlank() ? java.nio.file.Path.of(dir.trim()).toAbsolutePath() : null;
    }

    public static String extraClasspath() {
        return System.getenv(Env.JJAVA_CLASSPATH);
    }

    public static List<String> startupSnippets() {
        List<String> snippets = new ArrayList<>();

        String scriptPaths = System.getenv(Env.JJAVA_STARTUP_SCRIPTS_PATH);
        if (scriptPaths != null && !scriptPaths.isBlank()) {
            appendSnippestFromScriptPaths(snippets, scriptPaths);
        }

        String code = System.getenv(Env.JJAVA_STARTUP_SCRIPT);
        if (code != null) {
            snippets.add(code);
        }

        return snippets;
    }

    private static void appendSnippestFromScriptPaths(List<String> startupScripts, String scriptPaths) {
        for (Path path : PathsHandler.splitAndResolveGlobs(scriptPaths)) {
            if (Files.isRegularFile(path) && Files.isReadable(path)) {
                try {
                    startupScripts.add(Files.readString(path));
                } catch (IOException e) {
                    throw new RuntimeException(java.lang.String.format("Error while loading startup script for '%s': %s", path, e.getMessage()), e);
                }
            }
        }
    }
}
