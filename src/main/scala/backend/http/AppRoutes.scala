package backend.http

import backend.example.http.GreetingRoutes
import backend.example.service.GreetingService
import backend.health.HealthRoutes
import zio.http.Routes

object AppRoutes:
  val routes: Routes[GreetingService, Nothing] =
    HealthRoutes.routes ++ GreetingRoutes.routes ++ ApiDocumentation.routes
