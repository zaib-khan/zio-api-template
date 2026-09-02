package backend.example.domain

import zio.test.*

object GreetingSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Nothing] =
    suite("Greeting")(
      test("renders a greeting") {
        assertTrue(Greeting("Developer").message == "Hello, Developer!")
      }
    )
