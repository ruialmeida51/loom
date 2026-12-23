package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.CatnipColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.ComboColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PaleColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PraiseColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.SoreColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.lightAt
import com.eyther.lumbridge.games.catrunner.presentation.theme.trim
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.sin
import kotlinx.coroutines.flow.firstOrNull

private const val GETS_READY = 0.7f
private const val CAT_SCALE = 1.12f
private const val STRIDE = 17f
private const val PIGEON_LEAVES = 1.2f
private const val SHOWS_COMBO_FROM = 2
private const val BEST_FROM = 60
private const val FLASHES = 12
private const val NAMED_FOR = 1.1f

private val Puff = listOf(Color.White)
private val Ouch = listOf(Color.White, Color(0xFFFFC94A))
private val Feathers = listOf(Color(0xFFC9CFDA), Color.White, Color(0xFF8E97A8))
private val Neon = listOf(CatnipColour, PraiseColour, EyeColour)

/**
 * One run. A press jumps, and holding it jumps higher.
 *
 * @param paused it waits for a tap.
 * @param onAdvance moves the run on and says what happened in it.
 */
internal class RunScene(
    private val run: RoofRun,
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val worn: DisguiseDomain?,
    private val best: Int,
    private val paused: () -> Boolean,
    private val shouts: () -> RunShouts,
    private val onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    private val onPress: () -> Unit,
    private val onRelease: () -> Unit,
) : GameScene, BoardTouch {

    private val camera = Camera()
    private val sky = SkyDrawing()
    private val farTown = TownLayer(apart = 62f, lowest = 60f, varies = 150f, seed = 5)
    private val nearTown = TownLayer(apart = 96f, lowest = 50f, varies = 130f, seed = 9)
    private val roofs = RoofDrawing(sprites, letters) { shouts().signs }
    private val drawing = CatDrawing(sprites)
    private val confetti = Confetti()
    private val words = FloatingWords(letters = letters, outline = OutlineColour)
    private val hourBanner = RunBanner(at = 296f, letterSize = 34f)
    private val districtBanner = RunBanner(at = 336f, letterSize = 22f)
    private val leaving = mutableListOf<LeavingPigeon>()
    private var seconds = 0f
    private var overFor = 0f
    private var light = lightAt(0f)
    private var district = DistrictDomain.OLD_TOWN
    private var mistakes = 0
    private var namedAt = 0f

    init {
        camera.follow(cat = run.cat, seconds = 1f)
    }

    override fun onFrame(seconds: Float) {
        if (paused()) return
        this.seconds += seconds
        if (this.seconds < GETS_READY) return
        for (news in onAdvance(seconds)) show(news)
        if (run.over && overFor == 0f) sounds.play(GameSoundDomain.MEOW)
        if (run.over) overFor += seconds else camera.follow(cat = run.cat, seconds = seconds)
        light = lightAt(run.counts.metres.toFloat()).also { now ->
            if (now.hour != light.hour) hourBanner.say(shouts().hours.getValue(now.hour))
        }
        val here = run.roofs.lastOrNull { it.x < run.cat.x }?.district ?: district
        if (here != district) {
            district = here
            districtBanner.say(shouts().districts.getValue(here))
        }
        if (run.catnipLeft > 0) sparkle()
        confetti.onFrame(seconds)
        words.onFrame(seconds)
        hourBanner.onFrame(seconds)
        districtBanner.onFrame(seconds)
        for (pigeon in leaving) pigeon.goneFor += seconds
        leaving.removeAll { it.goneFor > PIGEON_LEAVES }
    }

    override fun onDown(at: Offset) {
        if (!paused() && run.cat.onRoof) sounds.play(GameSoundDomain.JUMP)
        onPress()
    }

    override fun onUp(at: Offset) = onRelease()

    override fun onCancel() = onRelease()

    override fun DrawScope.draw(area: Rect) {
        drawBehind(area)
        for (roof in run.roofs) {
            with(roofs) { draw(roof, camera, area, light, seconds) }
        }
        drawBest()
        for (thing in run.loose) drawLoose(thing = thing, area = area)
        leaving.forEach { drawLeaving(it) }
        drawCat()
        with(sky) { drawRain(area = area, light = light, seconds = seconds) }
        with(confetti) { draw() }
        with(words) { draw() }
        drawLives()
        if (run.combo >= SHOWS_COMBO_FROM) drawCombo()
        with(hourBanner) { draw(letters) }
        with(districtBanner) { draw(letters) }
        if (!paused()) return
        drawRect(color = Color(0x990C0816), topLeft = area.topLeft, size = area.size)
        write(
            text = shouts().carryOn,
            at = Offset(x = 195f, y = 420f),
            size = 26f,
            colour = Color.White,
        )
    }

    private fun show(news: RunNewsDomain) {
        sounds.hear(news = news, combo = run.combo)
        val feet = Offset(x = CAT_AT, y = camera.down(run.cat.y))
        when (news) {
            is RunNewsDomain.JumpedAgain ->
                confetti.burst(at = feet, count = 6, colours = Puff, speed = 80f)
            is RunNewsDomain.Landed ->
                confetti.burst(at = feet, count = 3, colours = Puff, speed = 50f)
            is RunNewsDomain.FishCaught -> confetti.burst(
                at = camera.spot(x = news.x, y = news.y),
                count = 3,
                colours = Neon,
                speed = 70f,
            )
            is RunNewsDomain.Smashed -> showSmashed(news)
            is RunNewsDomain.PigeonLandedOn -> {
                val at = camera.spot(x = news.x, y = news.y)
                leaving += LeavingPigeon(at)
                confetti.burst(
                    at = at - Offset(x = 0f, y = 14f),
                    count = 14,
                    colours = Feathers,
                    speed = 150f,
                )
                praise(text = shouts().pigeon, at = at, colour = Color.White)
            }
            is RunNewsDomain.CloseShave -> praise(
                text = shouts().closeShave,
                at = camera.spot(x = news.x, y = news.y),
                colour = PraiseColour,
            )
            is RunNewsDomain.Hurt -> {
                val ways = if (news.fell) shouts().fell else shouts().bumped
                confetti.burst(
                    at = Offset(x = 100f, y = feet.y - 14),
                    count = 20,
                    colours = Ouch,
                    speed = 220f,
                )
                words.say(
                    text = ways[mistakes++ % ways.size],
                    at = Offset(x = 150f, y = feet.y.coerceAtMost(660f) - 70),
                    colour = SoreColour,
                    size = 20f,
                    life = 1.1f,
                )
            }
            is RunNewsDomain.UmbrellaOpened -> words.say(
                text = shouts().umbrella,
                at = Offset(x = 150f, y = 420f),
                colour = PraiseColour,
                size = 24f,
                life = 1.1f,
            )
            is RunNewsDomain.ComboEnded -> words.say(
                text = shouts().inARow.replace(RunShouts.COUNT, news.count.toString()),
                at = Offset(x = 195f, y = 250f),
                colour = ComboColour,
                size = 26f,
                life = 1f,
            )
            is RunNewsDomain.PowerTaken, is RunNewsDomain.MissionDone ->
                confetti.burst(at = feet, count = 20, colours = Neon, speed = 200f)
        }
    }

    private fun showSmashed(news: RunNewsDomain.Smashed) {
        val at = camera.spot(x = news.x, y = news.y)
        val loot = news.loot
        val pieces = if (loot == null) {
            Neon
        } else {
            sprites[loot.spriteName].parts.mapNotNull { it.fill }.distinct()
        }
        confetti.burst(
            at = at - Offset(x = 0f, y = 14f),
            count = 12,
            colours = pieces,
            speed = 230f,
        )
        roofs.wake(roof = run.roofs.firstOrNull { news.x in it.x..it.end }, seconds = seconds)
        if (loot == null) return
        // Grandad gets a mention every time.
        val worthNaming = run.counts.loot[loot] == 1 || loot == LootDomain.URN
        if (worthNaming && seconds - namedAt > NAMED_FOR) {
            namedAt = seconds
            words.say(
                text = shouts().loot.getValue(loot),
                at = Offset(x = at.x.coerceIn(130f, 270f), y = at.y - 130),
                colour = Color.White,
                size = 14f,
                life = NAMED_FOR,
            )
        }
    }

    private fun praise(text: String, at: Offset, colour: Color) = words.say(
        text = text,
        at = Offset(x = at.x.coerceAtLeast(80f), y = at.y - 40),
        colour = colour,
        size = 17f,
    )

    private fun sparkle() = confetti.burst(
        at = Offset(x = 60f, y = camera.down(run.cat.y) - 18),
        count = 1,
        colours = Neon,
        speed = 60f,
    )

    private fun DrawScope.drawBehind(area: Rect) {
        val colours = light.colours
        with(sky) {
            draw(area = area, light = light, seconds = seconds)
            if (run.catnipLeft > 0) {
                val cat = Offset(x = 110f, y = camera.down(run.cat.y) - 20)
                drawRays(at = cat, turn = seconds * 170, 700f, CatnipColour.copy(alpha = 0.3f))
            }
        }
        with(farTown) {
            draw(
                area = area,
                ground = 575 - camera.down * 0.08f,
                gone = camera.across * 0.1f,
                colour = colours.farTown,
                lit = lerp(colours.farTown, colours.window, 0.45f),
            )
        }
        with(sky) { drawFog(area = area, light = light) }
        with(nearTown) {
            draw(
                area = area,
                ground = 700 - camera.down * 0.2f,
                gone = camera.across * 0.26f,
                colour = colours.nearTown,
                lit = lerp(colours.nearTown, colours.window, 0.6f),
            )
        }
    }

    // The furthest you have ever been, hung in the sky.
    private fun DrawScope.drawBest() {
        if (best < BEST_FROM) return
        val x = camera.across(best * RunTuning.METRE)
        if (x !in -90f..900f) return
        val colour = light.colours.window
        drawLine(
            color = colour,
            start = Offset(x = x, y = 334f),
            end = Offset(x = x, y = 640f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 7f)),
        )
        val width = shouts().best.length * 8f + 22
        drawRoundRect(
            color = colour,
            topLeft = Offset(x = x - width / 2, y = 306f),
            size = Size(width = width, height = 28f),
            cornerRadius = CornerRadius(14f),
        )
        with(letters) {
            write(
                text = shouts().best,
                at = Offset(x = x, y = 320f),
                size = 14f,
                colour = OutlineColour,
            )
        }
    }

    private fun DrawScope.drawLoose(thing: LooseThingDomain, area: Rect) {
        val at = camera.spot(x = thing.x, y = thing.y)
        if (at.x < area.left - 40 || at.x > area.right + 40) return
        when (val what = thing.what) {
            is LooseDomain.Fish -> drawSprite(
                sprite = sprites["fish"],
                at = at + Offset(x = 0f, y = sin(seconds * 5 + thing.x) * 2),
                scale = camera.zoom,
            )
            is LooseDomain.Breakable -> drawSprite(
                sprite = sprites[what.loot.spriteName],
                at = at,
                scale = camera.zoom,
            )
            is LooseDomain.Power -> {
                with(sky) { drawRays(at = at, turn = seconds * 57, 34f, Color(0x80FFF0AA)) }
                drawSprite(
                    sprite = sprites["power_${what.power.name.lowercase()}"],
                    at = at,
                    scale = camera.zoom,
                )
            }
        }
    }

    private fun DrawScope.drawLeaving(pigeon: LeavingPigeon) {
        val at = pigeon.from - Offset(x = pigeon.goneFor * 60, y = 20 + pigeon.goneFor * 330)
        drawSprite(sprite = sprites["pigeon_flying"], at = at)
        drawSprite(
            sprite = sprites["pigeon_wing"],
            at = at,
            turn = sin(pigeon.goneFor * 40) * 50,
        )
    }

    private fun DrawScope.drawCat() {
        // It flickers while nothing can hurt it.
        val hidden = run.safeFor > 0 && (seconds * FLASHES).toInt() % 2 == 1
        if (hidden && !run.over) return
        val cat = run.cat
        val wild = run.catnipLeft > 0
        val at = Offset(x = CAT_AT, y = camera.down(cat.y))
        val scale = camera.zoom * CAT_SCALE
        val pose = CatPose(
            stride = cat.x / STRIDE,
            inAir = !cat.onRoof,
            fall = cat.fall,
            worn = worn,
            rim = when {
                wild -> CatnipColour
                light.sun > 0.4f -> PaleColour
                else -> light.colours.trim
            },
            eyes = if (wild) Neon[(seconds * 9).toInt() % 2] else EyeColour,
            blinks = sin(seconds * 1.1f) > 0.985f,
        )
        if (run.over) {
            val up = overFor * 1.4f - 0.45f
            with(drawing) {
                draw(
                    at = at + Offset(x = overFor * 40, y = -60 + up * up * 260),
                    scale = scale,
                    pose = pose.copy(inAir = true, fall = 0f),
                    turn = overFor * 515,
                )
            }
            return
        }
        with(drawing) { draw(at = at, scale = scale, pose = pose) }
        if (run.hasUmbrella && !cat.onRoof && cat.fall > 200) {
            drawSprite(sprite = sprites["umbrella"], at = at, scale = scale)
        }
    }

    private fun DrawScope.drawLives() = repeat(RunTuning.LIVES) { index ->
        drawSprite(
            sprite = sprites["life"],
            at = Offset(x = 24f + index * 30, y = 82f),
            alpha = if (index < run.lives) 1f else 0.25f,
        )
    }

    private fun DrawScope.drawCombo() {
        val worth = run.combo.coerceAtMost(RunTuning.MOST_COMBO)
        val jump = 1 + (run.comboLeft - RunTuning.COMBO_HOLDS + 0.2f).coerceAtLeast(0f)
        write(
            text = "×$worth",
            at = Offset(x = 326f, y = 126f),
            size = (30 + worth) * jump,
            colour = ComboColour,
        )
        val corner = Offset(x = 296f, y = 154f)
        drawRect(
            color = Color(0x800C0816),
            topLeft = corner,
            size = Size(width = 60f, height = 5f),
        )
        drawRect(
            color = ComboColour,
            topLeft = corner,
            size = Size(width = 60 * run.comboLeft / RunTuning.COMBO_HOLDS, height = 5f),
        )
    }

    private fun DrawScope.write(text: String, at: Offset, size: Float, colour: Color) =
        with(letters) {
            write(text = text, at = at, size = size, colour = colour, outline = OutlineColour)
        }

    private class LeavingPigeon(val from: Offset, var goneFor: Float = 0f)
}
