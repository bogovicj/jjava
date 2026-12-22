package org.dflib.jjava.kernel;

import org.dflib.jjava.jupyter.kernel.BaseKernel;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * An automatically-loaded extension that exposes a collection of static methods for notebook code to interact with the
 * kernel.
 */
public class JavaNotebookStatics {

    /**
     * @deprecated in favor of {@link #kernel()}
     */
    @Deprecated(since = "1.0", forRemoval = true)
    public static JavaKernel getKernelInstance() {
        // TODO: should we have some kind of abstract logger?
        System.err.println("'getKernelInstance()' was deprecated in favor of 'kernel()' and will be eventually removed.");
        return kernel();
    }

    public static JavaKernel kernel() {
        return (JavaKernel) BaseKernel.notebookKernel();
    }

    /**
     * Returns the paths of all jar files and class directories added to the notebook classpath (via %maven,
     * %classpath, etc.). Useful for shipping the same dependencies to other JVMs, e.g. Spark's "spark.jars".
     */
    public static List<String> classpathEntries() {
        List<String> entries = new ArrayList<>();
        if (kernel().getClassLoader() instanceof URLClassLoader) {
            for (URL u : ((URLClassLoader) kernel().getClassLoader()).getURLs()) {
                if ("file".equals(u.getProtocol())) {
                    try {
                        entries.add(new File(u.toURI()).getPath());
                    } catch (java.net.URISyntaxException e) {
                        entries.add(u.getPath());
                    }
                }
            }
        }
        return entries;
    }
}
