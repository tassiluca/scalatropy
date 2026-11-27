package it.unibo.pslab.network

/**
 * Marker trait to define communication protocols between peer types.
 * @example
 *   {{{trait IoT extends CommunicationProtocol}}}
 */
trait CommunicationProtocol

type AnyProtocol = CommunicationProtocol
type * = CommunicationProtocol

trait MQTT extends CommunicationProtocol

trait WebSocket extends CommunicationProtocol

trait Memory extends CommunicationProtocol

trait PubSub extends CommunicationProtocol

trait Sync extends CommunicationProtocol
