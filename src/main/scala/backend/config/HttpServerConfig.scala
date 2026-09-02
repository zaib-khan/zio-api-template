package backend.config

import zio.Config

final case class HttpServerConfig(
    host: String,
    port: Int
)

object HttpServerConfig:

  val descriptor: Config[HttpServerConfig] =
    (
      Config.string("binding-host") ++
        Config.int("binding-port")
    )
      .map(HttpServerConfig.apply)
      .nested("zio", "http", "server")
