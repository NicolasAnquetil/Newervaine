plugins {
    application
}

repositories {
    mavenLocal()
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation("org.eclipse.jdt:org.eclipse.jdt.core:3.48.0")
    implementation(files(
        "libs/akuhn-util-r28011.jar",
        "libs/fame-java-d6ebd19.jar",
        "libs/famix-java-model-46b86f21.jar"
    ))

    testImplementation(platform("org.junit:junit-bom:5.13.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.17.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "newervaine.Main"
}

tasks.test {
    useJUnitPlatform()
}
