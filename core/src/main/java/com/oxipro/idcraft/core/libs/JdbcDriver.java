package com.oxipro.idcraft.core.libs;

import com.oxipro.cssdb.config.DBProvider;

import java.util.Locale;

public enum JdbcDriver {
    MARIADB(
            "org{}mariadb{}jdbc",
            "mariadb-java-client",
            "3.5.3",
            "hcS6LyIdDf1DnCav+7KU94SWB2NUQmPGWrqcLHaFhwY=",
            "org.mariadb.jdbc.Driver"
    ),
    POSTGRES(
            "org{}postgresql",
            "postgresql",
            "42.7.12",
            "Mfv28GsiF/tR1RAM7lGyJiXMgWQNoGebR5FOVMHmN3w=",
            "org.postgresql.Driver"
    );

    final String groupId;
    final String artifactId;
    final String version;
    final String checksum;
    final String className;

    JdbcDriver(String groupId, String artifactId, String version, String checksum, String className) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
        this.checksum = checksum;
        this.className = className;
    }

    public static JdbcDriver of(DBProvider provider) {
        if (provider == DBProvider.POSTGRESQL) {
            return POSTGRES;
        }
        return MARIADB;
    }

    public static JdbcDriver fromConfigValue(String provider) {
        if (provider == null || provider.isBlank()) {
            return null;
        }
        String normalized = provider.toLowerCase(Locale.ROOT);
        if (normalized.contains("postgres")) {
            return POSTGRES;
        }
        if (normalized.contains("mysql") || normalized.contains("mariadb")) {
            return MARIADB;
        }
        return null;
    }
}
