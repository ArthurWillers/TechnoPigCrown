plugins {
    java
}

group = "com.technopigcrown"
version = findProperty("releaseVersion")?.toString() ?: "2.0.0"

repositories {
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
    mavenCentral {
        content {
            excludeGroupByRegex("io\\.papermc.*")
        }
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.6-R0.1-SNAPSHOT")
}

val buildResourcePack = tasks.register<Zip>("buildResourcePack") {
    archiveFileName.set("technopigcrown-pack.zip")
    destinationDirectory.set(layout.buildDirectory.dir("generated-resources"))
    from("resource-pack")
}

val buildOptifineResourcePack = tasks.register<Zip>("buildOptifineResourcePack") {
    archiveFileName.set("TechnoPigCrown-OptiFine-ETF.zip")
    destinationDirectory.set(layout.buildDirectory.dir("generated-resources"))
    from("resource-pack-optifine")
}

tasks.processResources {
    dependsOn(buildResourcePack)
    from(buildResourcePack)
    filteringCharset = "UTF-8"
    filesMatching("paper-plugin.yml") {
        expand("version" to project.version)
    }
}

tasks.assemble {
    dependsOn(buildOptifineResourcePack)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.jar {
    archiveBaseName.set("TechnoPigCrown")
    archiveVersion.set(project.version.toString())
}
