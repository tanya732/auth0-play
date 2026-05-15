name := "auth0-play-root"
organization := "com.auth0"
version := "1.0.0-beta.1"

ThisBuild / scalaVersion := "2.13.15"
ThisBuild / javacOptions ++= Seq("-source", "17", "-target", "17")

// The wrapper library
lazy val library = (project in file("library"))
  .settings(
    name := "auth0-play",
    crossPaths := false,
    autoScalaLibrary := false,
    libraryDependencies ++= Seq(
      // Core SDK (published independently, no framework dependencies)
      // Exclude Jackson — Play manages its own Jackson version
      "com.auth0" % "auth0-api-java" % "1.0.0-beta.1" exclude("com.fasterxml.jackson.core", "jackson-databind"),

      // Play Framework (provided — the consuming app brings these)
      "org.playframework" %% "play-guice" % "3.0.6" % Provided,
      "org.playframework" %% "play" % "3.0.6" % Provided,
      "org.playframework" %% "play-java" % "3.0.6" % Provided,
      "org.playframework" %% "play-filters-helpers" % "3.0.6" % Provided,

      // Test dependencies
      "org.playframework" %% "play-test" % "3.0.6" % Test,
      "org.junit.jupiter" % "junit-jupiter" % "5.10.2" % Test,
      "org.mockito" % "mockito-core" % "5.11.0" % Test,
      "org.assertj" % "assertj-core" % "3.25.3" % Test
    ),
    publishMavenStyle := true,
    licenses := Seq("MIT" -> url("https://opensource.org/licenses/MIT"))
  )

// The example application
lazy val example = (project in file("example"))
  .enablePlugins(PlayJava)
  .dependsOn(library)
  .settings(
    name := "auth0-play-example",
    crossPaths := false,
    autoScalaLibrary := false,
    libraryDependencies ++= Seq(
      guice
    ),
    // Don't publish the example
    publish / skip := true
  )

// Root aggregates both
lazy val root = (project in file("."))
  .aggregate(library, example)
  .settings(
    publish / skip := true
  )
