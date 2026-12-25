pluginManagement {
	repositories {
		maven { url = uri("https://maven.fabricmc.net/") }
		maven { url = uri("https://maven.kikugie.dev/releases") }
		maven { url = uri("https://maven.neoforged.net/releases/") }
		mavenCentral()
		gradlePluginPortal()
	}
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
	id("dev.kikugie.stonecutter") version "0.7.10"
	id("net.neoforged.moddev") version "2.0.141" apply false
}

stonecutter {
	kotlinController = true
	centralScript = "build.gradle"

	create(rootProject) {
		version("1.20.1-fabric", "1.20.1")
		version("1.21.1-fabric", "1.21.1")
		version("1.21.1-neoforge", "1.21.1").buildscript = "build.neoforge.gradle"
		vcsVersion = "1.20.1-fabric"
	}
}

rootProject.name = "aqua-alta"
