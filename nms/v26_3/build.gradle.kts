setupJava(25)

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.unset()
    options.compilerArgs.addAll(listOf("-source", "21", "-target", "21"))
}

dependencies {
    paperweight.paperDevBundle("26.3.build.+")
}

tasks.named("reobfJar") {
    enabled = false
}
