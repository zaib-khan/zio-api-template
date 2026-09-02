package backend.bootstrap

import backend.config.ApplicationConfig
import buildinfo.BuildInfo
import zio.{UIO, ZIO}

object StartupDisplay:
  def display(config: ApplicationConfig): UIO[Unit] =
    ZIO.succeed {
      println(
        s"""
           |============================================================
           |Application : ${config.applicationName}
           |Version     : ${BuildInfo.version}
           |Environment : ${config.environment}
           |Stack       : Scala 3 | ZIO | ZIO HTTP
           |============================================================
           |Starting backend...
           |""".stripMargin
      )
    }
