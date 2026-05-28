package ru.gpn.password

import com.zaxxer.hikari.HikariConfig
import doobie.hikari.HikariTransactor
import doobie.util.transactor.Transactor
import pureconfig.ConfigSource
import pureconfig.*
import zio.*
import zio.http.Server
import zio.interop.catz.*

case class DatabaseConf(url: String, user: String, password: String) derives ConfigReader

case class AppConf(port: Int, db: DatabaseConf) derives ConfigReader

object AppConf {
  val config = ConfigSource.default.load[AppConf]
  val live = ZLayer.fromZIO(ZIO.fromEither(config))
}

object DatabaseConf {
  def hikariConfig(cfg: DatabaseConf): HikariConfig = {
    val hikari = new HikariConfig()
    hikari.setJdbcUrl(cfg.url)
    hikari.setUsername(cfg.user)
    hikari.setPassword(cfg.password)
    hikari.setMaximumPoolSize(16)
    hikari.setConnectionTimeout(1000)
    hikari.setDriverClassName("org.postgresql.Driver")

    hikari
  }
}

object PasswordServiceApp extends ZIOAppDefault:
  
  val transactorLayer: ZLayer[DatabaseConf, Throwable, Transactor[Task]] = ZLayer.scoped{
    for {
      cfg <- ZIO.service[DatabaseConf]
      hc <- ZIO.attempt(DatabaseConf.hikariConfig(cfg))
      blockingEc <- ZIO.blockingExecutor.map(_.asExecutionContext)
      xa <-  HikariTransactor.fromHikariConfigCustomEc[Task](hc, blockingEc).toScopedZIO
    } yield xa
  }

  val service = (AppConf.live ++ AppConf.live.project(_.db)) >+> transactorLayer >+> PostgresPasswordRepository.live >+> PasswordService.live >+> Server.default

  override def run: ZIO[Any, Any, Any] =
    (for {
      service <- ZIO.service[PasswordService]
      _ <- ZIO.serviceWithZIO[PasswordService]{routes => Server.serve(service.routes)}
      } yield ()).provideLayer(service)
