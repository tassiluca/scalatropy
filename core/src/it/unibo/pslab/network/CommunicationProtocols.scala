package it.unibo.pslab.network

/*
 * Type level programming hierarchy of Communication Protocols:
 *
 *
 *       CommunicationProtocol
 *       ‾‾‾‾‾‾‾‾‾‾△‾‾‾‾‾‾‾‾‾‾
 *        ┌────────┴───────┐
 *      Async              Sync
 *      ‾‾△‾‾              ‾‾‾‾
 *        |
 *      PubSub
 *      ‾‾‾‾‾‾
 * - Async: asynchronous communication protocols, e.g., WebSocket;
 * - Sync: synchronous communication protocols, e.g., HTTP;
 * - PubSub: publish-subscribe communication protocols, e.g., MQTT.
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
