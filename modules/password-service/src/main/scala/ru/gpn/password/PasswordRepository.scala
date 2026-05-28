package ru.gpn.password

import ru.gpn.password.models.PasswordRecord
import zio.*

trait PasswordRepository:
  def create(password: String): ZIO[Any,Throwable, Unit]

  def get(id: Long): ZIO[Any,Throwable, Option[PasswordRecord]]

  def search(query: String): ZIO[Any,Throwable, List[PasswordRecord]]

  def update(id: Long, password: String): ZIO[Any,Throwable, Unit]

  def delete(id: Long): ZIO[Any,Throwable, Unit]
