package backend.example.http

import backend.example.domain.Greeting
import zio.http.*

object GreetingRoutes:
  val routes: Routes[Any, Nothing] =
    Routes(
      Method.GET / "greeting" ->
        handler(Response.text(Greeting("World").message))
    )
