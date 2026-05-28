package ru.gpn.password

import ru.gpn.password.models.PasswordRecord
import zio.*
import zio.interop.catz.*
import doobie.*
import doobie.implicits.given
import doobie.postgres.implicits.*
import doobie.util.transactor.Transactor

case class PostgresPasswordRepository(xa: Transactor[Task]) extends PasswordRepository:
  override def create(password: String): ZIO[Any,Throwable, Unit] =
   sql"""
         INSERT INTO passwords (password)
         VALUES ($password)
          """.update.run.transact(xa).unit

  override def get(id: Long): ZIO[Any,Throwable, Option[PasswordRecord]] =
    sql"""
          SELECT id,password
          FROM passwords
          WHERE id = $id
      """.query[PasswordRecord].option.transact(xa)

  override def search(query: String): ZIO[Any,Throwable, List[PasswordRecord]] ={
    val pattern = s"%$query%"
    sql"""
          SELECT id, password
          FROM passwords
          WHERE password  LIKE $pattern
    """.query[PasswordRecord].to[List].transact(xa)
  }

  override def update(id: Long, password: String): ZIO[Any,Throwable, Unit] =
    sql"""
          UPDATE passwords
          SET password = $password
          WHERE id = $id
    """.update.run.transact(xa).unit

  override def delete(id: Long): ZIO[Any,Throwable, Unit] =
    sql"""
          DELETE FROM passwords
          WHERE id = $id
    """.update.run.transact(xa).unit

object PostgresPasswordRepository {
  val live: ZLayer[Transactor[Task], Nothing, PasswordRepository] = ZLayer.derive[PostgresPasswordRepository]
}