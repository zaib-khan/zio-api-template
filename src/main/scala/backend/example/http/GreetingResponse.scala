package backend.example.http

import zio.schema.{DeriveSchema, Schema}

final case class GreetingResponse(message: String)
object GreetingResponse:
  given Schema[GreetingResponse] = DeriveSchema.gen[GreetingResponse]
