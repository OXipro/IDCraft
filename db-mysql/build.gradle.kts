plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(11))
    }
}

dependencies {
    api(project(":api"))
    api(libs.hikaricp)
    compileOnly(libs.mariadb.driver)
}
