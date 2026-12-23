package com.oxipro.idcraft.core.libs;

import net.byteflux.libby.Library;
import net.byteflux.libby.LibraryManager;
import org.slf4j.Logger;

import java.util.Set;

public final class JdbcDriverLoader {

    private JdbcDriverLoader() {
    }

    public static boolean load(
            Logger logger,
            LibraryManager libraries,
            ClassLoader classLoader,
            Set<JdbcDriver> drivers
    ) {
        if (drivers == null || drivers.isEmpty()) {
            logger.error("No JDBC driver selected");
            return false;
        }

        LibbyRepositories.register(libraries, logger);

        for (JdbcDriver driver : drivers) {
            try {
                libraries.loadLibrary(Library.builder()
                        .groupId(driver.groupId)
                        .artifactId(driver.artifactId)
                        .version(driver.version)
                        .checksum(driver.checksum)
                        .build());
                Class.forName(driver.className, true, classLoader);
                logger.info("Loaded JDBC driver {}", driver.className);
            } catch (Exception e) {
                logger.error("Failed to load JDBC driver {}", driver.className, e);
                return false;
            }
        }
        return true;
    }
}
