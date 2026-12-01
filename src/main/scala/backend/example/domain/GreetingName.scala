package backend.example.domain

final case class GreetingName private (value: String)

object GreetingName:
  enum Error:
    case Empty

  def from(value: String): Either[Error, GreetingName] =
    val trimmed = value.trim
    if trimmed.isEmpty then Left(Error.Empty) else Right(GreetingName(trimmed))
