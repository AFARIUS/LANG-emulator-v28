plugins {
    java
    application
    antlr
}

group = "ikbo2025"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    antlr("org.antlr:antlr4:4.13.1")
    implementation("org.yaml:snakeyaml:2.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("Main")
}

tasks.generateGrammarSource {
    maxHeapSize = "64m"
    arguments = arguments + listOf("-visitor")
    packageName = "parser"
    outputDirectory = file("build/generated-src/antlr/main/parser")
}

tasks.compileJava {
    dependsOn(tasks.generateGrammarSource)
}
tasks.compileTestJava {
    dependsOn(tasks.generateGrammarSource)
}
tasks.test {
    dependsOn(tasks.generateGrammarSource)
    useJUnitPlatform()
}