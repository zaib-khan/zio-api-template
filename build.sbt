import scala.sys.process.Process

ThisBuild / scalaVersion := "3.3.7"
ThisBuild / organization := "com.example"
ThisBuild / version      := "0.1.0-SNAPSHOT"

val zioVersion        = "2.1.26"
val zioConfigVersion  = "4.0.8"
val zioHttpVersion    = "3.11.4"
val zioLoggingVersion = "2.5.3"

lazy val root = project
  .in(file("."))
  .enablePlugins(BuildInfoPlugin)
  .settings(
    name                      := "zio-backend-template",
    Compile / run / fork      := true,
    Compile / run / mainClass := Some("backend.Main"),
    libraryDependencies ++= Seq(
      "dev.zio"       %% "zio"                 % zioVersion,
      "dev.zio"       %% "zio-http"            % zioHttpVersion,
      "dev.zio"       %% "zio-test"            % zioVersion % Test,
      "dev.zio"       %% "zio-test-sbt"        % zioVersion % Test,
      "dev.zio"       %% "zio-config"          % zioConfigVersion,
      "dev.zio"       %% "zio-config-magnolia" % zioConfigVersion,
      "dev.zio"       %% "zio-config-typesafe" % zioConfigVersion,
      "dev.zio"       %% "zio-logging"         % zioLoggingVersion,
      "dev.zio"       %% "zio-logging-slf4j2"  % zioLoggingVersion,
      "ch.qos.logback" % "logback-classic"     % "1.6.3"
    ),
    testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework")
  )

lazy val startBackend        = taskKey[Unit]("Start the backend")
lazy val startBackendOnDebug = taskKey[Unit]("Start the backend with DEBUG logging")
lazy val startBackendOnWarn  = taskKey[Unit]("Start the backend with WARN logging")
lazy val startBackendOnError = taskKey[Unit]("Start the backend with ERROR logging")
lazy val fmt                 = taskKey[Unit]("Format all Scala and sbt sources")
lazy val fmtCheck            = taskKey[Unit]("Check all Scala and sbt source formatting")

fmt := scalafmtAll.value
fmtCheck := scalafmtCheckAll.value

def startBackendWithLogLevel(level: Option[String]) = Def.task {
  val localEnvironment = loadEnvironmentFile(baseDirectory.value / ".env")
  val environment = localEnvironment ++ sys.env ++ level.map("BACKEND_LOG_LEVEL" -> _)
  val classpath = (Runtime / fullClasspath).value.files.mkString(java.io.File.pathSeparator)
  val javaExecutable =
    javaHome.value.fold("java")(home => (home / "bin" / "java").absolutePath)
  val command = Seq(javaExecutable, "-cp", classpath, "backend.Main")
  val exitCode = Process(command, baseDirectory.value, environment.toSeq: _*).!
  if (exitCode != 0) sys.error(s"Backend exited with code $exitCode")
}

def loadEnvironmentFile(file: File): Map[String, String] = {
  if (!file.isFile) Map.empty
  else IO.readLines(file).flatMap(parseEnvironmentVariable).toMap
}

def parseEnvironmentVariable(rawLine: String): Option[(String, String)] = {
  val line = rawLine.trim
  if (line.isEmpty || line.startsWith("#")) None
  else {
    val assignment = if (line.startsWith("export ")) line.stripPrefix("export ").trim else line
    assignment.split("=", 2).toList match {
      case key :: value :: Nil if key.trim.nonEmpty =>
        Some(key.trim -> removeSurroundingQuotes(value.trim))
      case _ => None
    }
  }
}

def removeSurroundingQuotes(value: String): String = {
  val hasDoubleQuotes = value.length >= 2 && value.head == '"' && value.last == '"'
  val hasSingleQuotes = value.length >= 2 && value.head == '\'' && value.last == '\''
  if (hasDoubleQuotes || hasSingleQuotes) value.substring(1, value.length - 1)
  else value
}

startBackend := startBackendWithLogLevel(None).value
startBackendOnDebug := startBackendWithLogLevel(Some("DEBUG")).value
startBackendOnWarn := startBackendWithLogLevel(Some("WARN")).value
startBackendOnError := startBackendWithLogLevel(Some("ERROR")).value
