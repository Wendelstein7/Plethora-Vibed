import net.fabricmc.loom.task.prod.ClientProductionRunTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  val kotlinVersion: String by System.getProperties()
  kotlin("jvm").version(kotlinVersion)

  id("net.fabricmc.fabric-loom") version "1.19.7"
  id("maven-publish")
  id("signing")
  id("com.modrinth.minotaur") version "2.+"
}

val modVersion: String by project
val mavenGroup: String by project

val minecraftVersion: String by project
val minecraftTargetVersion: String by project
val loaderVersion: String by project
val loaderTargetVersion: String by project
val fabricKotlinVersion: String by project
val fabricVersion: String by project

val ccVersion: String by project
val ccMcVersion: String by project
val ccTargetVersion: String by project

val configurateVersion: String by project
val clothConfigVersion: String by project
val modMenuVersion: String by project

val trinketsVersion: String by project



val archivesBaseName = "plethora"
version = modVersion
group = mavenGroup

java {
  sourceCompatibility = JavaVersion.VERSION_25
  targetCompatibility = JavaVersion.VERSION_25
  withSourcesJar()
}

sourceSets.all {
  tasks.named(compileJavaTaskName, JavaCompile::class.java) {
    // Explicitly set release, as that limits the APIs we can use to the right version of Java.
    options.release = 25
  }
}

kotlin {
  compilerOptions {
    jvmTarget = JvmTarget.JVM_25
  }
}

repositories {
  maven("https://maven.squiddev.cc/") {
    content {
      includeGroup("cc.tweaked")
    }
  }

  maven("https://maven.shedaniel.me") {
    // cloth-config
    content {
      includeGroup("me.shedaniel.cloth")
    }
  }

  maven("https://maven.terraformersmc.com/releases") {
    // mod-menu
    content {
      includeGroup("com.terraformersmc")
    }
  }

  maven("https://maven.nucleoid.xyz/releases") {
    // Trinkets Updated
    content {
      includeGroup("eu.pb4")
    }
  }
}

loom {
  splitEnvironmentSourceSets()
  accessWidenerPath = file("src/main/resources/plethora.accesswidener")

  mods {
    register("plethora") {
      sourceSet(sourceSets.main.get())
      sourceSet(sourceSets["client"])
    }
  }
}

fabricApi {
  configureDataGeneration {
    client = true
    modId = archivesBaseName
    outputDirectory = file("src/generated/resources")
  }

  configureTests {
    createSourceSet = true
    modId = "plethora-test"
  }
}

dependencies {
  minecraft("com.mojang", "minecraft", minecraftVersion)
  implementation("net.fabricmc", "fabric-loader", loaderVersion)
  implementation("net.fabricmc.fabric-api", "fabric-api", fabricVersion)
  implementation("net.fabricmc", "fabric-language-kotlin", fabricKotlinVersion)

  // CC: Tweaked
  api("cc.tweaked:cc-tweaked-$ccMcVersion-fabric:$ccVersion")

  implementation("eu.pb4:trinkets:$trinketsVersion")

  // Fixes @Nonnull and @Nullable annotations
  compileOnly("com.google.code.findbugs:jsr305:3.0.2")
  "clientCompileOnly"("com.google.code.findbugs:jsr305:3.0.2")

  implementation(include("org.spongepowered", "configurate-core", configurateVersion))
  implementation(include("org.spongepowered", "configurate-hocon", configurateVersion))
  implementation(include("io.leangen.geantyref", "geantyref", "1.3.13"))
  implementation(include("com.typesafe", "config", "1.4.2"))

  "clientImplementation"("me.shedaniel.cloth:cloth-config-fabric:$clothConfigVersion") {
    exclude("net.fabricmc.fabric-api")
  }
  include("me.shedaniel.cloth", "cloth-config-fabric", clothConfigVersion)

  "clientImplementation"("com.terraformersmc:modmenu:$modMenuVersion")
  "gametestCompileOnly"("com.terraformersmc:modmenu:$modMenuVersion")

  // Mods which are needed to run the final jar, see runProductionClientGameTest
  productionRuntimeMods("net.fabricmc.fabric-api:fabric-api:$fabricVersion") { isTransitive = false }
  productionRuntimeMods(fabricApi.module("fabric-client-gametest-api-v1", fabricVersion))
  productionRuntimeMods("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion") { isTransitive = false }
  productionRuntimeMods("cc.tweaked:cc-tweaked-$ccMcVersion-fabric:$ccVersion") { isTransitive = false }
  productionRuntimeMods("eu.pb4:trinkets:$trinketsVersion") { isTransitive = false }
}

tasks {
  processResources {
    val props = mapOf(
      "version" to project.version,
      "minecraft_target_version" to minecraftTargetVersion,
      "fabric_kotlin_version" to fabricKotlinVersion,
      "loader_version" to loaderTargetVersion,
      "fabric_version" to fabricVersion,
      "cc_target_version" to ccTargetVersion,
      "trinkets_version" to trinketsVersion,
    )
    inputs.properties(props)

    filesMatching("fabric.mod.json") { expand(props) }
  }

  jar {
    val name = archivesBaseName
    from("LICENSE") {
      rename { "${it}_$name" }
    }

    destinationDirectory = layout.buildDirectory.dir("final")
    archiveVersion = "$modVersion+mc$minecraftVersion"
  }

  val gametestJar by registering(Jar::class) {
    from(sourceSets["gametest"].output)
    archiveClassifier = "gametest"
  }

  // Runs the client tests using the final jar, launching the game in the same way as a normal launcher.
  register<ClientProductionRunTask>("runProductionClientGameTest") {
    group = "verification"
    mods.from(gametestJar)
    jvmArgs.add("-Dfabric.client.gametest")
    runDir = layout.buildDirectory.dir("run/productionClientGameTest")
  }
}

modrinth {
  token.set(findProperty("modrinthApiKey") as String? ?: "")
  projectId.set("LDfFdCXe")
  versionNumber.set("$minecraftVersion-$modVersion")
  versionName.set(modVersion)
  versionType.set("release")
  uploadFile.set(tasks.jar as Any)
  changelog.set("Release notes can be found on the [GitHub repository](https://github.com/SwitchCraftCC/Plethora-Fabric/commits/$minecraftVersion).")
  gameVersions.add(minecraftVersion)
  loaders.add("fabric")

  syncBodyFrom.set(provider { file("README.md").readText() })

  dependencies {
    required.project("fabric-api")
    required.project("fabric-language-kotlin")
    required.project("cc-tweaked")
    required.project("trinkets")
  }
}

tasks.modrinth { dependsOn(tasks.modrinthSyncBody) }
tasks.publish { dependsOn(tasks.modrinth) }

publishing {
  publications {
    register("mavenJava", MavenPublication::class) {
      from(components["java"])
    }
  }

  repositories {
    maven {
      name = "lemmmyRepo"
      url = uri("https://repo.lem.sh/releases")

      if (!System.getenv("MAVEN_USERNAME").isNullOrEmpty()) {
        credentials {
          username = System.getenv("MAVEN_USERNAME")
          password = System.getenv("MAVEN_PASSWORD")
        }
      } else {
        credentials(PasswordCredentials::class)
      }

      authentication {
        create<BasicAuthentication>("basic")
      }
    }
  }
}
