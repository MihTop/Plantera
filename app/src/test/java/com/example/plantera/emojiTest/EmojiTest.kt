package com.example.plantera.emojiTest

import com.example.plantera.utils.EmojiUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class EmojiTest {

    @Test
    fun lowerCase_isCorrect() {
        val emoji = EmojiUtils.getPlantEmoji("лимон")
        assertEquals("🍋", emoji)
    }

    @Test
    fun upperCase_isCorrect() {
        val emoji = EmojiUtils.getPlantEmoji("ЯБЛОКО")
        assertEquals("🍎", emoji)
    }

    @Test
    fun lowerAndUpperCase_isCorrect() {
        val emoji = EmojiUtils.getPlantEmoji("Перец")
        assertEquals("🌶️", emoji)
    }

    @Test
    fun unusualName_ReturnsDefault() {
        val emoji = EmojiUtils.getPlantEmoji("НеРастение")
        assertEquals("🌱", emoji)
    }
}