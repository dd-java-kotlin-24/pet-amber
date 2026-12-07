package edu.cnm.deepdive.petamber.server.controller

import edu.cnm.deepdive.petamber.server.channel.ChannelService
import edu.cnm.deepdive.petamber.server.model.entity.Channel
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import kotlin.collections.get


@RestController
@RequestMapping("/channels")
class ChannelController(private val service: ChannelService.ChannelService) {

    @GetMapping(path = ["/{key}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun get(@PathVariable key: UUID): Channel {
        return service.get(key)
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    fun list(): List<Channel> {
        return service.list()
    }

    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    fun add(@RequestBody channel: Channel): ResponseEntity<Channel> {
        val newChannel: Channel = service.add(channel)
        val url = WebMvcLinkBuilder.linkTo(
            WebMvcLinkBuilder.methodOn(javaClass)
                .get(newChannel.externalKey!!)
        )
            .toUri()
        return ResponseEntity.created(url).body(newChannel)
    }

    @PutMapping(
        path = ["/{key}"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    fun update(@PathVariable key: UUID, @RequestBody channel: Channel): Channel {
        return service.update(key, channel)
    }

    @DeleteMapping(path = ["/{key}"])
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable key: UUID) {
        service.delete(key)
    }
}