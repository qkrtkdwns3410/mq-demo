package com.example.mainapi.web

import com.example.common.dto.ChatMessage
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.*

@RestController
@RequestMapping("/chats")
@Validated
class ChatController(
    private val rabbit: RabbitTemplate,
    @param:Value("\${app.mq.exchange}") private val exchange: String,
    @param:Value("\${app.mq.routing.send}") private val routingSend: String,
) {

	@PostMapping("/send")
	fun send(
		@RequestBody @Valid msg: ChatMessage,
		@RequestHeader("X-Correlation-Id", required = false) corrId: String?
	): ResponseEntity<Any> {
		val correlationId = corrId ?: UUID.randomUUID().toString()
		rabbit.convertAndSend(exchange, routingSend, msg) { m ->
			m.messageProperties.setHeader("correlation-id", correlationId)
			m.messageProperties.setHeader("causation-id", msg.messageId)
			m.messageProperties.setHeader("idempotency-key", msg.messageId)
			m
		}
		return ResponseEntity.accepted().body(mapOf("status" to "queued", "correlationId" to correlationId))
	}
}
