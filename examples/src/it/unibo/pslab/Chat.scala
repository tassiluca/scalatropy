package it.unibo.pslab

/*
In ScalaLoci:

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
 */

/*

type Client <: { type Tie <: via[* toSingle Server] }
type Server <: { type Tie <: via[* toMultiple Client] }

for
  (publicMsgEmitter, publicMsgSubscriber) <- flux[Server, Client](Topic.of[String])
  (clientMsgEmitter, clientMsgSubscriber) <- flux[Client, Server](Topic.of[String])

  _ <- on[Server]:
    for
      publicEmitter <- take(publicMsgEmitter)
      clientSubscriber <- take(clientMsgSubscriber)
    yield clientSubscriber.subscribe((remoteClient, message) => publicEmitter.publish((remoteClient, message)))

  _ <- on[Client]:
    publicMsgEmitter.subscribe(println)
    for (line <- scala.io.Source.stdin.getLines()) clientMsgEmitter.publish(line)
yield ()
 */

object Chat {}
