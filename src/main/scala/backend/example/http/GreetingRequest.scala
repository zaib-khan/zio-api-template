package backend.example.http

import zio.schema.{DeriveSchema, Schema}

final case class GreetingRequest(name: String)
object GreetingRequest:
  given Schema[GreetingRequest] = DeriveSchema.gen[GreetingRequest]
