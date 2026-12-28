package com.eyther.lumbridge.games.catrunner.domain.model.level

private const val STARTS = 0.5f
private const val EACH_FISH = 0.03f
private const val ALL_FISH = 1.5f
private const val EACH_SECRET = 0.45f
private const val SITS_STILL = 0.5f
private const val SECOND_PAW_AFTER = 0.9f
private const val PUSHES_FOR = 2.1f
private const val FALLS_FOR = 1f
private const val ENJOYS_IT = 1.4f

/**
 * What happens once the cat is home, in seconds: it counts its fish, then what it found, and then
 * it does what cats do to things on shelves.
 *
 * @param secrets how many there were to find.
 */
data class HomeTaleDomain(private val fish: Int, private val secrets: Int) {
    private val eachFish = minOf(EACH_FISH, ALL_FISH / maxOf(1, fish))
    private val secretsAt = STARTS + eachFish * fish
    val pawAt: Float = secretsAt + EACH_SECRET * secrets + SITS_STILL
    val secondPawAt: Float = pawAt + SECOND_PAW_AFTER
    val fallsAt: Float = pawAt + PUSHES_FOR
    val breaksAt: Float = fallsAt + FALLS_FOR
    val endsAt: Float = breaksAt + ENJOYS_IT

    fun fishAt(seconds: Float): Int = ((seconds - STARTS) / eachFish).toInt().coerceIn(0, fish)

    fun secretsAt(seconds: Float): Int = when {
        seconds < secretsAt -> 0
        else -> ((seconds - secretsAt) / EACH_SECRET + 1).toInt().coerceAtMost(secrets)
    }
}
