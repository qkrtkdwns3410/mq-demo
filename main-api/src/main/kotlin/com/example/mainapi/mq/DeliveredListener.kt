package com.example.mainapi.mq

import com.example.common.dto.ChatMessage
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

@Component
class DeliveredListener {
	@RabbitListener(queues = ["\${app.mq.queue.delivered}"])
	fun onDelivered(msg: ChatMessage, @Header(name = "correlation-id", required = false) corrId: String?) {
		println("[main-api] delivered: \${msg.messageId} corr=\${corrId}")
	}
}


