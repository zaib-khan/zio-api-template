package backend.example.domain

final case class Greeting(name: String):
  def message: String = s"Hello, $name!"
