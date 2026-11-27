ScalaLoci:

```scala
@multitier object Chat {
  @peer type Server <: { type Tie <: Multiple[Client] }
  @peer type Client <: { type Tie <: Single[Server] }

  val message: Evt[String] on Client = on[Client] { Evt[String]() }

  val publicMessage = on[Server] sbj { client: Remote[Client] =>
    message.asLocalFromAllSeq.collect {
      case (remoteClient, message) if remote != client => message
    }
  }

  def main() = on[Client] {
    publicMessage.asLocal observe println
    for (line <- scala.io.Source.stdin.getLines()) message.fire(line)
  }
}
```

ScalaTropy:

```scala
object Chat:
  type Client <: { type Tie <: via[PubSub toSingle Server] }
  type Server <: { type Tie <: via[PubSub toMultiple Client] }

  def app[F[_]: {MonadThrow, Console as console}](using MultiParty[F]) =
    for
      (publicMsgEmitter, publicMsgSubscriber) <- flux[Server, Client](Topic.of[String])
      (clientMsgEmitter, clientMsgSubscriber) <- flux[Client, Server](Topic.of[String])

      _ <- on[Server]:
        for
          publicEmitter <- take(publicMsgEmitter)
          clientSubscriber <- take(clientMsgSubscriber)
        yield clientSubscriber.subscribe((remoteClient, message) => publicEmitter.publish {
          case (remote) if remote != remoteClient => message
        })

      _ <- on[Client]:
        for
          _ <- publicMsgEmitter.subscribe(console.println)
          _ <- (console.readLine >>= clientMsgEmitter.publish).foreverM
        yield ()
    yield ()
```
