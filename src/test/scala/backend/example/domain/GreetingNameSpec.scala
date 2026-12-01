package backend.example.domain

import zio.test.*

object GreetingNameSpec extends ZIOSpecDefault:
  def spec = suite("GreetingName")(
    test("rejects empty and blank names") {
      assertTrue(GreetingName.from("") == Left(GreetingName.Error.Empty)) &&
      assertTrue(GreetingName.from(" \t ") == Left(GreetingName.Error.Empty))
    },
    test("trims a valid name") {
      assertTrue(GreetingName.from(" Zaib ").map(_.value) == Right("Zaib"))
    }
  )
