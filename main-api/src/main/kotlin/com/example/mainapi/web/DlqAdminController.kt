package com.example.mainapi.web

import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/dlq")
class DlqAdminController(
	private val rabbit: RabbitTemplate,
	@Value("\${app.mq.queue.failed}") private val failedQ: String,
	@Value("\${app.mq.exchange}") private val exchange: String,
) {

	// DLQ 비우기
	@DeleteMapping("/purge")
	fun purge(): ResponseEntity<Map<String, Any>> {
		var count = 0
		while (true) {
			val msg: Message? = rabbit.receive(failedQ, 100)
			if (msg == null) break
			count++
		}
		return ResponseEntity.ok(mapOf("purged" to count))
	}

	// DLQ 재처리(retry): DLQ에서 꺼내 원래 라우팅키로 다시 발행 (단순 데모)
	@PostMapping("/requeue")
	fun requeue(): ResponseEntity<Map<String, Any>> {
		var count = 0
		while (true) {
			val msg: Message? = rabbit.receive(failedQ, 100)
			if (msg == null) break
			val routingKey = msg.messageProperties.headers["x-first-death-routing-key"] as? String ?: "chat.message.send"
			rabbit.send(exchange, routingKey, msg)
			count++
		}
		return ResponseEntity.ok(mapOf("requeued" to count))
	}
}


