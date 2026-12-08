package it.unibo.pslab.network

import it.unibo.pslab.multiparty.Environment.Reference
import it.unibo.pslab.peers.Peers.{ Peer, PeerTag }

import cats.data.NonEmptyList

/**
 * The Network layer, implementing a [[CommunicationProtocol]]. It abstracts the underlying communication mechanism
 * providing a uniform interface for sending and receiving messages between peers.
 */
trait Network[F[_], Local <: Peer, PeerId[P <: Peer]] extends CommunicationProtocol:
  val local: PeerId[Local]

  /**
   * Sends a message value identified by the given reference to the specified peer.
   */
  def send[V: Encodable[F], To <: Peer: PeerTag](value: V, resource: Reference, to: PeerId[To]): F[Unit]

  /**
   * Sends a message value identified by the given reference to any peer of the specified type.
   */
  def sendToAny[V: Encodable[F]](value: V, resource: Reference, to: PeerId[Peer]): F[Unit]

  /**
   * Receives a message value identified by the given reference from the specified peer.
   * @return
   *   the value corresponding to the given reference, received from the specified peer effectfully
   */
  def receive[V: Decodable[F], From <: Peer: PeerTag](resource: Reference, from: PeerId[From]): F[V]

  /**
   * Receives a message value identified by the given reference from any peer of the specified type.
   * @return
   *   a tuple containing the identity of the peer from which the message was received and the value itself effectfully
   */
  def receiveFromAny[V: Decodable[F]](
      resource: Reference,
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
