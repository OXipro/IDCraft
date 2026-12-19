package com.oxipro.idcraft.minestom.libs;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.nio.file.Path;
import java.util.jar.JarFile;

public final class ClasspathAgent {

    private static volatile Instrumentation instrumentation;

    private ClasspathAgent() {
    }

    public static void premain(String args, Instrumentation inst) {
        instrumentation = inst;
    }

    public static void agentmain(String args, Instrumentation inst) {
        instrumentation = inst;
    }

    static boolean append(Path file) {
        Instrumentation inst = instrumentation;
        if (inst == null) {
            return false;
        }
        try {
            inst.appendToSystemClassLoaderSearch(new JarFile(file.toFile()));
            return true;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to add " + file + " to classpath", e);
        }
    }
}
