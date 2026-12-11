plugins {
    java
    application
    antlr
}

group = "ru.mirea.ikbo2025"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    antlr("org.antlr:antlr4:4.13.1")
    implementation("org.yaml:snakeyaml:2.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

application {
    mainClass.set("ru.mirea.ikbo2025.Main")
}

tasks.generateGrammarSource {
    maxHeapSize = "64m"
    arguments = arguments + listOf("-visitor", "-package", "ru.mirea.ikbo2025.parser")
    outputDirectory = file("build/generated-src/antlr/main/ru/mirea/ikbo2025/parser")
}

tasks.test {
    useJUnitPlatform()
}