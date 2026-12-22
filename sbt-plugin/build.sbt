def isRelease() =
  System.getenv("GITHUB_REPOSITORY") == "scalacenter/sbt-dependency-submission" &&
    System.getenv("GITHUB_WORKFLOW") == "Release"

def isCI = System.getenv("CI") != null

inThisBuild(
  Seq(
    organization := "ch.epfl.scala",
    homepage := Some(uri("https://github.com/scalacenter/sbt-dependency-submission")),
    onLoadMessage := s"Welcome to sbt-github-dependency-submission ${version.value}",
    licenses := List("Apache-2.0" -> uri("http://www.apache.org/licenses/LICENSE-2.0")),
    developers := Developers.all,
    version ~= { dynVer =>
      if (isRelease()) dynVer
      else "3.2.3-SNAPSHOT" // only for local publishing
    },
    // Scalafix settings
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision
  )
)

val scala2 = "2.12.21"
val scala3 = "3.9.0"

val `sbt-github-dependency-submission` = project
  .in(file("."))
  .enablePlugins(SbtPlugin, ContrabandPlugin, JsonCodecPlugin, BuildInfoPlugin)
  .settings(
    name := "sbt-github-dependency-submission",
    pluginCrossBuild / sbtVersion := {
      scalaBinaryVersion.value match {
        case "2.12" => "1.5.8"
        case _      => "2.1.0"
      }
    },
    scalaVersion := scala2,
    crossScalaVersions := Seq(scala2, scala3),
    scalacOptions ++= Seq(
      "-deprecation",
      "-encoding",
      "UTF-8",
      "-feature",
      "-unchecked"
    ) ++ (scalaBinaryVersion.value match {
      case "2.12" => Seq("-Ywarn-unused-import", "-Xsource:3", "-Xfatal-warnings", "-release:8")
      case _      => Seq("-Wunused:imports")
    }),
    libraryDependencies ++= Seq(
      "com.eed3si9n" %% "gigahorse-asynchttpclient" % "0.9.9",
      "org.scalameta" %% "munit" % "1.3.7" % Test
    ),
    buildInfoKeys := Seq[BuildInfoKey](name, version, homepage),
    buildInfoPackage := "ch.epfl.scala",
    buildInfoObject := "SbtGithubDependencySubmission",
    scriptedSbt := (if (scalaBinaryVersion.value == "2.12") "1.13.1" else "2.1.0"),
    scriptedLaunchOpts += s"-Dplugin.version=${version.value}",
    scriptedBufferLog := false,
    // By default sbt-contraband adds the sjson-new version of the sbt that runs this build (sbt 2),
    // which is not binary compatible with the one provided by sbt 1 at runtime
    contrabandSjsonNewVersion := {
      scalaBinaryVersion.value match {
        case "2.12" => "0.10.1"
        case _      => contrabandSjsonNewVersion.value
      }
    },
    Compile / generateContrabands / contrabandFormatsForType := ContrabandConfig.getFormats,
    scriptedDependencies :=
      publishLocal.value
  )
