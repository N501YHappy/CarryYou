plugins {
    java
    id("com.gradleup.shadow") version "9.0.0-beta4"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21" apply false
}
group = "xyz.n501yhappy"
version = "3.0"

repositories {
    maven("https://mirrors.huaweicloud.com/repository/maven")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    mavenCentral()
    maven("https://oss.sonatype.org/content/groups/public/")
}

dependencies {
    implementation(project(":core"))
}

val reobfAll = tasks.register("reobfAll"); //强制触发所有nms版本的reobf

subprojects {
    afterEvaluate {
        tasks.findByPath("reobf")?.let { reobfTask ->
            reobfAll.configure {
                dependsOn(reobfTask)
            }
        }
    }
}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}
// 插件能否在 1.17.1(Java 17)服务器上运行取决于字节码版本,所以所有模块默认 release 17。
subprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.release = 17
    }
}
tasks.named("assemble").configure {
    dependsOn(tasks.named("shadowJar"))
    dependsOn(tasks.named("reobfAll"))
}
tasks {
    runServer {
        minecraftVersion("1.21.11")
        downloadPlugins {
            github("LunaDeerMC", "Dominion", "v4.9.5-release", "Dominion-4.9.5-release-full.jar")
        }
    }
    shadowJar {
        relocate("adapts.impl", "xyz.n501yhappy.carryyou.adapts")
        relocate("neko.nms", "xyz.n501yhappy.carryyou.nms")

    }
}
