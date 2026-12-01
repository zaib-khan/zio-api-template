package backend.example.service

import backend.example.service.usecase.CreateGreeting
import zio.{IO, ULayer, ZLayer}

final class GreetingService private (createGreeting: CreateGreeting):
  def create(request: CreateGreeting.CreateGreetingRequest): IO[CreateGreeting.Error, String] =
    createGreeting.execute(request)

object GreetingService:
  val live: ULayer[GreetingService] = ZLayer.succeed(new GreetingService(CreateGreeting()))
