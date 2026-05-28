package ru.gpn.password

import ru.gpn.password.models.{CreatePasswordRequest, UpdatePasswordRequest}
import zio.*
import zio.json.*
import zio.http.*
import zio.http.Status.Ok


case class PasswordService(repo: PasswordRepository):

  val routes: Routes[Any, Response] =
    Routes(
      Method.GET / Root -> handler(Response.text("Password service")),
      Method.GET / "passwords" / long("id")  -> handler { (id:Long, req: Request) =>
        repo.get(id).map(p => p.map(pswd => Response.text(pswd.password))
          .getOrElse(Response.badRequest)).mapError(error => Response.internalServerError)
      },
      Method.GET / "passwords" / "search" -> handler { (req: Request) =>
        val query = req.queryOrElse[String]("query", "")
        repo.search(query).map(r => Response.json(r.toJson)).mapError(error => Response.internalServerError)
      },
      Method.POST / "passwords" -> handler { (req: Request) =>
        (for {
          body <- req.body.asString.flatMap(b => ZIO.succeed(b))
          password <- ZIO.fromEither(body.fromJson[CreatePasswordRequest])
          _ <- repo.create(password.password)
        } yield Response.status(Ok)).mapError(error => Response.internalServerError)
      },
      Method.PUT / "passwords" -> handler { (req: Request) =>
        (for {
          body <- req.body.asString.flatMap(b => ZIO.succeed(b))
          password <- ZIO.fromEither(body.fromJson[UpdatePasswordRequest])
          _ <- repo.update(password.id,password.password)
        } yield Response.status(Ok)).mapError(error => Response.internalServerError)
      },
      Method.DELETE / "passwords" / long("id") -> handler { (id:Long, req: Request) =>
        repo.delete(id).map(_ => Response.status(Ok)).mapError(error => Response.internalServerError)
      }
    )


object PasswordService {
  val live: ZLayer[PasswordRepository, Nothing, PasswordService] = ZLayer.derive[PasswordService]

}