package org.dflib.jjava.kernel.magics;

import org.dflib.jjava.jupyter.kernel.magic.LineMagic;
import org.dflib.jjava.kernel.JavaKernel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Starts writing the bytecode of notebook-defined classes to a directory, so that other JVMs (e.g. Spark executors,
 * through "spark.repl.class.outputDir") can load them. Usage: {@code %classOutputDir [path]}. Without a path, a
 * temporary directory is used (or the current one, if already enabled). Returns the absolute path of the directory.
 */
public class ClassOutputDirMagic implements LineMagic<String, JavaKernel> {

    @Override
    public String eval(JavaKernel kernel, List<String> args) throws IOException {

        Path dir;
        if (!args.isEmpty()) {
            dir = Path.of(String.join(" ", args)).toAbsolutePath();
        } else if (kernel.getEvaluator().getClassOutputDir() != null) {
            dir = kernel.getEvaluator().getClassOutputDir();
        } else {
            dir = Files.createTempDirectory("jjava-classes-");
        }

        kernel.getEvaluator().setClassOutputDir(dir);
        return dir.toString();
    }
}
