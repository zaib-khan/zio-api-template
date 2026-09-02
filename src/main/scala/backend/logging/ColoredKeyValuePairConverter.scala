package backend.logging

import ch.qos.logback.classic.pattern.ClassicConverter
import ch.qos.logback.classic.spi.ILoggingEvent

import scala.jdk.CollectionConverters.*

final class ColoredKeyValuePairConverter extends ClassicConverter:
  override def convert(event: ILoggingEvent): String =
    Option(event.getKeyValuePairs)
      .fold(Seq.empty)(_.asScala.toSeq)
      .map { pair =>
        val key   = escape(String.valueOf(pair.key))
        val value = escape(String.valueOf(pair.value))

        s"$Magenta$key=\"$Cyan$value$Magenta\"$Reset"
      }
      .mkString(" ")

  private def escape(value: String): String =
    value
      .replace("\\", "\\\\")
      .replace("\"", "\\\"")
      .replace("\n", "\\n")
      .replace("\r", "\\r")
      .replace("\t", "\\t")

  private val Cyan    = "\u001b[36m"
  private val Magenta = "\u001b[35m"
  private val Reset   = "\u001b[0m"
