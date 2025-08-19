package com.example.chatapi.mq

import com.example.common.dto.ChatMessage
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

@Component
class ChatMessageHandler(
	private val rabbit: RabbitTemplate,
	@Value("\${app.mq.exchange}") private val exchange: String,
) {

	@RabbitListener(queues = ["\${app.mq.queue.send}"])
	fun onSend(
		msg: ChatMessage,
		@Header(name = "correlation-id", required = false) corrId: String?,
		@Header(name = "idempotency-key", required = false) idempotencyKey: String?,
	) {
		if (msg.content.contains("금칙어")) {
			throw IllegalArgumentException("forbidden")
		}

		rabbit.convertAndSend(exchange, "chat.message.delivered", msg) { m ->
			m.messageProperties.setHeader("correlation-id", corrId ?: java.util.UUID.randomUUID().toString())
			m.messageProperties.setHeader("causation-id", msg.messageId)
			m.messageProperties.setHeader("idempotency-key", idempotencyKey)
			m
		}
	}
}


