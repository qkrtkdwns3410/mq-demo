package com.example.chatapi.config

import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AmqpConfig(
	@Value("\${app.mq.exchange}") private val exchangeName: String,
	@Value("\${app.mq.queue.send}") private val sendQ: String,
	@Value("\${app.mq.queue.delivered}") private val deliveredQ: String,
	@Value("\${app.mq.queue.failed}") private val failedQ: String,
) {

	@Bean
	fun chatExchange(): DirectExchange = DirectExchange(exchangeName, true, false)

	@Bean
	fun dlx(): DirectExchange = DirectExchange("chat.dlx", true, false)

	@Bean
	fun sendQueue(): Queue = QueueBuilder.durable(sendQ)
		.withArgument("x-dead-letter-exchange", "chat.dlx")
		.withArgument("x-dead-letter-routing-key", "chat.message.failed")
		.build()

	@Bean
	fun deliveredQueue(): Queue = QueueBuilder.durable(deliveredQ).build()

	@Bean
	fun failedQueue(): Queue = QueueBuilder.durable(failedQ).build()

	@Bean
	fun sendBinding(): Binding = BindingBuilder.bind(sendQueue()).to(chatExchange()).with("chat.message.send")

	@Bean
	fun deliveredBinding(): Binding = BindingBuilder.bind(deliveredQueue()).to(chatExchange()).with("chat.message.delivered")

	@Bean
	fun failedBinding(): Binding = BindingBuilder.bind(failedQueue()).to(dlx()).with("chat.message.failed")

	@Bean
	fun messageConverter(): MessageConverter = Jackson2JsonMessageConverter()

	@Bean
	fun rabbitTemplate(cf: ConnectionFactory, mc: MessageConverter): RabbitTemplate = RabbitTemplate(cf).apply {
		setMessageConverter(mc)
	}
}


