package backend.shared.domain

import java.util.UUID

trait ID:
  val id: UUID

  def getValue: UUID = id
