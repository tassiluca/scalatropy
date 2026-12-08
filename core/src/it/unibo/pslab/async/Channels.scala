package it.unibo.pslab.async

import cats.effect.{ Concurrent, Resource }
import cats.syntax.all.*
import fs2.Stream
import fs2.concurrent.Topic

/* TODO:
 * - for the moment we commit to fs2, but in the future it would be nice to abstract over the reactive library used
 * - the emit should be overloaded to support emitting a value to a specific peer, namely Map[PeerId[P], Value]
 *   and possibly a PartialFunction[PeerId[P], Value] to support emitting to a subset of peers
 */

trait Emitter[F[_], Value]:
  def emit(value: Value): F[Unit]
  def close: F[Unit]

trait Sink[F[_], Value]:
  def subscribe: Resource[F, Stream[F, Value]]
  def foreach(f: Value => F[Unit]): F[Unit]

object Channels:

  def make[F[_]: Concurrent, Value]: F[(Emitter[F, Value], Sink[F, Value])] =
    Topic[F, Value].map(topic => (emitter(topic), sink(topic, maxQueued = 16)))

  private def emitter[F[_]: Concurrent, Value](topic: Topic[F, Value]): Emitter[F, Value] =
    new Emitter[F, Value]:
      def emit(value: Value): F[Unit] = topic.publish1(value).void
      def close: F[Unit] = topic.close.void

  private def sink[F[_]: Concurrent, Value](topic: Topic[F, Value], maxQueued: Int): Sink[F, Value] =
    new Sink[F, Value]:
      def subscribe: Resource[F, Stream[F, Value]] = topic.subscribeAwait(maxQueued)
      def foreach(f: Value => F[Unit]): F[Unit] = subscribe.use(_.evalMap(f).compile.drain)
