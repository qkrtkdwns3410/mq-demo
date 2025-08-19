package com.example.mainapi.mq

import com.example.common.dto.ChatMessage
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

@Component
class FailedListener {
	@RabbitListener(queues = ["\${app.mq.queue.failed}"])
	fun onFailed(
		msg: ChatMessage,
		@Header(name = "x-death", required = false) xDeath: List<Map<String, Any>>?,
		@Header(name = "x-exception-message", required = false) exceptionMessage: String?,
		@Header(name = "x-first-death-reason", required = false) firstDeathReason: String?,
	) {
		println("[DLQ] messageId=${'$'}{msg.messageId} x-death=${'$'}xDeath firstReason=${'$'}firstDeathReason ex='${'$'}exceptionMessage'")
	}
}


