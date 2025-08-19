package com.example.chatapi

import com.example.common.dto.ChatMessage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.core.RabbitAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.containers.RabbitMQContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import java.time.Duration
import java.util.*

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DlxFlowIntegrationTest {

    companion object {
        @org.testcontainers.junit.jupiter.Container
        @JvmStatic
        val rabbit: RabbitMQContainer = RabbitMQContainer("rabbitmq:3.13-management").also { it.start() }

        @JvmStatic
        @org.springframework.test.context.DynamicPropertySource
        fun props(reg: org.springframework.test.context.DynamicPropertyRegistry) {
            reg.add("spring.rabbitmq.host") { rabbit.host }
            reg.add("spring.rabbitmq.port") { rabbit.amqpPort }
            reg.add("spring.rabbitmq.username") { "guest" }
            reg.add("spring.rabbitmq.password") { "guest" }
        }
    }

    @Autowired lateinit var rabbitTemplate: RabbitTemplate
    @Autowired lateinit var rabbitAdmin: RabbitAdmin

    private val exchange = "chat.direct"
    private val routingSend = "chat.message.send"
    private val qDelivered = "chat.message.delivered.q"
    private val qFailed = "chat.message.failed.q"

    @BeforeEach
    fun purgeQueues() {
        rabbitAdmin.purgeQueue(qDelivered, false)
        rabbitAdmin.purgeQueue(qFailed, false)
    }

    @AfterEach
    fun cleanup() {
        // nothing
    }

    @Test
    fun `정상 메시지는 delivered 큐로 흐른다`() {
        val msg = ChatMessage(UUID.randomUUID().toString(), "room1", "u1", "hello", System.currentTimeMillis())
        rabbitTemplate.convertAndSend(exchange, routingSend, msg)

        val received = waitReceive(qDelivered, Duration.ofSeconds(30))
        assertThat(received).`as`("delivered message should arrive").isNotNull()
    }

    @Test
    fun `금칙어 포함시 DLQ로 이동한다`() {
        val msgId = UUID.randomUUID().toString()
        val msg = ChatMessage(msgId, "room1", "u1", "금칙어 포함 메시지", System.currentTimeMillis())
        rabbitTemplate.convertAndSend(exchange, routingSend, msg)

        val failed = waitReceive(qFailed, Duration.ofSeconds(30))
        assertThat(failed).`as`("failed message should arrive in DLQ").isNotNull()

        // x-death 헤더 존재 확인
        val xDeath = failed!!.messageProperties.headers["x-death"]
        assertThat(xDeath).isNotNull()
    }

    @Test
    fun `DLQ에서 delivered로 재발행하면 delivered 큐로 이동한다`() {
        // 1) DLQ로 보낼 메시지 발행
        val msg = ChatMessage(UUID.randomUUID().toString(), "room1", "u1", "금칙어 재처리", System.currentTimeMillis())
        rabbitTemplate.convertAndSend(exchange, routingSend, msg)

        val dlqMsg = waitReceive(qFailed, Duration.ofSeconds(30))
        assertThat(dlqMsg).isNotNull()

        // 2) DLQ 드레인: 실패 메시지를 결과 큐로 직접 전달(운영에서의 수동 처리 시나리오)
        rabbitTemplate.send(exchange, "chat.message.delivered", dlqMsg!!)

        // 3) delivered 수신 확인
        val delivered = waitReceive(qDelivered, Duration.ofSeconds(30))
        assertThat(delivered).isNotNull()
    }

    private fun waitReceive(queue: String, timeout: Duration): Message? {
        val deadline = System.nanoTime() + timeout.toNanos()
        while (System.nanoTime() < deadline) {
            val msg = rabbitTemplate.receive(queue, 500)
            if (msg != null) return msg
        }
        return null
    }
}


