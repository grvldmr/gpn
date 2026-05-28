package ru.gpn.password.models

import zio.json.*

final case class PasswordRecord(
    id: Long,
    password: String
) derives JsonCodec

final case class CreatePasswordRequest(
    password: String
) derives JsonCodec

final case class UpdatePasswordRequest(
    id: Long,
    password: String
) derives JsonCodec

