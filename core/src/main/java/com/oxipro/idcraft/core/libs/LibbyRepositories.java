package com.oxipro.idcraft.core.libs;

import net.byteflux.libby.LibraryManager;
import org.slf4j.Logger;

public final class LibbyRepositories {

    private LibbyRepositories() {
    }

    public static void register(LibraryManager libraries, Logger logger) {
        String configured = System.getenv("LIBBY_MAVEN_REPO");
        String primaryRepo = configured == null ? "" : configured.trim();
        if (!primaryRepo.isBlank()) {
            libraries.addRepository(primaryRepo);
            libraries.addMavenCentral();
            logger.info("Using LIBBY_MAVEN_REPO as primary Maven repository: {}", sanitize(primaryRepo));
            return;
        }
        libraries.addMavenCentral();
    }

    private static String sanitize(String repo) {
        int schemeEnd = repo.indexOf("://");
        int authorityStart = schemeEnd >= 0 ? schemeEnd + 3 : 0;
        int at = repo.indexOf('@', authorityStart);
        if (at < 0) {
            return repo;
        }
        int slash = repo.indexOf('/', authorityStart);
        if (slash >= 0 && at > slash) {
            return repo;
        }
        return repo.substring(0, authorityStart) + repo.substring(at + 1);
    }
}
