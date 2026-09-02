package backend.http

import backend.example.http.GreetingRoutes
import backend.health.HealthRoutes

import zio.http.Routes

object AppRoutes:
  val routes: Routes[Any, Nothing] =
    HealthRoutes.routes ++ GreetingRoutes.routes
