package backend.example.service.usecase

import backend.example.domain.GreetingName
import zio.{IO, ZIO}

final case class CreateGreeting private[service] ():
  def execute(request: CreateGreeting.CreateGreetingRequest): IO[CreateGreeting.Error, String] =
    ZIO
      .fromEither(GreetingName.from(request.name))
      .mapError(_ => CreateGreeting.Error.InvalidName)
      .map(name => s"Bonjour ${name.value} !")

object CreateGreeting:
  final case class CreateGreetingRequest(name: String)
  enum Error:
    case InvalidName
