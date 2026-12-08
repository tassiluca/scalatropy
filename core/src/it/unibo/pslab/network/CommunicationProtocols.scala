package it.unibo.pslab.network

/*
 * Type level programming of Protocols:
 *
 *       CommunicationProtocol
 *       ‾‾‾‾‾‾‾‾‾‾‾△‾‾‾‾‾‾‾‾‾
 *        ┌─────────┴───────┐
 *      Async              Sync
 *      ‾‾‾‾‾              ‾‾‾‾
 *   [WebSocket]          [HTTP]
 *       △
 *       |
 *     PubSub
 *     ‾‾‾‾‾‾
 *     [MQTT]
 */

/**
 * Marker trait to define communication protocols between peer types.
 * @example
 *   {{{trait IoT extends CommunicationProtocol}}}
 */
trait CommunicationProtocol

type AnyProtocol = CommunicationProtocol
type * = CommunicationProtocol

trait SyncProtocol extends CommunicationProtocol

trait AsyncProtocol extends CommunicationProtocol

trait PubSub extends AsyncProtocol
