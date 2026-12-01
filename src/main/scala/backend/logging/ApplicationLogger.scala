package backend.logging

import buildinfo.BuildInfo
import backend.config.ApplicationConfig

import zio.{Cause, UIO, ZIO}

object ApplicationLogger:

  def started(
      config: ApplicationConfig,
      host: String,
      port: Int,
      startupDurationMs: Long
  ): UIO[Unit] =
    withApplicationContext(config) {
      event("application.started") {
        ZIO.logAnnotate("host", host) {
          ZIO.logAnnotate("port", port.toString) {
            ZIO.logAnnotate(
              "startupDurationMs",
              startupDurationMs.toString
            ) {
              ZIO.logInfo("Application started")
            }
          }
        }
      }
    }

  def configurationFailed(reason: String): UIO[Unit] =
    ZIO.logAnnotate("version", BuildInfo.version) {
      event("application.configuration.failed") {
        ZIO.logAnnotate("reason", reason) {
          ZIO.logError("Application configuration failed")
        }
      }
    }

  def startupFailed(
      config: ApplicationConfig,
      host: String,
      port: Int,
      cause: Cause[Any]
  ): UIO[Unit] =
    for {
      _ <- withApplicationContext(config) {
        event("application.startup.failed") {
          ZIO.logAnnotate("host", host) {
            ZIO.logAnnotate("port", port.toString) {
              ZIO.logAnnotate("reason", failureReason(cause)) {
                ZIO.logError("Application startup failed") *>
                  ZIO.logDebugCause("Startup failure details", cause)
              }
            }
          }
        }
      }
    } yield ()

  private def failureReason(cause: Cause[Any]): String =
    cause.failureOption
      .collect { case error: Throwable =>
        Option(error.getMessage).getOrElse(error.getClass.getSimpleName)
      }
      .orElse(
        cause.dieOption
          .map(error => Option(error.getMessage).getOrElse(error.getClass.getSimpleName))
      )
      .getOrElse("Unknown startup failure")

  private def event[R, E, A](
      name: String
  )(
      effect: ZIO[R, E, A]
  ): ZIO[R, E, A] =
    ZIO.logAnnotate("event", name)(effect)

  private def withApplicationContext[R, E, A](
      config: ApplicationConfig
  )(
      effect: ZIO[R, E, A]
  ): ZIO[R, E, A] =
    ZIO.logAnnotate("application", config.applicationName) {
      ZIO.logAnnotate("environment", config.environment) {
        ZIO.logAnnotate("version", BuildInfo.version)(effect)
      }
    }
