package com.example.chatapi

import org.springframework.amqp.rabbit.annotation.EnableRabbit
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@EnableRabbit
@SpringBootApplication
class ChatApiApplication

fun main(args: Array<String>) {
	runApplication<ChatApiApplication>(*args)
}
