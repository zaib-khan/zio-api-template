package backend.example.http

import zio.http.*
import zio.http.endpoint.Endpoint

object GreetingEndpoints:
  val create = Endpoint(Method.POST / "greetings")
    .in[GreetingRequest](MediaType.application.json)
    .out[GreetingResponse](Status.Ok, MediaType.application.json)
    .outError[GreetingHttpError](Status.BadRequest, MediaType.application.json)
    .tag("Greetings")
