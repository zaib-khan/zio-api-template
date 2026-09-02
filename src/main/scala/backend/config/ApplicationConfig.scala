package backend.config

import zio.Config

final case class ApplicationConfig(
    applicationName: String,
    environment: String
)

object ApplicationConfig:

  val descriptor: Config[ApplicationConfig] =
    (
      Config.string("application-name") ++
        Config.string("environment")
    )
      .map(ApplicationConfig.apply)
      .nested("backend")
