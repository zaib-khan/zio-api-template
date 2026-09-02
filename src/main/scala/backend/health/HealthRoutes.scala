package backend.health

import zio.http.*

object HealthRoutes:

  val routes: Routes[Any, Nothing] =
    Routes(
      Method.GET / "health" ->
        handler(Response.text("Backend is running"))
    )
