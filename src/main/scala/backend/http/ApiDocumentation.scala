package backend.http

import backend.example.http.GreetingEndpoints
import buildinfo.BuildInfo
import zio.http.*
import zio.http.endpoint.openapi.{OpenAPIGen, SwaggerUI}

object ApiDocumentation:
  val openApi =
    OpenAPIGen.fromEndpoints("ZIO Backend Template", BuildInfo.version, GreetingEndpoints.create)
  val routes: Routes[Any, Nothing] =
    SwaggerUI.routes("docs", openApi).handleError(response => response)
