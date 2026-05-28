ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / organization := "ru.gpn"
ThisBuild / scalaVersion := "3.4.0"

lazy val root = (project in file("."))
  .aggregate(passwordService)
  .settings(
    name := "gpn-test-task",
    publish / skip := true,
    assembly / skip := true
  )

lazy val passwordService = (project in file("modules/password-service"))
  .settings(Compile / run / fork := true)
  .settings(
    name := "password-service",
    assembly / mainClass := Some("ru.gpn.password.PasswordServiceApp"),
    libraryDependencies += "dev.zio"              %% "zio-json"                    % "0.7.44",
    libraryDependencies += "dev.zio"              %% "zio"                         % "2.1.19",
    libraryDependencies += "dev.zio"              %% "zio-http"                    % "3.3.2",
    libraryDependencies += "dev.zio"              %% "zio-interop-cats"            % "23.1.0.0",
    libraryDependencies += "org.tpolecat"         %% "doobie-core"                 % "1.0.0-RC5",
    libraryDependencies += "org.tpolecat"         %% "doobie-postgres"             % "1.0.0-RC5",
    libraryDependencies += "org.tpolecat"         %% "doobie-hikari"               % "1.0.0-RC5",
    libraryDependencies += "org.postgresql"        % "postgresql"                  % "42.6.0",
    libraryDependencies += "com.github.pureconfig" % "pureconfig-core_3"           % "0.17.10",
    libraryDependencies += "com.github.pureconfig" % "pureconfig-generic-scala3_3" % "0.17.10"
  )
