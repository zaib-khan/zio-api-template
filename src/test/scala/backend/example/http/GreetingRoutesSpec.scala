package backend.example.http

import backend.example.service.GreetingService
import zio.*
import zio.http.*
import zio.test.*

object GreetingRoutesSpec extends ZIOSpecDefault:
  private def post(json: String) =
    GreetingRoutes.routes.runZIO(
      Request
        .post("/greetings", Body.fromString(json))
        .addHeader(Header.ContentType(MediaType.application.json))
    )

  def spec = suite("Greeting routes")(
    test("returns a greeting") {
      for
        response <- post("""{"name":"Zaib"}""")
        body     <- response.body.asString
      yield assertTrue(response.status == Status.Ok, body == """{"message":"Bonjour Zaib !"}""")
    },
    test("rejects a blank name") {
      for
        response <- post("""{"name":"  "}""")
        body     <- response.body.asString
      yield assertTrue(
        response.status == Status.BadRequest,
        body == """{"code":"invalid_name","message":"Name must not be empty"}"""
      )
    }
  ).provide(GreetingService.live, Scope.default)
