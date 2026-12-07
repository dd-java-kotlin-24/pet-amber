package edu.cnm.deepdive.petamber.server.channel

import edu.cnm.deepdive.petamber.server.model.entity.Channel
import java.util.UUID

class ChannelService {

    /**
     * Declares operations that may be performed on [Channel] instances.
     */
    interface ChannelService {

        /**
         * Returns the Channel referenced by key.
         *
         * @param key stable external identifier for the [Channel].
         * @return [Channel] referenced by [key].
         * @throws NoSuchElementException if [key] does not reference an existing [Channel].
         */
        fun get(key: UUID): Channel

        /**
         * Returns a list, in case-insensitive alphabetical order by name, of all [channels][Channel].
         *
         * @return [List] of [channels][Channel].
         */
        fun list(): List<Channel>

        /**
         * Adds [channel] to the system, and returns the fully populated [Channel] instance.
         *
         * @param [channel] partially-specified (name and description) [Channel].
         * @return fully-specified (with key and timestamp) [Channel].
         */
        fun add(channel: Channel): Channel

        /**
         * Updates the [Channel] referenced by [key] with the data contained in [channel], storing the
         * result in the database.
         *
         * @param key stable external identifier for the [Channel] to be updated.
         * @param channel [Channel] containing updated name and description.
         * @return Updated [Channel].
         * @throws NoSuchElementException if no channel with the specified [key] exists.
         */
        fun update(key: UUID, channel: Channel): Channel

        /**
         * Deletes the [Channel] referenced by [key].
         *
         * @param key stable external identifier for the [Channel] to be deleted.
         * @throws NoSuchElementException if no channel with the specified [key] exists.
         */
        fun delete(key: UUID)
    }
}