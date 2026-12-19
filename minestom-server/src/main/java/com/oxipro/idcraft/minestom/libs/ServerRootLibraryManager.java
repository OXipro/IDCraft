package com.oxipro.idcraft.minestom.libs;

import com.oxipro.idcraft.core.libs.ServerRoots;
import net.byteflux.libby.LibraryManager;
import net.byteflux.libby.classloader.URLClassLoaderHelper;
import net.byteflux.libby.logging.adapters.JDKLogAdapter;

import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.logging.Logger;

public final class ServerRootLibraryManager extends LibraryManager {

    private final URLClassLoaderHelper classLoaderHelper;

    public ServerRootLibraryManager() {
        super(
                new JDKLogAdapter(Logger.getLogger("IDCraft")),
                ServerRoots.workingDirectory(),
                "libs"
        );
        ClassLoader classLoader = ServerRootLibraryManager.class.getClassLoader();
        this.classLoaderHelper = classLoader instanceof URLClassLoader urlClassLoader
                ? new URLClassLoaderHelper(urlClassLoader, this)
                : null;
    }

    @Override
    protected void addToClasspath(Path file) {
        if (ClasspathAgent.append(file)) {
            return;
        }
        if (classLoaderHelper != null) {
            classLoaderHelper.addToClasspath(file);
            return;
        }
        throw new IllegalStateException(
                "Cannot add " + file + " to the Minestom classpath. "
                        + "Start the auth server with java -jar, or add -javaagent:idcraft-minestom-server.jar"
        );
    }
}
