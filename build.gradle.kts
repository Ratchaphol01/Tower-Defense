import org.gradle.external.javadoc.JavadocMemberLevel
import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "progmeth_2025_3"
version = "1.0-SNAPSHOT"
val javafxVersion = "25.0.4"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

application {
    mainClass.set("application.Main")
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics,javafx.media")
}

javafx {
    version = javafxVersion
    modules("javafx.controls", "javafx.graphics", "javafx.media")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        docEncoding = "UTF-8"
        charSet = "UTF-8"
        memberLevel = JavadocMemberLevel.PRIVATE
        windowTitle = "Tower Defense JavaDoc"
        docTitle = "Tower Defense JavaDoc"
        noTimestamp()
    }
}

tasks.processResources {
    exclude("**/.DS_Store", "**/.gitkeep")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "application.Launcher"
    }
    from(sourceSets.main.get().allJava) {
        into("sources")
    }
    from("AUDIO_CREDITS.md") {
        into("META-INF")
    }
    from(configurations.runtimeClasspath) {
        for (module in listOf("base", "graphics", "controls", "media")) {
            include("javafx-$module-$javafxVersion-*.jar")
        }
        rename { filename -> filename.substringBefore("-$javafxVersion") + ".jar" }
        into("META-INF/javafx")
    }
}
