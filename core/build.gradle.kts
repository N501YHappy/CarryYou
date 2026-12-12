import org.gradle.kotlin.dsl.repositories

plugins {
    java
}

group = rootProject.group
version = rootProject.version
repositories {
    maven("https://mirrors.huaweicloud.com/repository/maven")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    mavenCentral()
    maven("https://oss.sonatype.org/content/groups/public/")

    maven("https://maven.enginehub.org/repo/") //Worldguard
}
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.17-R0.1-SNAPSHOT")

    implementation("net.kyori:adventure-text-serializer-ansi:5.2.0")
    implementation("net.kyori:adventure-text-minimessage:4.22.0")
    implementation("net.kyori:adventure-text-serializer-legacy:5.2.0")


    compileOnly(rootProject.fileTree("libs"))
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.0")

    compileOnly("cn.lunadeer:DominionAPI:4.7.3")

    implementation(project(":adapts:shared"))
    implementation(project(":adapts:folia"))
    implementation(project(":adapts:bukkit"))

    implementation(project(":plugin-api"))

    File("nms").listFiles()?.forEach { file ->
        if (File(file, "build.gradle.kts").exists()) {
            if(file.name.startsWith("v26")){
                implementation(project(":nms:${file.name}",configuration = "shadowRuntimeElements"))
            }else if(file.name.equals("shared")){
                implementation(project(":nms:${file.name}"))
            }else {
                implementation(project(":nms:${file.name}",configuration = "reobf"))
            }
        }
    }
}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}
tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}

tasks.processResources {
    outputs.upToDateWhen { false }

    filesMatching("plugin.yml") {
        expand(project.properties)
    }
}
