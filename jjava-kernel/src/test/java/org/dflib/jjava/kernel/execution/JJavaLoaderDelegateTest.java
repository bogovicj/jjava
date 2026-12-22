package org.dflib.jjava.kernel.execution;

import jdk.jshell.spi.ExecutionControl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JJavaLoaderDelegateTest {

    @Test
    public void addToClasspath() throws URISyntaxException, ExecutionControl.InternalException {
        File extraCp = new File(getClass().getResource("cp").toURI());
        assertTrue(extraCp.isDirectory());

        JJavaLoaderDelegate ld = new JJavaLoaderDelegate();

        String cp1 = System.getProperty("java.class.path");

        ld.addToClasspath(extraCp.getAbsolutePath());
        String cp2 = System.getProperty("java.class.path");
        assertEquals(cp1 + System.getProperty("path.separator") + extraCp.getAbsolutePath(), cp2);

        // TODO: test that classes from this location were actually loaded
    }

    @Test
    public void classOutputDir_writesNewAndRedefinedClasses(@TempDir Path dir) throws Exception {
        JJavaLoaderDelegate ld = new JJavaLoaderDelegate();
        ld.setClassOutputDir(dir);

        byte[] v1 = {1, 2, 3};
        try {
            ld.load(new ExecutionControl.ClassBytecodes[]{new ExecutionControl.ClassBytecodes("REPL.$JShell$1", v1)});
        } catch (ExecutionControl.ClassInstallException e) {
            // bogus bytes can't be defined; the dump must happen anyway
        }

        Path f = dir.resolve("REPL/$JShell$1.class");
        // not a valid class, so defineClass fails, but the bytes must have been recorded first
        assertArrayEquals(v1, Files.readAllBytes(f));

        byte[] v2 = {4, 5};
        ld.classesRedefined(new ExecutionControl.ClassBytecodes[]{new ExecutionControl.ClassBytecodes("REPL.$JShell$1", v2)});
        assertArrayEquals(v2, Files.readAllBytes(f));
    }

    @Test
    public void classOutputDir_backfillsOnEnable(@TempDir Path dir) throws Exception {
        JJavaLoaderDelegate ld = new JJavaLoaderDelegate();
        byte[] v1 = {1};
        try {
            ld.load(new ExecutionControl.ClassBytecodes[]{new ExecutionControl.ClassBytecodes("REPL.$JShell$7", v1)});
        } catch (ExecutionControl.ClassInstallException e) {
            // bogus bytes; irrelevant here
        }

        assertFalse(Files.exists(dir.resolve("REPL/$JShell$7.class")));
        ld.setClassOutputDir(dir);
        assertArrayEquals(v1, Files.readAllBytes(dir.resolve("REPL/$JShell$7.class")));
    }

    @Test
    public void classOutputDir_keptOnUnload(@TempDir Path dir) throws Exception {
        JJavaLoaderDelegate ld = new JJavaLoaderDelegate();
        ld.setClassOutputDir(dir);
        try {
            ld.load(new ExecutionControl.ClassBytecodes[]{new ExecutionControl.ClassBytecodes("REPL.$JShell$9", new byte[]{9})});
        } catch (ExecutionControl.ClassInstallException e) {
            // bogus bytes
        }
        ld.unloadClass("REPL.$JShell$9");
        assertTrue(Files.exists(dir.resolve("REPL/$JShell$9.class")));
    }
}
