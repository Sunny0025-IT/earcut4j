import com.vanniktech.maven.publish.SonatypeHost

plugins {
    java
    `java-library`
    alias(libs.plugins.maven.publish)
    signing
}

apply(from = "version.gradle.kts")


java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
    withSourcesJar()
    // Temporarily disable javadoc jar to fix dependency issue
    // withJavadocJar()
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.bundles.test)
}

tasks.test {
    useJUnitPlatform()
}

// Configure signing
signing {
    val privateKeyFile = file("/Volumes/DATA/MapVina/private-key.asc")
    if (privateKeyFile.exists()) {
        val privateKey = privateKeyFile.readText()
        val password = project.findProperty("signing.password") as String? ?: System.getenv("SIGNING_PASSWORD")
        val keyId = project.findProperty("signing.keyId") as String? ?: "8B10EF76"
        useInMemoryPgpKeys(keyId, privateKey, password)
    }
}

// Create a lazy version provider that only executes during publishing
val versionProvider = provider {
    if (gradle.startParameter.taskNames.any { it.contains("publish") }) {
        @Suppress("UNCHECKED_CAST")
        val getVersionFunc = extra["getVersionFromGitTag"] as () -> String
        getVersionFunc()
    } else {
        "3.0.0" // fallback for non-publishing tasks
    }
}

mavenPublishing {
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
    signAllPublications()

    coordinates("io.github.mapvina", "earcut4j", versionProvider.get())

    pom {
        name = "earcut4j"
        description = "A Java port of the earcut polygon triangulation library, based on the JavaScript version from @mapbox/earcut"
        inceptionYear = "2020"
        url = "https://github.io/github/mapvina/earcut4j"
        licenses {
            license {
                name = "ISC License"
                url = "https://github.io/github/mapvina/earcut4j/blob/main/LICENSE"
                distribution = "https://github.io/github/mapvina/earcut4j/blob/main/LICENSE"
            }
        }
        developers {
            developer {
                id = "mapvina"
                name = "MapVina"
                email = "support@mapvina.com"
                url = "https://mapvina.com"
            }
        }
        scm {
            url = "https://github.io/github/mapvina/earcut4j"
            connection = "scm:git:git://github.io/github/mapvina/earcut4j.git"
            developerConnection = "scm:git:ssh://git@github.io/github/mapvina/earcut4j.git"
        }
    }
}
