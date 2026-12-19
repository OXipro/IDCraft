plugins {
    application
    java
    `maven-publish`
    id("com.gradleup.shadow") version "9.6.1"
}

dependencies {
    implementation(project(":api"))
    implementation(project(":core"))
    implementation(project(":db-postgres"))
    implementation(project(":db-mysql"))
    implementation(project(":redis-provider"))
    implementation(project(":minestom-shulker-impl"))
    implementation(libs.cssdb) {
        exclude(group = "com.mysql")
        exclude(group = "org.postgresql")
        exclude(group = "org.mariadb.jdbc")
    }
    implementation(libs.configlang.minestom)
    implementation(libs.minestom)

    implementation(libs.log4j.core)
    implementation(libs.log4j.slf4j2.impl)
}

application {
    mainClass = "com.oxipro.idcraft.minestom.IDCraftMinestomServer"
}

tasks.shadowJar {
    archiveBaseName.set("idcraft-minestom-server")
    archiveClassifier.set("")
    archiveVersion.set("")
    mergeServiceFiles()
    relocate("net.byteflux.libby", "com.oxipro.idcraft.libs.libby")
    exclude("com/mysql/**")
    exclude("org/postgresql/**")
    exclude("org/mariadb/jdbc/**")
    manifest {
        attributes(
            "Implementation-Title" to "IDCraft",
            "Implementation-Version" to project.version.toString(),
            "Premain-Class" to "com.oxipro.idcraft.minestom.libs.ClasspathAgent",
            "Agent-Class" to "com.oxipro.idcraft.minestom.libs.ClasspathAgent",
            "Launcher-Agent-Class" to "com.oxipro.idcraft.minestom.libs.ClasspathAgent"
        )
    }
}

publishing {
    publications {
        create<MavenPublication>("shadow") {
            from(components["shadow"])

            groupId = "com.oxipro.idcraft"
            artifactId = "minestom-server"
            version = project.version.toString()
        }
    }
}