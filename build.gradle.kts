plugins {
    application
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("com.example.explainablehci.Main")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.register<JavaExec>("verifyMvp") {
    group = "verification"
    description = "Runs the lightweight explainable HCI MVP regression checks."
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.example.explainablehci.AgentRegressionTest")
}

tasks.named("check") {
    dependsOn("verifyMvp")
}
