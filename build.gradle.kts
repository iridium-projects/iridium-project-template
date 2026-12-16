plugins {
    id("cc.asylum.iridium") version "27.0.0"
}

group = "com.example.iridium"
version = "0.1.0"

iridium {
    dev {
        hotReload.set(true)
        restartOnSchemaChange.set(true)
    }
}

dependencies {
    implementation("cc.asylum:iridium-openapi")
    implementation("cc.asylum:iridium-actuator")

    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
