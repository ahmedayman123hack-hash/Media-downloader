package com.ahmed.mediadownloader

import kotlin.random.Random

/**
 * Generates a random 5-letter filename (a-z, A-Z) so downloaded media doesn't
 * keep the platform's long/ugly default title.
 */
object RandomName {
    private const val CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"

    fun generate(length: Int = 5): String =
        (1..length).map { CHARS[Random.nextInt(CHARS.length)] }.joinToString("")
}
