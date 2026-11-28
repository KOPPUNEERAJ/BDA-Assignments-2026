ThisBuild / scalaVersion := "2.12.18"
ThisBuild / organization := "edu.amrita.bda"
ThisBuild / version := "1.0.0"

lazy val sparkVersion = "3.5.6"

lazy val root = (project in file("."))
  .settings(
    name := "BDA-Assignments-2026",
    Compile / unmanagedSourceDirectories ++= Seq(
      baseDirectory.value / "assignment-1-rdds" / "src" / "main" / "scala",
      baseDirectory.value / "assignment-2-dataframes" / "src" / "main" / "scala",
      baseDirectory.value / "assignment-3-mllib" / "src" / "main" / "scala"
    ),
    libraryDependencies ++= Seq(
      "org.apache.spark" %% "spark-core" % sparkVersion,
      "org.apache.spark" %% "spark-sql" % sparkVersion,
      "org.apache.spark" %% "spark-mllib" % sparkVersion
    ),
    Compile / run / fork := true,
    Compile / run / javaOptions ++= Seq(
      "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/java.lang=ALL-UNNAMED",
      "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
      "--add-opens=java.base/java.nio=ALL-UNNAMED",
      "--add-opens=java.base/java.util=ALL-UNNAMED"
    ),
    Test / fork := true
  )
