package it.unibo.pslab.network

import it.unibo.pslab.async.{ Emitter, Sink }
import it.unibo.pslab.multiparty.Environment.Reference
import it.unibo.pslab.peers.Peers.{ Peer, PeerTag }

import cats.data.NonEmptyList
import cats.effect.kernel.Resource

/**
 * The Network layer. It abstracts the underlying communication mechanism providing a uniform interface for sending and
 * receiving messages between peers.
 */
trait Network[F[_], Local <: Peer, PeerId[P <: Peer]]:

  /** The communication protocol the network is based on. */
  type Protocol <: CommunicationProtocol

  /**
   * @return
   *   the identity of the local projected peer
   */
  def local: PeerId[Local]

  /**
   * Sends a message value identified by the given reference to the specified peer.
   */
  def send[V: Encodable[F], To <: Peer: PeerTag](value: V, reference: Reference, to: PeerId[To]): F[Unit]

  /**
   * Sends a message value identified by the given reference to any peer of the specified type.
   */
  def sendToAny[V: Encodable[F]](value: V, reference: Reference, to: PeerId[Peer]): F[Unit]

  /**
   * Receives a message value identified by the given reference from the specified peer.
   * @return
   *   the value corresponding to the given reference, received from the specified peer effectfully
   */
  def receive[V: Decodable[F], From <: Peer: PeerTag](reference: Reference, from: PeerId[From]): F[V]

  /**
   * Receives a message value identified by the given reference from any peer of the specified type.
   * @return
   *   a tuple containing the identity of the peer from which the message was received and the value itself effectfully
   */
  def receiveFromAny[V: Decodable[F]](
      reference: Reference,
      from: NonEmptyList[PeerId[Peer]],
  ): F[(PeerId[Peer], V)]

  /**
   * @return
   *   a [[NonEmptyList]] with all the reachable peers of type [[RP]].
   */
  def alivePeersOf[RP <: Peer: PeerTag]: F[NonEmptyList[PeerId[RP]]]

  /**
   * @return
   *   a [[NonEmptyList]] with all the reachable peers, regardless of their type.
   */
  def alivePeers[UP <: Peer]: F[NonEmptyList[PeerId[UP]]]

trait PubSubNetwork[F[_], Local <: Peer, PeerId[P <: Peer]] extends Network[F, Local, PeerId]:

  /** Constraint this network to be based on pub/sub communication protocol. */
  override type Protocol <: PubSub

  // internally creates a pub/sub channel for the given reference and returns the write-side emitter, internally
  // listens to the channels to send the received messages to the subscribers
  def publisher[V: Encodable[F], To <: Peer: PeerTag](reference: Reference): Resource[F, Emitter[F, V]]

  // internally creates a pub/sub channel for the given reference and returns the read-side sink, internally
  // listens to the channels to send the received messages to the subscribers
  def subscriber[V: Encodable[F], To <: Peer: PeerTag](reference: Reference): Resource[F, Sink[F, V]]
