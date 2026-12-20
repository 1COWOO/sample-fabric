import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("net.fabricmc.fabric-loom-remap")
	`maven-publish`
	id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
	mavenCentral()
	maven("https://maven.nucleoid.xyz")
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	mappings("net.fabricmc:yarn:${providers.gradleProperty("yarn_mappings").get()}:v2")
	modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API & Kotlin
	modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	modImplementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

	// Cloud Command Framework
	modImplementation(include("org.incendo:cloud-fabric:${providers.gradleProperty("cloud_fabric_version").get()}")!!)
	implementation(include("org.incendo:cloud-kotlin-extensions:${providers.gradleProperty("cloud_kotlin_version").get()}")!!)
//	modImplementation(include("net.kyori:adventure-platform-fabric:${providers.gradleProperty("adventure_fabric_version").get()}")!!)
//	modImplementation(include("eu.pb4:sgui:${providers.gradleProperty("sgui_version").get()}")!!)

//	val configurateVer = providers.gradleProperty("configurate_version").get()
//	implementation(include("io.leangen.geantyref:geantyref:${providers.gradleProperty("geantyref_version").get()}")!!)
//	implementation(include("org.yaml:snakeyaml:${providers.gradleProperty("snakeyaml_version").get()}")!!)
//	implementation(include("org.spongepowered:configurate-yaml:$configurateVer")!!)
//	implementation(include("org.spongepowered:configurate-extra-kotlin:$configurateVer")!!)
//	implementation(include("org.spongepowered:configurate-core:$configurateVer")!!)

	// MCCoroutine (필요 시 주석 해제)
//	val mccoroutineVer = providers.gradleProperty("mccoroutine_version").get()
//	implementation(include("com.github.shynixn.mccoroutine:mccoroutine-fabric-api:$mccoroutineVer")!!)
//	implementation(include("com.github.shynixn.mccoroutine:mccoroutine-fabric-core:$mccoroutineVer")!!)
}


tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 17
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_17
	}
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
