plugins {
    id("java")
}

group = "xyz.n501yhappy.carryyou"
version = rootProject.version;

base {
    archivesName = "carryyou-api"
}

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    mavenCentral()
}
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
}
tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}