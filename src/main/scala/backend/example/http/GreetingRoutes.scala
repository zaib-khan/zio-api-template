package backend.example.http

import backend.example.domain.Greeting
import backend.example.service.GreetingService
import backend.example.service.usecase.CreateGreeting
import zio.ZIO
import zio.http.*

object GreetingRoutes:
  val routes: Routes[GreetingService, Nothing] = Routes(
    Method.GET / "greeting" -> handler(Response.text(Greeting("World").message)),
    GreetingEndpoints.create.implement { request =>
      ZIO
        .serviceWithZIO[GreetingService](
          _.create(CreateGreeting.CreateGreetingRequest(request.name))
        )
        .map(GreetingResponse.apply)
        .mapError(_ => GreetingHttpError("invalid_name", "Name must not be empty"))
    }
  )
