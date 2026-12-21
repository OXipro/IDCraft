plugins {
    `java-library`
}

dependencies {
    api(project(":api"))
    api(project(":redis-provider"))
    implementation(variantOf(libs.shulker.server.agent) { classifier("minestom") })
    compileOnly("com.oxipro.optimalchoice:oc-api:1.0")
    implementation(libs.minestom)
    implementation("org.yaml:snakeyaml:2.2")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.25")
}
