package backend

import backend.bootstrap.StartupDisplay
import backend.config.{ApplicationConfig, HttpServerConfig}
import backend.http.AppRoutes
import backend.logging.ApplicationLogger
import zio.*
import zio.http.*
import zio.config.typesafe.*
import zio.logging.backend.SLF4J

object Main extends ZIOAppDefault:

  override val bootstrap: ZLayer[ZIOAppArgs, Any, Any] =
    Runtime.setConfigProvider(ConfigProvider.fromResourcePath()) ++
      (Runtime.removeDefaultLoggers >>> SLF4J.slf4j)

  def run: ZIO[Any, Nothing, ExitCode] =
    loadConfiguration
      .flatMap { case (config, httpConfig) =>
        runApplication(config, httpConfig).foldCauseZIO(
          cause =>
            if cause.isInterruptedOnly then ZIO.succeed(ExitCode.success)
            else
              ApplicationLogger
                .startupFailed(
                  config,
                  httpConfig.host,
                  httpConfig.port,
                  cause
                )
                .as(ExitCode.failure)
          ,
          _ => ZIO.succeed(ExitCode.success)
        )
      }
      .catchAllCause { cause =>
        (ZIO.logError("Application configuration failed") *>
          ZIO.logDebugCause("Configuration failure details", cause)).as(ExitCode.failure)
      }

  private val loadConfiguration =
    ZIO.config(ApplicationConfig.descriptor) <&>
      ZIO.config(HttpServerConfig.descriptor)

  private def runApplication(
      config: ApplicationConfig,
      httpConfig: HttpServerConfig
  ): ZIO[Any, Throwable, Nothing] =
    (for {
      startedAt <- Clock.nanoTime
      _         <- StartupDisplay.display(config)
      _         <- Server.install(AppRoutes.routes)
      port      <- ZIO.serviceWithZIO[Server](_.port)
      started   <- Clock.nanoTime
      _         <- ApplicationLogger.started(
        config,
        httpConfig.host,
        port,
        (started - startedAt) / 1000000L
      )
      never <- ZIO.never
    } yield never).provide(Server.configured())
