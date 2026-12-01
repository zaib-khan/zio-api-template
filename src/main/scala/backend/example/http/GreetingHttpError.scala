package backend.example.http

import zio.schema.{DeriveSchema, Schema}

final case class GreetingHttpError(code: String, message: String)
object GreetingHttpError:
  given Schema[GreetingHttpError] = DeriveSchema.gen[GreetingHttpError]
