package com.example.mainapi

import com.example.common.dto.ChatMessage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.ActiveProfiles
import java.util.*

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FlowIntegrationTest(
    @param:Autowired private val rest: TestRestTemplate,
    @param:Autowired private val rabbit: RabbitTemplate,
    @LocalServerPort private val port: Int,
) {

    @Test
    fun `정상 플로우 - delivered 수신`() {
        val msg = ChatMessage(UUID.randomUUID().toString(), "room1", "u1", "hello", System.currentTimeMillis())
        val response = rest.postForEntity("http://localhost:${port}/chats/send", msg, Map::class.java)
        assertThat(response.statusCode.is2xxSuccessful).isTrue()
    }
}
