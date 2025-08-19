package com.example.common.dto

import jakarta.validation.constraints.NotBlank

data class ChatMessage(
	@get:NotBlank val messageId: String,
	@get:NotBlank val roomId: String,
	@get:NotBlank val senderId: String,
	@get:NotBlank val content: String,
	val sentAtEpochMs: Long
)


