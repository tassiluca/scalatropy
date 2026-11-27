package it.unibo.pslab.network

import it.unibo.pslab.multiparty.Environment.Reference
import it.unibo.pslab.peers.Peers.{ Peer, PeerTag }

import cats.data.NonEmptyList

/**
 * The Network layer, implementing a [[CommunicationProtocol]], abstracting the underlying communication mechanism and
 * providing a uniform interface for sending and receiving messages between peers
 */
trait Network[F[_], Local <: Peer, PeerId[P <: Peer]] extends CommunicationProtocol:
  val local: PeerId[Local]

  def send[V: Encodable[F], To <: Peer: PeerTag](value: V, resource: Reference, to: PeerId[To]): F[Unit]

  def sendToAny[V: Encodable[F]](value: V, resource: Reference, to: PeerId[Peer]): F[Unit]

  def receive[V: Decodable[F], From <: Peer: PeerTag](resource: Reference, from: PeerId[From]): F[V]

  def receiveFromAny[V: Decodable[F]](
      resource: Reference,
      from: NonEmptyList[PeerId[Peer]],
  ): F[(PeerId[Peer], V)]

  /**
   * @return
   *   a [[NonEmptyList]] with all the reachable peers of type [[RP]].
   */
  def alivePeersOf[RP <: Peer: PeerTag]: F[NonEmptyList[PeerId[RP]]]

  // todo: support alive peers unbounded (aka without considering the peer I'd like to communicate with)
  def alivePeers[UP <: Peer]: F[NonEmptyList[PeerId[UP]]]
