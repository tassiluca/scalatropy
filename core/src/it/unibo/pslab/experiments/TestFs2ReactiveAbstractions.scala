package it.unibo.pslab.experiments

import scala.concurrent.duration.DurationInt

import it.unibo.pslab.peers.Peers.Peer

import cats.data.NonEmptyList
import cats.effect.{ Concurrent, IO, IOApp, Ref, Resource }
import cats.syntax.all.*
import fs2.Stream
import fs2.concurrent.Topic

trait Emitter[F[_], P <: Peer, A]:
  type PeerId[R <: Peer]
  def emit(a: A): F[Unit]
  def emit(f: PartialFunction[PeerId[P], A]): F[Unit]
  def close: F[Unit]

trait Receiver[F[_], A]:
  def subscribe: Resource[F, Stream[F, A]]
  def foreach(ft: A => F[Unit]): F[Unit]

/**
 * A local, in-memory implementation of [[Emitter]] / [[Receiver]] backed by a single fs2 [[Topic]].
 *
 * Each message published on the underlying topic is a function from the recipient identity to an optional value: this
 * way the emitter does not need to know who is subscribed, and the receiver, bound to the local peer identity, extracts
 * the value addressed to it (if any).
 */
object LocalTopic:
  final case class LocalPeerId[P <: Peer](name: String)

  type LocalEmitter[F[_], P <: Peer, A] = Emitter[F, P, A] { type PeerId[Q <: Peer] = LocalPeerId[Q] }

  /** Creates a topic and returns its emitter and the receiver projections, the latter bound to the `local` peer. */
  def apply[F[_]: Concurrent, P <: Peer, A](
      local: LocalPeerId[P],
      maxQueued: Int = 16,
  ): F[(LocalEmitter[F, P, A], Receiver[F, A])] =
    Topic[F, LocalPeerId[P] => Option[A]].map(topic => (emitter(topic), receiver(topic, local, maxQueued)))

  /**
   * Like [[apply]], but simulates several peers sharing the same topic within a single process: it returns the emitter
   * and one receiver for each of the given `locals` peers.
   */
  def shared[F[_]: Concurrent, P <: Peer, A](
      locals: NonEmptyList[LocalPeerId[P]],
      maxQueued: Int = 16,
  ): F[(LocalEmitter[F, P, A], Map[LocalPeerId[P], Receiver[F, A]])] =
    Topic[F, LocalPeerId[P] => Option[A]].map: topic =>
      (emitter(topic), locals.toList.map(id => id -> receiver(topic, id, maxQueued)).toMap)

  private def emitter[F[_]: Concurrent, P <: Peer, A](
      topic: Topic[F, LocalPeerId[P] => Option[A]],
  ): LocalEmitter[F, P, A] = new Emitter[F, P, A]:
    type PeerId[Q <: Peer] = LocalPeerId[Q]
    def emit(a: A): F[Unit] = topic.publish1(_ => Some(a)).void
    def emit(f: PartialFunction[PeerId[P], A]): F[Unit] = topic.publish1(f.lift).void
    def close: F[Unit] = topic.close.void

  private def receiver[F[_]: Concurrent, P <: Peer, A](
      topic: Topic[F, LocalPeerId[P] => Option[A]],
      self: LocalPeerId[P],
      maxQueued: Int,
  ): Receiver[F, A] = new Receiver[F, A]:
    def subscribe: Resource[F, Stream[F, A]] = topic.subscribeAwait(maxQueued).map(_.mapFilter(_(self)))
    def foreach(f: A => F[Unit]): F[Unit] = subscribe.use(_.evalMap(f).compile.drain)

object TestFs2Topic extends IOApp.Simple:
  import LocalTopic.*

  type Consumer = { type Tie }

  val alice: LocalPeerId[Consumer] = LocalPeerId("alice")
  val bob: LocalPeerId[Consumer] = LocalPeerId("bob")

  override def run: IO[Unit] =
    for
      (emitter, receivers) <- LocalTopic.shared[IO, Consumer, String](NonEmptyList.of(alice, bob))
      aliceLog <- Ref[IO].of(Vector.empty[String])
      bobLog <- Ref[IO].of(Vector.empty[String])
      _ <- (
        callbackConsumer("alice", receivers(alice), aliceLog),
        streamConsumer("bob", receivers(bob), bobLog),
        producer(emitter),
      ).parTupled
      _ <- IO.println("Topic closed, all consumers terminated.")
      _ <- check("alice", aliceLog, expectedFor("alice"))
      _ <- check("bob", bobLog, expectedFor("bob"))
    yield ()

  val rounds = 2

  /** A producer only sees the emitter: no streams needed, just effects. */
  def producer(out: LocalEmitter[IO, Consumer, String]): IO[Unit] =
    (0 until rounds).toList.traverse_ { i =>
      def send(label: String)(emission: IO[Unit]) = IO.println(s"[producer] -> $label #$i") >> emission
      for
        _ <- IO.sleep(250.millis)
        _ <- send("broadcast")(out.emit(s"all-$i"))
        _ <- send("personalized")(out.emit { case LocalPeerId(name) => s"hello-$name-$i" })
        _ <- send("only alice")(out.emit { case `alice` => s"alice-only-$i" })
        _ <- send("only bob")(out.emit { case `bob` => s"bob-only-$i" })
        _ <- send("nobody (carol)")(out.emit { case LocalPeerId("carol") => s"carol-$i" })
      yield ()
    } >> out.close

  /** What `name` should receive, in order: broadcast, personalized, and the one addressed only to it. */
  def expectedFor(name: String): Vector[String] =
    (0 until rounds).toVector.flatMap(i => Vector(s"all-$i", s"hello-$name-$i", s"$name-only-$i"))

  def check(name: String, log: Ref[IO, Vector[String]], expected: Vector[String]): IO[Unit] =
    log.get.flatMap: received =>
      if received == expected then IO.println(s"✓ $name received exactly: ${received.mkString(", ")}")
      else IO.raiseError(AssertionError(s"$name received $received, expected $expected"))

  /** A consumer that never touches streams: it just provides a callback. */
  def callbackConsumer(name: String, in: Receiver[IO, String], log: Ref[IO, Vector[String]]): IO[Unit] =
    in.foreach(m => IO.println(s"  [$name] <- $m") >> log.update(_ :+ m)) >> IO.println(s"  [$name] done")

  /** A consumer that uses the stream API, e.g. to exploit stream operators. */
  def streamConsumer(name: String, in: Receiver[IO, String], log: Ref[IO, Vector[String]]): IO[Unit] =
    in.subscribe.use:
      _.evalMap(m => IO.println(s"  [$name] <- $m") >> log.update(_ :+ m)).compile.drain
    >> IO.println(s"  [$name] done")
