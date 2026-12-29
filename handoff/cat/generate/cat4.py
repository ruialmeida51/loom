exec(open('/tmp/claude-0/w2.py').read())
D=B+'commonMain/'+P
def rm(*a):
    for x in a:
        for f in glob.glob(D+x):
            os.remove(f)
rm('domain/PlaceTuning.kt','domain/PowerTuning.kt','domain/RunTuning.kt',*['domain/model/%s.kt'%x for x in 'ChaseDomain LooseDomain LooseThingDomain MissionDomain MissionKindDomain ObstacleDomain ObstacleKindDomain PowerLeftDomain PerksDomain RoofDomain RoofKindDomain RunCountsDomain RunGearDomain RunNewsDomain CatDomain RunOutcomeDomain'.split()],
 *['domain/run/%s.kt'%x for x in 'BuiltRoof CatMotion Conductor FishTrails Phrases PowersLeft RoofBuilder RoofFurnisher RoofPlan RoofRun Route'.split()],
 *['presentation/board/%s.kt'%x for x in 'FlungThings LooseDrawing ObstacleDrawing RunBanner ChaseDrawing PowerDrawing RunGauges'.split()],
 'presentation/screen/ChargeSheetScreen.kt','presentation/components/PlacePicker.kt','presentation/viewmodel/contracts/RunNotice.kt','data/local/model/SavedMission.kt','presentation/text/LootText.kt')
for f in ('domain/CarefulWalk.kt','domain/PersonBot.kt','domain/CatGameTest.kt','domain/RunBalanceTest.kt'):
    q=B+'commonTest/'+P+f
    if os.path.exists(q): os.remove(q)
q=B+'jvmTest/'+P+'presentation/RunPicturesTest.kt'
if os.path.exists(q): os.remove(q)

M='domain/model/'
new(M+'PowerDomain.kt','''
/** Found on the way, one kind in each level. */
enum class PowerDomain {
    // Every fish nearby comes to the cat.
    MAGNET,

    // One mistake does not count.
    SHIELD,

    // One more dash before it lands.
    SPRINGS,
}
''')
new(M+'PlaceDomain.kt','''
/** Where a level takes place, from its first roof to its last. */
enum class PlaceDomain {
    ROOFTOPS,
    GARDENS,
    MARKET,
    HARBOUR,
    SNOW,
}
''')
new(M+'RunnerDomain.kt','''
/** Who runs. The [price] is in fish, and the first one is free because it did it. */
enum class RunnerDomain(val price: Int) {
    BLACK_CAT(price = 0),
    MARMALADE(price = 400),
    GRANNY(price = 900),
    SAUSAGE(price = 1_800),
    BARON(price = 3_000),
    GRANDAD(price = 5_000),
}
''')
new(M+'DisguiseDomain.kt','''
/** What the cat has on. It helps with nothing. The [price] is in fish. */
enum class DisguiseDomain(val price: Int) {
    BOW(price = 120),
    THIMBLE(price = 250),
    WITCH(price = 300),
    COSY(price = 400),
    PIXEL_GLASSES(price = 500),
    NIGHTCAP(price = 700),
    DETECTIVE(price = 850),
    SPACE_HELMET(price = 1_000),
    CROWN(price = 1_200),
}
''')
new(M+'UpgradeDomain.kt','''
/**
 * What fish buy for good, one level at a time.
 *
 * @param prices what each level costs.
 * @param first what there is without any, and [each] is what a level adds to that.
 */
enum class UpgradeDomain(val prices: List<Int>, private val first: Float, private val each: Float) {
    // How many seconds a magnet lasts.
    MAGNET(prices = listOf(150, 400, 900), first = 8f, each = 2f),

    // How many seconds springs last.
    SPRINGS(prices = listOf(150, 400, 900), first = 8f, each = 2f),

    // How many seconds the fishmonger stays close after a mistake.
    HEAD_START(prices = listOf(250, 600, 1_300), first = 4.5f, each = -0.7f),

    // How many fish in a hundred come on top.
    POCKETS(prices = listOf(300, 800, 1_600), first = 0f, each = 10f),

    // Every level starts in one.
    BUBBLE(prices = listOf(1_500), first = 0f, each = 1f),
    ;

    fun at(level: Int): Float = first + each * level
}
''')
new(M+'LevelBestDomain.kt','''
/** The most anybody brought home from a level. */
data class LevelBestDomain(val fish: Int = 0, val secrets: Int = 0)
''')
new(M+'CatProgressDomain.kt','''
private const val HUNDRED = 100

/**
 * One person's cat.
 *
 * @param open how many levels can be played, and [level] is the one that is next.
 * @param bests what was brought home from each finished level.
 * @param upgrades how many levels of each were bought.
 * @param runners the cats that are yours, and [runner] is the one that runs.
 */
data class CatProgressDomain(
    val fish: Int = 0,
    val open: Int = 1,
    val level: Int = 1,
    val bests: Map<Int, LevelBestDomain> = emptyMap(),
    val disguises: Set<DisguiseDomain> = emptySet(),
    val worn: DisguiseDomain? = null,
    val upgrades: Map<UpgradeDomain, Int> = emptyMap(),
    val runners: Set<RunnerDomain> = setOf(RunnerDomain.BLACK_CAT),
    val runner: RunnerDomain = RunnerDomain.BLACK_CAT,
) {
    val finished: Int get() = open - 1

    // What the next level is set off with.
    val gear: EscapeGear
        get() = EscapeGear(
            magnetSeconds = now(UpgradeDomain.MAGNET),
            springSeconds = now(UpgradeDomain.SPRINGS),
            closeSeconds = now(UpgradeDomain.HEAD_START),
            bubble = now(UpgradeDomain.BUBBLE) > 0,
        )

    // Whether it could pay for something in the shop that it does not have yet.
    val canBuy: Boolean
        get() {
            val prices = UpgradeDomain.entries.mapNotNull(::priceOf) +
                (RunnerDomain.entries - runners).map(RunnerDomain::price) +
                (DisguiseDomain.entries - disguises).map(DisguiseDomain::price)
            return prices.any { it <= fish }
        }

    /** What the next level of [upgrade] costs. Null when there is none. */
    fun priceOf(upgrade: UpgradeDomain): Int? = upgrade.prices.getOrNull(upgrades[upgrade] ?: 0)

    /** What [caught] fish are worth, with what fits into the pockets on top. */
    fun paidFor(caught: Int): Int =
        caught + (caught * now(UpgradeDomain.POCKETS) / HUNDRED).roundToInt()

    private fun now(upgrade: UpgradeDomain): Float = upgrade.at(upgrades[upgrade] ?: 0)
}
''',imp=['kotlin.math.roundToInt'])
new(M+'EscapeOutcomeDomain.kt','''
/**
 * How a level went.
 *
 * @param paid what the fish came to in the end.
 * @param clean nothing went wrong on the way.
 * @param isBest nobody ever brought more home from it, and it was not the first time.
 */
data class EscapeOutcomeDomain(
    val level: Int,
    val loot: LootDomain,
    val paid: Int,
    val secrets: Int,
    val secretsOf: Int,
    val clean: Boolean,
    val isBest: Boolean,
)
''')
new(M+'level/HomeTaleDomain.kt','''
private const val STARTS = 0.5f
private const val EACH_FISH = 0.03f
private const val ALL_FISH = 1.5f
private const val EACH_SECRET = 0.45f
private const val SITS_STILL = 0.5f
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
    val fallsAt: Float = pawAt + PUSHES_FOR
    val breaksAt: Float = fallsAt + FALLS_FOR
    val endsAt: Float = breaksAt + ENJOYS_IT

    fun fishAt(seconds: Float): Int = ((seconds - STARTS) / eachFish).toInt().coerceIn(0, fish)

    fun secretsAt(seconds: Float): Int = when {
        seconds < secretsAt -> 0
        else -> ((seconds - secretsAt) / EACH_SECRET + 1).toInt().coerceAtMost(secrets)
    }
}
''')
new('domain/run/EscapeGear.kt','''
/**
 * What the upgrades do for a run.
 *
 * @param closeSeconds how long the fishmonger stays close after a mistake.
 * @param bubble a level starts with one.
 */
data class EscapeGear(
    val magnetSeconds: Float = UpgradeDomain.MAGNET.at(level = 0),
    val springSeconds: Float = UpgradeDomain.SPRINGS.at(level = 0),
    val closeSeconds: Float = UpgradeDomain.HEAD_START.at(level = 0),
    val bubble: Boolean = false,
)
''')
new('domain/run/CatGame.kt','''
/** The levels one after another, and what the fish from them buy. */
internal class CatGame(start: CatProgressDomain) {
    var progress: CatProgressDomain = start
        private set
    var run: EscapeRun? = null
        private set

    // Set as soon as the cat is home.
    var outcome: EscapeOutcomeDomain? = null
        private set

    fun onLevel(level: Int): Boolean {
        if (level !in 1..progress.open) return false
        progress = progress.copy(level = level)
        return true
    }

    fun onStarted() {
        outcome = null
        run = EscapeRun(level = LevelBuilder(progress.level).build(), gear = progress.gear)
    }

    fun advance(seconds: Float): List<EscapeNewsDomain> {
        val current = run ?: return emptyList()
        current.advance(seconds)
        val news = current.takeNews()
        if (EscapeNewsDomain.CameHome in news) finish(current)
        return news
    }

    /** What the cat had so far counts. Null when there was nothing to leave. */
    fun onLeft(): CatProgressDomain? {
        val current = run ?: return null
        run = null
        if (outcome != null) return progress
        progress = progress.copy(fish = progress.fish + progress.paidFor(current.fish))
        return progress
    }

    fun onUpgrade(upgrade: UpgradeDomain): Boolean {
        val price = progress.priceOf(upgrade) ?: return false
        val level = progress.upgrades[upgrade] ?: 0
        return pay(price) { copy(upgrades = upgrades + (upgrade to level + 1)) }
    }

    fun onRunner(runner: RunnerDomain): Boolean {
        val price = if (runner in progress.runners) 0 else runner.price
        return pay(price) { copy(runners = runners + runner, runner = runner) }
    }

    fun onDisguise(disguise: DisguiseDomain): Boolean {
        val price = if (disguise in progress.disguises) 0 else disguise.price
        val worn = if (disguise == progress.worn) null else disguise
        return pay(price) { copy(disguises = disguises + disguise, worn = worn) }
    }

    private fun pay(price: Int, change: CatProgressDomain.() -> CatProgressDomain): Boolean {
        if (price > progress.fish) return false
        progress = progress.copy(fish = progress.fish - price).change()
        return true
    }

    private fun finish(run: EscapeRun) {
        val number = run.level.number
        val before = progress.bests[number]
        val best = LevelBestDomain(
            fish = maxOf(run.fish, before?.fish ?: 0),
            secrets = maxOf(run.secrets.size, before?.secrets ?: 0),
        )
        val paid = progress.paidFor(run.fish)
        outcome = EscapeOutcomeDomain(
            level = number,
            loot = run.level.loot,
            paid = paid,
            secrets = run.secrets.size,
            secretsOf = run.level.secrets,
            clean = run.isClean,
            isBest = before != null && run.fish > before.fish,
        )
        progress = progress.copy(
            fish = progress.fish + paid,
            open = maxOf(progress.open, number + 1),
            level = number + 1,
            bests = progress.bests + (number to best),
        )
    }
}
''')
new('data/local/model/SavedCat.kt','''
/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedCat(
    val fish: Int = 0,
    val open: Int = 1,
    val level: Int = 1,
    val bests: Map<Int, SavedLevelBest> = emptyMap(),
    val disguises: List<String> = emptyList(),
    val worn: String? = null,
    val upgrades: Map<String, Int> = emptyMap(),
    val runners: List<String> = emptyList(),
    val runner: String? = null,
)
''',imp=['kotlinx.serialization.Serializable'])
new('data/local/model/SavedLevelBest.kt','''
@Serializable
internal data class SavedLevelBest(val fish: Int = 0, val secrets: Int = 0)
''',imp=['kotlinx.serialization.Serializable'])
new('data/local/mapper/CatProgressToSaved.kt','''
internal fun CatProgressDomain.toSaved(): SavedCat = SavedCat(
    fish = fish,
    open = open,
    level = level,
    bests = bests.mapValues { (_, best) ->
        SavedLevelBest(fish = best.fish, secrets = best.secrets)
    },
    disguises = disguises.map { it.name },
    worn = worn?.name,
    upgrades = upgrades.mapKeys { (upgrade, _) -> upgrade.name },
    runners = runners.map { it.name },
    runner = runner.name,
)
''')
new('data/local/mapper/SavedCatToDomain.kt','''
// A name this version does not know is left out.
internal fun SavedCat.toDomain(): CatProgressDomain {
    val fresh = CatProgressDomain()
    return CatProgressDomain(
        fish = fish,
        open = open.coerceAtLeast(1),
        level = level.coerceIn(1, open.coerceAtLeast(1)),
        bests = bests.mapValues { (_, best) ->
            LevelBestDomain(fish = best.fish, secrets = best.secrets)
        },
        disguises = disguises.mapNotNull(::disguise).toSet(),
        worn = worn?.let(::disguise),
        upgrades = UpgradeDomain.entries.filter { it.name in upgrades }
            .associateWith { upgrades.getValue(it.name).coerceIn(0, it.prices.size) },
        runners = fresh.runners + runners.mapNotNull(::runner),
        runner = runner?.let(::runner) ?: fresh.runner,
    )
}

private fun runner(name: String) = RunnerDomain.entries.firstOrNull { it.name == name }

private fun disguise(name: String) = DisguiseDomain.entries.firstOrNull { it.name == name }
''')

# ---------- board
Bd='presentation/board/'
new(Bd+'RunCamera.kt','''
private const val SHAKES_FOR = 0.2f
private const val SHAKES = 95f
private const val CAT_AT = 118f

// On a wide board the cat runs a little further in.
private const val WIDE_FROM = 420f
private const val WIDE_SHARE = 0.2f
private const val WIDE_MOST = 127f
private const val HOME_SHARE = 0.6f
private const val SLIDES_OVER = 3f

// How high above the ground the board lets the cat get before it goes up with it.
private const val ROOM = 230f
private const val STANDS_SHARE = 0.45f
private const val JUMPS_SHARE = 0.8f
private const val DEEP = 40f
private const val LOOKS_AHEAD = 30f
private const val GOES_UP = 4.5f
private const val GOES_DOWN = 7f
private const val STREET_FOLLOWS = 5f

private const val DASH_LEAVES = 0.5f
private const val CATCHES_UP = 3.6f

/**
 * Where the board looks. Along the way it stays with the cat, and only a dash gets a little ahead.
 * It goes up when the cat does, and never for a jump on the spot.
 */
internal class RunCamera {
    // How far along the cat is, in pixels of the drawings, and how far up the board looks.
    var x = 0f
        private set
    var up = 0f
        private set

    // The roofs around the cat, below which it gets dark.
    var ground = 0f
        private set
    private var stood = 0f
    private var behind = 0f
    private var left = 0f
    private var catAt = 0f
    private var catGoesTo = CAT_AT
    private var joltLeft = 0f
    private var jolt = 0f

    fun lookAt(area: Rect, isHome: Boolean) {
        left = area.left
        catGoesTo = if (isHome) {
            area.width * HOME_SHARE
        } else {
            CAT_AT + ((area.width - WIDE_FROM) * WIDE_SHARE).coerceIn(0f, WIDE_MOST)
        }
        if (catAt == 0f) catAt = catGoesTo
    }

    fun follow(run: EscapeRun, seconds: Float) {
        val cat = run.cat
        val seen = run.seen
        if (cat.dashing > 0) behind += run.level.speed * DASH_LEAVES * seconds
        behind -= behind * part(pace = CATCHES_UP, seconds = seconds)
        x = seen.x - behind
        catAt += (catGoesTo - catAt) * part(pace = SLIDES_OVER, seconds = seconds)
        joltLeft = (joltLeft - seconds).coerceAtLeast(0f)
        if (run.phase == RunPhaseDomain.LOST) return
        val next = run.level.houses.firstOrNull { it.end > seen.x + LOOKS_AHEAD }?.height ?: stood
        ground += (next - ground) * part(pace = STREET_FOLLOWS, seconds = seconds)
        if (cat.onFeet || cat.climbs != null) stood = seen.height
        val wanted = if (seen.height < next - DEEP) {
            minOf(next, seen.height + DEEP)
        } else {
            maxOf(next, stood - ROOM * STANDS_SHARE, seen.height - ROOM * JUMPS_SHARE)
        }
        val pace = if (wanted < up) GOES_DOWN else GOES_UP
        up += (wanted - up) * part(pace = pace, seconds = seconds)
    }

    /** The cat goes on somewhere else. */
    fun jumpTo(run: EscapeRun) {
        stood = run.cat.height
        up = stood
        ground = stood
        behind = 0f
        x = run.cat.x
    }

    /** Shakes it a little, for what hurts. */
    fun jolt(points: Float) {
        jolt = points
        joltLeft = SHAKES_FOR
    }

    fun across(x: Float): Float = left + catAt + (x - this.x) * PIXEL

    fun down(height: Float): Float =
        STREET - (height - up) * PIXEL + sin(joltLeft * SHAKES) * jolt * joltLeft / SHAKES_FOR

    fun spot(x: Float, height: Float): Offset = Offset(x = across(x), y = down(height))

    private fun part(pace: Float, seconds: Float): Float = 1 - exp(-pace * seconds)

    companion object {
        // Where the cat's feet are on the board when it just runs.
        const val STREET = 590f
    }
}
''')
new(Bd+'CatPose.kt','''
private const val PIXELS_PER_FRAME = 6.5f
private const val RISES = 130f
private const val CROUCHES_FOR = 0.06f
private const val SORE_FOR = 0.25f
private const val BREATHES = 2.4f
private const val TAIL = 2.2f

// How long it takes to lift a paw, twice, and then to push.
private const val FIRST_PAW = 0.22f
private const val SECOND_PAW = 0.9f
private const val PUSHES = 2f
private const val PUSHED = 2.45f

/**
 * What the cat is doing.
 *
 * @param frames how many drawings there are of it.
 */
internal enum class CatPose(val frames: Int = 1) {
    RUN(frames = 8),
    RISE,
    TOP,
    FALL,
    LAND,
    HURT,
    SLIDE,
    POUNCE,
    CROUCH(frames = 3),
    SIT(frames = 2),
    PAW,
    PUSH,
    ;

    companion object {
        /** @param seconds how long the board has been open. */
        fun of(run: EscapeRun, seconds: Float): Pair<CatPose, Int> {
            val cat = run.cat
            return when {
                run.phase == RunPhaseDomain.READY -> CROUCH to (seconds * BREATHES).toInt() % 3
                run.phase == RunPhaseDomain.HOME -> atHome(run, seconds)
                run.phase == RunPhaseDomain.LOST || cat.bumped > SORE_FOR -> HURT to 0
                cat.climbs != null -> RISE to 0
                cat.sliding > 0 -> SLIDE to 0
                cat.slams -> LAND to 0
                cat.dashing > 0 -> POUNCE to 0
                !cat.onFeet -> inTheAir(cat.rising) to 0
                cat.sinceLanding < CROUCHES_FOR -> LAND to 0
                // By how far it is, so that its feet never slide.
                else -> RUN to (run.seen.x / PIXELS_PER_FRAME).toInt().mod(RUN.frames)
            }
        }

        private fun inTheAir(rising: Float): CatPose = when {
            rising > RISES -> RISE
            rising > -RISES -> TOP
            else -> FALL
        }

        private fun atHome(run: EscapeRun, seconds: Float): Pair<CatPose, Int> {
            val since = run.phaseSeconds - run.tale.pawAt
            return when {
                since in 0f..FIRST_PAW || since in SECOND_PAW..SECOND_PAW + FIRST_PAW -> PAW to 0
                since in PUSHES..PUSHED -> PUSH to 0
                since > 0 && since < PUSHED -> SIT to 0
                else -> SIT to if (sin(seconds * TAIL) > 0) 1 else 0
            }
        }
    }
}
''')
new(Bd+'CatDrawing.kt','''
// Where the loot hangs, from the top of its head.
private val Mouth = Offset(x = 13f, y = 24f)

/** One of the cats, with whatever it has on. */
internal class CatDrawing(
    private val sheet: PixelSheet,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
) {
    private val poses = CatPose.entries.associateWith { pose ->
        List(pose.frames) { frame -> sheet["${runner.spriteName}_${pose.name.lowercase()}$frame"] }
    }
    private val hat = worn?.let { sheet[it.spriteName] }

    /**
     * @param at where its feet are.
     * @param carries what it has in its mouth, and [swings] how far that has been thrown up.
     */
    fun DrawScope.draw(
        at: Offset,
        pose: CatPose,
        frame: Int = 0,
        scale: Float = PIXEL,
        alpha: Float = 1f,
        carries: LootDomain? = null,
        swings: Float = 0f,
    ) {
        val sprite = poses.getValue(pose)[frame]
        val head = at + sprite.headFromFeet() * scale
        if (carries != null) {
            drawPixels(
                sheet = sheet,
                sprite = sheet[carries.spriteName],
                at = head + (Mouth - Offset(x = 0f, y = swings)) * scale,
                scale = scale,
                turn = swings * 2,
            )
        }
        drawPixels(sheet = sheet, sprite = sprite, at = at, scale = scale, alpha = alpha)
        if (hat != null) {
            drawPixels(sheet = sheet, sprite = hat, at = head, scale = scale, alpha = alpha)
        }
    }

    private fun PixelSprite.headFromFeet(): Offset {
        val between = mark - anchor
        return Offset(x = between.x.toFloat(), y = between.y.toFloat())
    }
}
''')
new(Bd+'RunnerDrawing.kt','''
private const val STIFF = 420f
private const val CALMS = 24f
private const val SWING_STIFF = 300f
private const val SWING_CALMS = 14f
private const val SWINGS_MOST = 5f
private const val SQUASH = 0.28f
private const val SHADOWS = 5
private const val FLASHES = 14
private const val BLINKS = 10f
private const val BLINKS_WITHIN = 1.6f
private const val PUTS_IT_DOWN = 0.35f

private val Streak = Color(0xFFFFF6E4)

/** The cat of a level: how it squashes and stretches, and what is around it. */
internal class RunnerDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val cat: CatDrawing,
) {
    private var squash = 0f
    private var squashes = 0f
    private var swing = 0f
    private var swings = 0f
    private val shadows = ArrayDeque<Offset>()

    /** Squashes it, or stretches it for less than zero. */
    fun press(part: Float) {
        squash = part
        squashes = 0f
    }

    /** What it carries is thrown up, or down for less than zero. */
    fun swing(pace: Float) {
        swings += pace
    }

    fun onFrame(seconds: Float) {
        squashes += (-squash * STIFF - squashes * CALMS) * seconds
        squash = (squash + squashes * seconds).coerceIn(-1f, 1f)
        swings += (-swing * SWING_STIFF - swings * SWING_CALMS) * seconds
        swing = (swing + swings * seconds).coerceIn(-SWINGS_MOST, SWINGS_MOST)
        shadows.addLast(Offset(x = run.seen.x, y = run.seen.height))
        if (shadows.size > SHADOWS) shadows.removeAt(0)
    }

    fun DrawScope.draw(camera: RunCamera, seconds: Float) {
        val state = run.cat
        // It flickers while nothing can hurt it.
        val isSafe = state.safe > 0 && run.phase == RunPhaseDomain.RUNNING
        if (isSafe && (seconds * FLASHES).toInt() % 2 == 1) return
        val at = camera.spot(x = run.seen.x, height = run.seen.height)
        if (state.slams) drawStreaks(at)
        if (state.dashing > 0) drawShadows(camera)
        val (pose, frame) = CatPose.of(run = run, seconds = seconds)
        val wide = if (state.slams) 1 - SQUASH else 1 + squash * SQUASH
        val high = if (state.slams) 1 + SQUASH else 1 - squash * SQUASH
        withTransform({ scale(scaleX = wide, scaleY = high, pivot = at) }) {
            with(cat) {
                draw(
                    at = at,
                    pose = pose,
                    frame = frame,
                    carries = if (carries()) run.level.loot else null,
                    swings = swing,
                )
            }
        }
        drawPower(at = at, seconds = seconds)
    }

    private fun carries(): Boolean = when (run.phase) {
        RunPhaseDomain.READY, RunPhaseDomain.GRABBING -> false
        RunPhaseDomain.HOME -> run.phaseSeconds < PUTS_IT_DOWN
        else -> true
    }

    private fun DrawScope.drawShadows(camera: RunCamera) =
        shadows.forEachIndexed { index, shadow ->
            with(cat) {
                draw(
                    at = camera.spot(x = shadow.x, height = shadow.y),
                    pose = CatPose.POUNCE,
                    alpha = 0.12f + index * 0.07f,
                )
            }
        }

    private fun DrawScope.drawStreaks(at: Offset) {
        for (row in 1..4) {
            for (across in listOf(-11f, 0f, 10f)) {
                drawRect(
                    color = Streak,
                    topLeft = at + Offset(x = across, y = -26f - row * 13) * PIXEL,
                    size = Size(width = 2f, height = 9f) * PIXEL,
                    alpha = if (row < 3) 1f else 0.5f,
                )
            }
        }
    }

    private fun DrawScope.drawPower(at: Offset, seconds: Float) = with(pictures) {
        if (run.cat.bubble) draw(name = "around", at = at + Offset(x = 3f, y = -17f) * PIXEL)
        val shows = run.cat.powerLeft > BLINKS_WITHIN || (seconds * BLINKS).toInt() % 2 == 1
        if (!shows) return@with
        when (run.cat.power) {
            PowerDomain.SPRINGS -> for (across in listOf(-13f, 13f)) {
                draw(name = "coil", at = at + Offset(x = across, y = 3f) * PIXEL)
            }
            PowerDomain.MAGNET -> draw(
                name = PowerDomain.MAGNET.spriteName,
                at = at + Offset(x = -6f, y = -52f) * PIXEL,
            )
            PowerDomain.SHIELD, null -> Unit
        }
    }
}
''')
new(Bd+'ChaserDrawing.kt','''
private const val PIXELS_PER_FRAME = 9f
private const val WAVES = 7f
private const val HOPS = 11f
private const val HOPS_HIGH = 5f
private const val STANDS_BEFORE_EDGE = 40f
private const val MARK_UP = 92f
private const val MARK_JUMPS = 9f
private const val WAKES_FOR = 1.2f
private const val CATCHES = 2
private const val FRAMES = 8

/** Fátima, asleep, behind the cat, and at the end of the last roof with nowhere to go. */
internal class ChaserDrawing(private val pictures: RunPictures) {

    fun DrawScope.draw(run: EscapeRun, camera: RunCamera, seconds: Float) = with(pictures) {
        val chaser = run.chaser
        val x = minOf(run.seen.chaserX, run.level.edge - STANDS_BEFORE_EDGE)
        val gaveUp = run.phase == RunPhaseDomain.ESCAPING ||
            run.phase == RunPhaseDomain.COMING_HOME || run.phase == RunPhaseDomain.HOME
        val height = if (gaveUp) {
            run.level.heightAt(x) + abs(sin(seconds * HOPS)) * HOPS_HIGH
        } else {
            chaser.height
        }
        val name = when {
            run.wasCaught && run.phase == RunPhaseDomain.LOST -> "fatima_throws_$CATCHES"
            gaveUp -> "fatima_throws_${(seconds * WAVES).toInt() % 2 * 3}"
            chaser.runs -> "fatima_${(x / PIXELS_PER_FRAME).toInt().mod(FRAMES)}"
            else -> "fatima_0"
        }
        draw(name = name, at = camera.spot(x = x, height = height))
        val wakes = chaser.wakes != null && !chaser.runs
        if (wakes || gaveUp && run.phaseSeconds < WAKES_FOR) {
            val up = MARK_UP + abs(sin(seconds * MARK_JUMPS)) * HOPS_HIGH
            draw(name = "warn", at = camera.spot(x = x + 6, height = height + up), scale = WARNS)
        }
    }

    companion object {
        const val WARNS = PIXEL * 2
    }
}
''')
new(Bd+'ThingDrawing.kt','''
private const val OUTSIDE = 60f
private const val BLINKS = 9f
private const val LIT_WITHIN = 0.6f
private const val WARNS_WITHIN = 0.8f
private const val WARN_IN = 15f
private const val WASHING_UP = 76f
private const val CRATE_ARC = 300f
private const val HAND_UP = 60f
private const val DROPS_FROM = 12f
private const val MARK_UP = 34f
private const val PULLS_FROM = 120f
private const val PULLS_OVER = 60f
private const val MOST_PULL = 0.8f

/**
 * What is on the way. All that hurts has the same red line around it, which blinks when it is next,
 * and says so at the edge of the board before it comes into view.
 */
internal class ThingDrawing(private val run: EscapeRun, private val pictures: RunPictures) {

    fun DrawScope.draw(camera: RunCamera, area: Rect, seconds: Float) {
        val next = run.nextDanger()
        val near = next != null && next.x - run.cat.x < run.level.speed * LIT_WITHIN
        for (thing in run.level.things) {
            val across = camera.across(thing.x)
            if (across > area.right + OUTSIDE) break
            if (across < area.left - OUTSIDE || run.isGone(thing)) continue
            val lit = near && thing == next && (seconds * BLINKS).toInt() % 2 == 1
            drawThing(thing = thing, camera = camera, isLit = lit, seconds = seconds)
        }
        drawWarning(camera = camera, area = area)
    }

    private fun DrawScope.drawThing(
        thing: LevelThingDomain,
        camera: RunCamera,
        isLit: Boolean,
        seconds: Float,
    ) = with(pictures) {
        val at = camera.spot(x = thing.x, height = thing.height)
        val bob = Offset(x = 0f, y = sin(seconds * 4 + thing.x * 0.05f) * 1.5f * PIXEL)
        val lit = if (isLit) "_lit" else ""
        when (thing.kind) {
            ThingKindDomain.FISH -> draw(
                name = "fish_${(seconds * 4 + thing.index).toInt() % 2}",
                at = pulled(thing = thing, camera = camera) + bob,
            )
            ThingKindDomain.SECRET -> draw(name = "golden", at = at + bob)
            ThingKindDomain.POWER -> draw(name = run.level.power.spriteName, at = at + bob * 2f)
            ThingKindDomain.POT -> thing.loot?.let { draw(name = it.spriteName, at = at) }
            ThingKindDomain.PIGEON -> {
                val stands = run.level.heightAt(thing.x) == thing.height
                if (stands) {
                    draw(name = "pigeon_${(seconds * 2 + thing.index).toInt() % 2}", at = at)
                } else {
                    val frame = 2 + (seconds * 8 + thing.index).toInt() % 2
                    draw(name = "pigeon_$frame", at = at + bob)
                }
            }
            ThingKindDomain.CACTUS -> draw(name = "cactus$lit", at = at)
            ThingKindDomain.CHIMNEY -> draw(name = "chimney$lit", at = at)
            ThingKindDomain.WASHING -> {
                val sways = sin(seconds * 2 + thing.index)
                draw(name = "washing_posts", at = at)
                draw(name = "washing$lit", at = at + Offset(x = sways, y = -WASHING_UP) * PIXEL)
            }
            ThingKindDomain.CRATE -> drawCrate(thing, camera, lit, seconds)
        }
    }

    // With a magnet they come closer before they are caught.
    private fun pulled(thing: LevelThingDomain, camera: RunCamera): Offset {
        val at = Offset(x = thing.x, y = thing.height)
        if (run.cat.power != PowerDomain.MAGNET) return camera.spot(x = at.x, height = at.y)
        val cat = Offset(x = run.seen.x, y = run.seen.height + EscapingCat.MIDDLE)
        val away = (at - cat).getDistance()
        val part = ((PULLS_FROM - away) / PULLS_OVER).coerceIn(0f, MOST_PULL)
        val drawn = at + (cat - at) * part
        return camera.spot(x = drawn.x, height = drawn.y)
    }

    private fun DrawScope.drawCrate(
        crate: LevelThingDomain,
        camera: RunCamera,
        lit: String,
        seconds: Float,
    ) = with(pictures) {
        val part = run.crateFlown(crate) ?: return@with
        if (part == 1f) {
            draw(name = "crate$lit", at = camera.spot(x = crate.x, height = crate.height))
            return@with
        }
        if ((seconds * 12).toInt() % 2 == 0) {
            draw(
                name = "warn",
                at = camera.spot(x = crate.x, height = crate.height + MARK_UP),
                scale = ChaserDrawing.WARNS,
            )
        }
        val hand = run.chaser.height + HAND_UP
        val lands = crate.height + DROPS_FROM
        val height = hand + (lands - hand) * part + CRATE_ARC * part * (1 - part)
        val from = run.seen.chaserX
        draw(
            name = "crate",
            at = camera.spot(x = from + (crate.x - from) * part, height = height),
            turn = part * 360,
        )
    }

    private fun DrawScope.drawWarning(camera: RunCamera, area: Rect) {
        if (run.phase != RunPhaseDomain.RUNNING) return
        val coming = run.level.things.firstOrNull { thing ->
            thing.kind.hurts && thing.kind != ThingKindDomain.CRATE && !run.isGone(thing) &&
                camera.across(thing.x) > area.right
        } ?: return
        val outside = (camera.across(coming.x) - area.right) / PIXEL
        if (outside > run.level.speed * WARNS_WITHIN) return
        with(pictures) {
            draw(
                name = "warn",
                at = Offset(
                    x = area.right - WARN_IN * PIXEL,
                    y = camera.down(coming.height + MARK_UP),
                ),
                scale = ChaserDrawing.WARNS,
            )
        }
    }
}
''')
new(Bd+'RoofDrawing.kt','''
private const val ROOFS = 3

// The part of a roof that sticks out over its wall, and how far.
private const val EAVES = 44
private const val INSET = 3

// A long roof is a row of houses.
private const val LONGEST = 420
private const val PART = 288
private const val GIVES_FOR = 0.22f
private const val POST = 3f
private const val DEEP = 400f
private const val AWNING_HIGH = 26
private const val BOARD_HIGH = 13
private const val PLANK = 13f
private const val PLANK_WIDE = 11f
private const val SHAKES = 26f
private const val GLOWS = 17f

private val PostColour = Color(0xFF4A3550)
private val DarkWood = Color(0xFF3A2230)
private val LightWood = Color(0xFFE8B06A)
private val Wood = Color(0xFFC97F4A)
private val UnderWood = Color(0xFF9C5A38)
private val LampColour = Color(0xFF2F2040)
private val LampOut = Color(0xFF6D5D86)
private val LampLit = Color(0xFFFFD34F)

/** What the cat runs on: houses, and all that is put up over and between them. */
internal class RoofDrawing(private val pictures: RunPictures) {
    private val roofs = List(ROOFS) { index -> pictures.place["roof_$index"] }
    private val awnings = List(2) { frame -> pictures.things["awning_$frame"] }
    private val board = pictures.things["lift"]
    private var gave: StandDomain? = null
    private var gaveAt = 0f

    /** This awning has just thrown the cat. */
    fun give(awning: StandDomain, seconds: Float) {
        gave = awning
        gaveAt = seconds
    }

    fun DrawScope.draw(run: EscapeRun, camera: RunCamera, area: Rect, seconds: Float) {
        for (house in run.level.houses) {
            when {
                camera.across(house.end) < area.left || camera.across(house.x) > area.right -> Unit
                house.kind == StandKindDomain.AWNING ->
                    drawAwning(house, camera, seconds, posts = DEEP)
                else -> drawRow(house, camera, area)
            }
        }
        for (ledge in run.level.ledges) {
            val isOut = camera.across(ledge.end) < area.left || camera.across(ledge.x) > area.right
            if (isOut || run.isBroken(ledge)) continue
            val below = run.level.heightAt(ledge.x + POST)
            when (ledge.kind) {
                StandKindDomain.AWNING ->
                    drawAwning(ledge, camera, seconds, posts = ledge.height - below)
                StandKindDomain.PLANKS -> drawPlanks(ledge, run, camera, seconds)
                else -> drawBoard(ledge = ledge, run = run, camera = camera)
            }
        }
        run.level.lanterns.forEachIndexed { index, x ->
            val at = camera.spot(x = x, height = run.level.heightAt(x))
            if (at.x in area.left - DEEP..area.right + DEEP) {
                drawLantern(at = at, isLit = index <= run.lantern, seconds = seconds)
            }
        }
    }

    private fun DrawScope.drawRow(house: StandDomain, camera: RunCamera, area: Rect) {
        val whole = house.width.roundToInt()
        var from = 0
        var look = house.look
        while (from < whole) {
            val left = whole - from
            val width = if (left < LONGEST) left else PART
            val at = camera.spot(x = house.x + from, height = house.height)
            drawHouse(roof = roofs[look % ROOFS], at = at, whole = width, area = area)
            from += width
            look++
        }
    }

    private fun DrawScope.drawHouse(roof: PixelSprite, at: Offset, whole: Int, area: Rect) {
        for (from in 0 until whole step roof.size.width) {
            val length = minOf(roof.size.width, whole - from)
            val x = at.x + from * PIXEL
            if (x > area.right || x + length * PIXEL < area.left) continue
            drawPart(
                sprite = roof,
                part = IntRect(left = 0, top = 0, right = length, bottom = EAVES),
                at = Offset(x = x, y = at.y),
            )
            val first = if (from == 0) INSET else 0
            val last = if (from + length == whole) length - INSET else length
            if (last <= first) continue
            // The wall goes on for as far down as there is to see.
            var y = at.y + EAVES * PIXEL
            while (y < area.bottom) {
                drawPart(
                    sprite = roof,
                    part = IntRect(
                        left = first,
                        top = EAVES,
                        right = last,
                        bottom = roof.size.height,
                    ),
                    at = Offset(x = x + first * PIXEL, y = y),
                )
                y += (roof.size.height - EAVES) * PIXEL
            }
        }
    }

    private fun DrawScope.drawAwning(
        awning: StandDomain,
        camera: RunCamera,
        seconds: Float,
        posts: Float,
    ) {
        val at = camera.spot(x = awning.x, height = awning.height)
        for (across in listOf(POST + 1, awning.width - POST * 2)) {
            drawBlock(at = at, across = across, down = 4f, wide = POST, high = posts - 4, PostColour)
        }
        val gives = awning == gave && seconds - gaveAt < GIVES_FOR
        val sprite = awnings[if (gives) 1 else 0]
        // One cloth, however wide it is.
        val wide = awning.width / sprite.size.width
        val corner = at - Offset(x = 0f, y = sprite.anchor.y * PIXEL)
        withTransform({ scale(scaleX = wide, scaleY = 1f, pivot = corner) }) {
            drawPixelPart(
                sheet = pictures.things,
                sprite = sprite,
                part = IntRect(0, 0, sprite.size.width, minOf(AWNING_HIGH, sprite.size.height)),
                at = corner,
                scale = PIXEL,
            )
        }
    }

    private fun DrawScope.drawBoard(ledge: StandDomain, run: EscapeRun, camera: RunCamera) {
        val at = camera.spot(x = ledge.x, height = ledge.height)
        for (across in listOf(5f, ledge.width - 8)) {
            val below = run.level.houses.firstOrNull { it.isUnder(ledge.x + across) }?.height
            val high = ledge.height - (below ?: -DEEP) - 6
            if (high > 0) {
                drawBlock(at, across = across, down = 6f, wide = POST, high = high, PostColour)
            }
        }
        val whole = ledge.width.roundToInt()
        for (from in 0 until whole step board.size.width) {
            drawPixelPart(
                sheet = pictures.things,
                sprite = board,
                part = IntRect(
                    left = 0,
                    top = 0,
                    right = minOf(board.size.width, whole - from),
                    bottom = BOARD_HIGH,
                ),
                at = at + Offset(x = from * PIXEL, y = 0f),
                scale = PIXEL,
            )
        }
    }

    // Loose, with gaps between them, and they rattle when the cat is near.
    private fun DrawScope.drawPlanks(
        planks: StandDomain,
        run: EscapeRun,
        camera: RunCamera,
        seconds: Float,
    ) {
        val at = camera.spot(x = planks.x, height = planks.height)
        val isNear = run.cat.x > planks.x - 40 && run.cat.x < planks.end + 40
        val rattles = if (isNear) sin(seconds * SHAKES).roundToInt().toFloat() else 0f
        repeat((planks.width / PLANK).toInt()) { index ->
            val across = index * PLANK
            val down = if (index % 3 == 1) 1f + rattles else 0f
            drawBlock(at, across, down, wide = PLANK_WIDE, high = 11f, DarkWood)
            val wood = if (index % 2 == 0) Wood else LightWood
            drawBlock(at, across + 1, down + 1, wide = PLANK_WIDE - 2, high = 6f, wood)
            drawBlock(at, across + 1, down + 7, wide = PLANK_WIDE - 2, high = 3f, UnderWood)
            drawBlock(at, across + 3 + index % 3, down + 2, wide = 1f, high = 6f, DarkWood)
        }
    }

    private fun DrawScope.drawLantern(at: Offset, isLit: Boolean, seconds: Float) {
        if (isLit) {
            drawCircle(
                color = LampLit,
                radius = GLOWS * PIXEL,
                center = at - Offset(x = 0f, y = 38 * PIXEL),
                alpha = 0.28f + sin(seconds * 5) * 0.04f,
            )
        }
        drawBlock(at, across = -1f, down = -31f, wide = POST, high = 31f, PostColour)
        drawBlock(at, across = -4f, down = -3f, wide = 9f, high = POST, PostColour)
        drawBlock(at, across = -5f, down = -45f, wide = 11f, high = 14f, LampColour)
        val glass = if (isLit) LampLit else LampOut
        drawBlock(at, across = -3f, down = -43f, wide = 7f, high = 10f, glass)
        if (isLit) drawBlock(at, across = -1f, down = -41f, wide = POST, high = 6f, PaleColour)
    }

    private fun DrawScope.drawPart(sprite: PixelSprite, part: IntRect, at: Offset) =
        drawPixelPart(sheet = pictures.place, sprite = sprite, part = part, at = at, scale = PIXEL)
}

/** A plain block, measured in the pixels of the drawings from [at]. */
internal fun DrawScope.drawBlock(
    at: Offset,
    across: Float,
    down: Float,
    wide: Float,
    high: Float,
    colour: Color,
) = drawRect(
    color = colour,
    topLeft = at + Offset(x = across, y = down) * PIXEL,
    size = Size(width = wide, height = high.coerceAtLeast(0f)) * PIXEL,
)
''',imp=['kotlin.math.roundToInt'])
new(Bd+'StreetDrawing.kt','''
private const val STALL_X = 38f
private const val STALL_WIDE = 34f
private const val STALL_TOP = 14f
private const val LOOT_X = 55f
private const val SIGN_UP = 46f
private const val SIGN_TEXT_DOWN = 14f
private const val SIGN_LETTERS = 17f
private const val SIGN_WIDTH = 82f

private val StallColour = Color(0xFFB8763F)
private val StallLight = Color(0xFFE8A861)
private val LegColour = Color(0xFF4A3550)
private val SignInk = Color(0xFF4A2F38)

/** The fishmonger's stall, where a level starts, and what the signs say in the first one. */
internal class StreetDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    fun DrawScope.drawStall(camera: RunCamera) {
        val waits = run.phase == RunPhaseDomain.READY || run.phase == RunPhaseDomain.GRABBING
        if (!waits) return
        val at = camera.spot(x = STALL_X, height = STALL_TOP)
        drawBlock(at, across = 4f, down = 4f, wide = 3f, high = 10f, LegColour)
        drawBlock(at, across = STALL_WIDE - 7, down = 4f, wide = 3f, high = 10f, LegColour)
        drawBlock(at, across = 0f, down = 0f, wide = STALL_WIDE, high = 4f, StallColour)
        drawBlock(at, across = 0f, down = 0f, wide = STALL_WIDE, high = 1f, StallLight)
        with(pictures) {
            draw(
                name = run.level.loot.spriteName,
                at = camera.spot(x = LOOT_X, height = STALL_TOP),
            )
        }
    }

    fun DrawScope.drawSigns(camera: RunCamera, area: Rect) {
        for (sign in run.level.signs) {
            val at = camera.spot(x = sign.x, height = sign.height - SIGN_UP)
            if (at.x < area.left - SIGN_WIDTH || at.x > area.right + SIGN_WIDTH) continue
            with(pictures) { draw(name = "sign", at = at) }
            with(letters) {
                write(
                    text = shouts().lessons.getValue(sign.lesson),
                    at = at + Offset(x = 0f, y = SIGN_TEXT_DOWN * PIXEL),
                    size = SIGN_LETTERS,
                    colour = SignInk,
                    width = SIGN_WIDTH * PIXEL,
                )
            }
        }
    }
}
''')
new(Bd+'HomeDrawing.kt','''
private const val HEAP_FROM_SPOT = -72f
private const val HEAP_ROWS = 9
private const val HEAP_APART = 10f
private const val ROW_HIGH = 5f
private const val COUNT_UP = 62f
private const val COUNT_SIZE = 24f
private const val SECRETS_UP = 88f
private const val SECRETS_APART = 36f
private const val NOT_FOUND = 0.22f
private const val IN_THE_AIR = 4
private const val THROWS = 3f
private const val THROWN_HIGH = 160f
private const val SHELF_IN = 6f
private const val FIRST_PUSH = 3f
private const val SECOND_PUSH_AT = 0.9f
private const val WOBBLES = 40f
private const val WOBBLES_FOR = 0.25f

/** The cat's own roof: the heap of fish, what it found, and the thing on the edge. */
internal class HomeDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val letters: BoardLetters,
) {
    private val spot get() = run.level.spot
    private val heap = heapSpots()

    fun DrawScope.draw(camera: RunCamera) {
        if (run.phase != RunPhaseDomain.HOME) return
        val seconds = run.phaseSeconds
        val down = run.tale.fishAt(seconds)
        val middle = spot + HEAP_FROM_SPOT
        val each = (run.fish + heap.lastIndex) / heap.size
        val lying = if (each == 0) 0 else (down + each - 1) / each
        with(pictures) {
            for (index in 0 until lying.coerceAtMost(heap.size)) {
                val at = heap[index]
                draw(
                    name = "fish_${index % 2}",
                    at = camera.spot(x = middle + at.x, height = at.y),
                )
            }
            if (down in 1 until run.fish) drawThrown(camera, middle, seconds)
        }
        with(letters) {
            write(
                text = down.toString(),
                at = camera.spot(x = middle, height = COUNT_UP),
                size = COUNT_SIZE,
                colour = GoldColour,
                outline = OutlineColour,
            )
        }
        drawSecrets(camera, middle, shown = run.tale.secretsAt(seconds))
        drawLoot(camera, since = seconds - run.tale.pawAt)
    }

    private fun DrawScope.drawThrown(camera: RunCamera, middle: Float, seconds: Float) =
        repeat(IN_THE_AIR) { index ->
            val part = (seconds * THROWS + index / IN_THE_AIR.toFloat()) % 1
            val x = spot + (middle - spot) * part
            val height = 20 + THROWN_HIGH * part * (1 - part)
            with(pictures) {
                draw(name = "fish_0", at = camera.spot(x = x, height = height), turn = part * 280)
            }
        }

    private fun DrawScope.drawSecrets(camera: RunCamera, middle: Float, shown: Int) =
        repeat(shown) { index ->
            val x = middle + (index - (run.level.secrets - 1) / 2f) * SECRETS_APART
            with(pictures) {
                draw(
                    name = "golden",
                    at = camera.spot(x = x, height = SECRETS_UP),
                    alpha = if (index < run.secrets.size) 1f else NOT_FOUND,
                )
            }
        }

    private fun DrawScope.drawLoot(camera: RunCamera, since: Float) {
        if (run.phaseSeconds > run.tale.fallsAt) return
        val pushed = when {
            since < 0 -> 0f
            since < SECOND_PUSH_AT -> FIRST_PUSH
            else -> FIRST_PUSH * 2
        }
        val wobbles = since in 0f..WOBBLES_FOR ||
            since in SECOND_PUSH_AT..SECOND_PUSH_AT + WOBBLES_FOR
        with(pictures) {
            draw(
                name = run.level.loot.spriteName,
                at = camera.spot(x = run.level.shelf - SHELF_IN + pushed, height = 0f),
                turn = if (wobbles) sin(since * WOBBLES) * 4 else 0f,
            )
        }
    }

    private companion object {
        fun heapSpots(): List<Offset> = List(HEAP_ROWS) { row ->
            List(HEAP_ROWS - row) { index ->
                Offset(
                    x = (index - (HEAP_ROWS - 1 - row) / 2f) * HEAP_APART + row % 2 * 2 - 1,
                    y = row * ROW_HIGH + 3,
                )
            }
        }.flatten()
    }
}
''')
new(Bd+'PixelBits.kt','''
private const val MOST = 160
private const val FALL = 520f
private const val UPWARDS = 50f
private const val DUST_LASTS = 0.3f
private const val DUST_FRAMES = 3
private const val FLIES_FOR = 1.6f
private const val TURNS = 460f

/** Small things that fly about and stay behind. They mean nothing to the run. */
internal class PixelBits(private val pictures: RunPictures) {
    private val bits = mutableListOf<Bit>()
    private val dice = Dice(seed = 1)

    /** @param at how far along and how high, not where on the board. */
    fun burst(at: Offset, count: Int, colours: List<Color>, speed: Float, size: Int = 2) =
        repeat(count) {
            val angle = dice.roll() * 2 * PI.toFloat()
            val pace = speed * dice.between(from = 0.4f, to = 1.2f)
            add(
                Bit(
                    x = at.x,
                    height = at.y,
                    across = cos(angle) * pace,
                    rises = sin(angle) * pace + UPWARDS,
                    left = dice.between(from = 0.35f, to = 0.7f),
                    size = size + dice.below(2).toFloat(),
                    colour = dice.pick(colours),
                ),
            )
        }

    fun dust(at: Offset, across: Float = 0f) = add(
        Bit(x = at.x, height = at.y, across = across, rises = 6f, left = DUST_LASTS, isDust = true),
    )

    /** Something whole goes over the houses, turning. */
    fun fling(sprite: String, at: Offset, across: Float = 150f, rises: Float = 190f) = add(
        Bit(
            x = at.x,
            height = at.y,
            across = across,
            rises = rises,
            left = FLIES_FOR,
            sprite = sprite,
        ),
    )

    fun clear() = bits.clear()

    fun onFrame(seconds: Float) {
        for (bit in bits) bit.move(seconds)
        bits.removeAll { it.left <= 0 }
    }

    fun DrawScope.draw(camera: RunCamera) {
        for (bit in bits) {
            val at = camera.spot(x = bit.x, height = bit.height)
            when {
                bit.isDust -> with(pictures) {
                    val frame = ((1 - bit.left / DUST_LASTS) * DUST_FRAMES).toInt()
                    draw(name = "dust_${frame.coerceIn(0, DUST_FRAMES - 1)}", at = at)
                }
                bit.sprite != null ->
                    with(pictures) { draw(name = bit.sprite, at = at, turn = bit.turn) }
                else -> drawBlock(at, across = 0f, down = 0f, bit.size, bit.size, bit.colour)
            }
        }
    }

    private fun add(bit: Bit) {
        if (bits.size == MOST) bits.removeAt(0)
        bits += bit
    }

    private class Bit(
        var x: Float,
        var height: Float,
        val across: Float,
        var rises: Float,
        var left: Float,
        val size: Float = 0f,
        val colour: Color = Color.White,
        val sprite: String? = null,
        val isDust: Boolean = false,
    ) {
        var turn = 0f

        fun move(seconds: Float) {
            x += across * seconds
            height += rises * seconds
            left -= seconds
            if (isDust) return
            rises -= FALL * seconds
            turn += TURNS * seconds
        }
    }
}
''',imp=['kotlin.math.PI','kotlin.math.cos'])
new(Bd+'RunEffects.kt','''
private const val HARD_LANDING = 60f
private const val LETTERS = 20f
private const val WORDS_UP = 60f

private val Cream = Color(0xFFFFF6E4)
private val Gold = listOf(GoldColour, Color(0xFFFFF7CF), Color(0xFFFFB03A))
private val Feathers = listOf(Color(0xFFCFD6E6), Color(0xFF9AA3BD), Color(0xFFEEF2FA))
private val Splinters = listOf(Color(0xFFD79A5B), Color(0xFF8A5A3C), Color(0xFFF3C583))
private val Bubbles = listOf(Color(0xFF6FD0F5), Color(0xFFE6FBFF))
private val Sore = listOf(Cream, Color(0xFFFF5B6E))

/** Everything that flies, shakes or is shouted when something happens. The run knows none of it. */
internal class RunEffects(
    private val run: EscapeRun,
    private val camera: RunCamera,
    private val roofs: RoofDrawing,
    private val cat: RunnerDrawing,
    pictures: RunPictures,
    letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    private val bits = PixelBits(pictures)
    private val words = FloatingWords(letters = letters, outline = OutlineColour)
    private val feet: Offset get() = Offset(x = run.cat.x, y = run.cat.height)

    fun onFrame(seconds: Float) {
        bits.onFrame(seconds)
        words.onFrame(seconds)
    }

    fun DrawScope.draw() {
        with(bits) { draw(camera) }
        with(words) { draw() }
    }

    /** @param seconds how long the board has been open. */
    fun show(news: EscapeNewsDomain, seconds: Float) {
        when (news) {
            EscapeNewsDomain.Grabbed -> {
                bits.burst(at = feet + Offset(x = 8f, y = 20f), 10, Gold, speed = 90f)
                cat.press(-0.6f)
            }
            EscapeNewsDomain.Jumped -> {
                cat.press(-0.75f)
                puff(across = -10f)
            }
            EscapeNewsDomain.Dashed -> {
                cat.press(-0.35f)
                cat.swing(pace = 60f)
                puff(across = -16f, pace = -40f)
            }
            EscapeNewsDomain.Slid -> {
                cat.press(0.35f)
                puff(across = -14f)
            }
            EscapeNewsDomain.Climbed -> {
                cat.press(-0.4f)
                puff(across = 8f, pace = -20f)
            }
            is EscapeNewsDomain.Landed -> showLanding(news)
            is EscapeNewsDomain.WentThrough -> {
                camera.jolt(points = 5f)
                val middle = Offset(
                    x = (news.planks.x + news.planks.end) / 2,
                    y = news.planks.height,
                )
                bits.burst(at = middle, count = 18, colours = Splinters, speed = 110f, size = 5)
            }
            is EscapeNewsDomain.ThrownUp -> {
                roofs.give(awning = news.awning, seconds = seconds)
                cat.press(-1f)
                if (news.slammed) bits.burst(at = feet, 14, Gold, speed = 150f)
            }
            is EscapeNewsDomain.FishCaught -> bits.burst(news.thing.spot, 4, Gold, speed = 50f, size = 1)
            is EscapeNewsDomain.SecretFound -> {
                bits.burst(at = news.thing.spot, count = 22, colours = Gold, speed = 130f)
                say(text = shouts().secret, at = news.thing.spot, colour = GoldColour)
            }
            is EscapeNewsDomain.PowerTaken ->
                bits.burst(at = news.thing.spot, count = 14, colours = Bubbles, speed = 110f)
            is EscapeNewsDomain.Smashed -> showSmashed(news.thing)
            is EscapeNewsDomain.PigeonLandedOn -> {
                bits.burst(at = news.thing.spot, count = 12, colours = Feathers, speed = 80f)
                cat.press(-0.7f)
            }
            is EscapeNewsDomain.PigeonLeft -> {
                bits.burst(at = news.thing.spot, count = 6, colours = Feathers, speed = 60f)
                bits.fling(sprite = "pigeon_2", at = news.thing.spot, across = 70f, rises = 260f)
            }
            is EscapeNewsDomain.LanternLit -> {
                val lamp = Offset(x = news.x, y = run.level.heightAt(news.x) + 40)
                bits.burst(at = lamp, count = 12, colours = Gold, speed = 70f)
            }
            is EscapeNewsDomain.BubbleBurst -> {
                bits.burst(at = feet + Offset(x = 0f, y = 16f), 20, Bubbles, speed = 140f)
                fling(news.thing)
            }
            is EscapeNewsDomain.Bumped -> {
                camera.jolt(points = 7f)
                cat.press(0.7f)
                bits.burst(at = feet + Offset(x = 10f, y = 16f), 10, Sore, speed = 90f)
                fling(news.thing)
            }
            EscapeNewsDomain.Caught -> camera.jolt(points = 8f)
            EscapeNewsDomain.StartedAgain -> {
                bits.clear()
                camera.jumpTo(run)
            }
            EscapeNewsDomain.Leapt,
            EscapeNewsDomain.SlamBegan,
            EscapeNewsDomain.PowerEnded,
            EscapeNewsDomain.Fell,
            EscapeNewsDomain.JumpedHome,
            EscapeNewsDomain.CameHome,
            -> Unit
        }
    }

    /** What stood on the edge goes over it. */
    fun push(loot: LootDomain) = bits.fling(
        sprite = loot.spriteName,
        at = Offset(x = run.level.shelf + 6, y = 0f),
        across = 34f,
        rises = 40f,
    )

    fun shout(text: String) = words.say(
        text = text,
        at = Offset(x = 195f, y = 230f),
        colour = SoreColour,
        size = LETTERS,
        life = 2.2f,
    )

    private fun showLanding(news: EscapeNewsDomain.Landed) {
        if (news.slammed) {
            camera.jolt(points = 6f)
            cat.press(1f)
            cat.swing(pace = -120f)
            for (side in listOf(-1f, 1f)) {
                puff(across = side * 14, pace = side * 90)
                puff(across = side * 24, pace = side * 60)
            }
            bits.burst(at = feet, count = 10, colours = listOf(Cream), speed = 120f)
        } else if (news.speed > HARD_LANDING) {
            cat.press((news.speed / 420).coerceIn(0.25f, 0.9f))
            cat.swing(pace = -news.speed / 4)
            puff(across = -12f, pace = -30f)
            puff(across = 14f, pace = 30f)
        }
    }

    private fun showSmashed(thing: LevelThingDomain) {
        val middle = thing.spot + Offset(x = 0f, y = 12f)
        val loot = thing.loot
        if (loot == null) {
            bits.burst(at = middle, count = 16, colours = Splinters, speed = 150f, size = 3)
            return
        }
        bits.burst(at = middle, count = 12, colours = loot.pieces, speed = 130f)
        bits.fling(sprite = loot.spriteName, at = middle)
    }

    // Washing stays where it hangs.
    private fun fling(thing: LevelThingDomain?) {
        if (thing == null || thing.kind == ThingKindDomain.WASHING) return
        bits.fling(sprite = thing.kind.name.lowercase(), at = thing.spot, across = 210f)
    }

    private fun puff(across: Float, pace: Float = 0f) =
        bits.dust(at = feet + Offset(x = across, y = 0f), across = pace)

    private fun say(text: String, at: Offset, colour: Color) = words.say(
        text = text,
        at = camera.spot(x = at.x, height = at.y) - Offset(x = 0f, y = WORDS_UP),
        colour = colour,
        size = LETTERS,
        life = 1.1f,
    )

    private val LevelThingDomain.spot: Offset get() = Offset(x = x, y = height)
}
''')
new(Bd+'RunShouts.kt','''
/**
 * What the board writes, already in the player's language.
 *
 * @param lessons what the signs in the first level say.
 * @param loot what there is to steal.
 * @param chases what the fishmonger shouts when she starts throwing.
 */
@Immutable
internal data class RunShouts(
    val lessons: Map<LessonDomain, String>,
    val loot: Map<LootDomain, String>,
    val chases: List<String>,
    val level: String,
    val secret: String,
    val start: String,
    val carryOn: String,
)
''')
new(Bd+'RunSounds.kt','''
private const val FOOTSTEP = 0.35f
private const val NIBBLE = 0.45f
private const val HALF = 0.5f
private const val HARD_LANDING = 60f

/**
 * The noise of what just happened.
 *
 * @param trail how many fish in a row, which climb a scale of their own.
 */
internal fun GameSounds.hear(news: EscapeNewsDomain, trail: Int) = when (news) {
    EscapeNewsDomain.Grabbed -> play(GameSoundDomain.MEOW)
    EscapeNewsDomain.Jumped -> play(sound = GameSoundDomain.JUMP, volume = HALF)
    EscapeNewsDomain.Leapt,
    EscapeNewsDomain.Dashed,
    EscapeNewsDomain.SlamBegan,
    EscapeNewsDomain.Slid,
    EscapeNewsDomain.Fell,
    -> play(sound = GameSoundDomain.SWISH, volume = HALF)
    EscapeNewsDomain.Climbed -> play(sound = GameSoundDomain.SWISH, volume = FOOTSTEP)
    is EscapeNewsDomain.Landed -> when {
        news.slammed -> play(sound = GameSoundDomain.THUMP, volume = HALF)
        news.speed > HARD_LANDING -> play(sound = GameSoundDomain.LAND, volume = FOOTSTEP)
        else -> Unit
    }
    is EscapeNewsDomain.ThrownUp -> play(sound = GameSoundDomain.POP, step = 2)
    is EscapeNewsDomain.FishCaught ->
        play(sound = GameSoundDomain.COIN, step = trail - 1, volume = NIBBLE)
    is EscapeNewsDomain.SecretFound -> play(GameSoundDomain.CHIME)
    is EscapeNewsDomain.PowerTaken -> play(GameSoundDomain.SPARKLE)
    is EscapeNewsDomain.WentThrough,
    is EscapeNewsDomain.Smashed,
    -> play(sound = GameSoundDomain.CRASH, volume = HALF)
    is EscapeNewsDomain.PigeonLandedOn -> play(sound = GameSoundDomain.POP, step = 1)
    is EscapeNewsDomain.LanternLit -> play(sound = GameSoundDomain.SPARKLE, volume = NIBBLE)
    is EscapeNewsDomain.BubbleBurst -> play(sound = GameSoundDomain.POP, step = 0)
    is EscapeNewsDomain.Bumped,
    EscapeNewsDomain.Caught,
    -> play(GameSoundDomain.OUCH)
    EscapeNewsDomain.JumpedHome -> play(GameSoundDomain.MEOW)
    is EscapeNewsDomain.PigeonLeft,
    EscapeNewsDomain.PowerEnded,
    EscapeNewsDomain.StartedAgain,
    EscapeNewsDomain.CameHome,
    -> Unit
}
''')
new(Bd+'RunScene.kt','''
private const val TRAIL_HOLDS = 0.7f
private const val SWIPE = 26f
private const val WIPES_FROM = 0.22f
private const val WIPES_FOR = 0.3f
private const val OPENS_IN = 0.25f
private const val DUST_EVERY = 0.05f
private const val PURRS = 0.4f
private const val FIRST_TAP = 0.9f

private val WipeColour = Color(0xFF1D1535)

/**
 * One level. A press jumps and holding it jumps higher, a press in the air dashes, and a swipe down
 * slams or slides.
 *
 * @param paused it waits for a tap.
 * @param onAdvance moves the run on and says what happened in it.
 */
internal class RunScene(
    private val run: EscapeRun,
    pictures: RunPictures,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    private val paused: () -> Boolean,
    private val shouts: () -> RunShouts,
    private val onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    private val onPress: () -> Unit,
    private val onRelease: () -> Unit,
    private val onSwipeDown: () -> Unit,
) : GameScene, BoardTouch {

    private val camera = RunCamera()
    private val place = PlaceDrawing(sheet = pictures.place, place = run.level.place)
    private val roofs = RoofDrawing(pictures)
    private val street = StreetDrawing(run, pictures, letters, shouts)
    private val things = ThingDrawing(run = run, pictures = pictures)
    private val chaser = ChaserDrawing(pictures)
    private val home = HomeDrawing(run = run, pictures = pictures, letters = letters)
    private val cat = RunnerDrawing(
        run = run,
        pictures = pictures,
        cat = CatDrawing(sheet = pictures.things, runner = runner, worn = worn),
    )
    private val effects = RunEffects(run, camera, roofs, cat, pictures, letters, shouts)
    private var seconds = 0f
    private var trail = 0
    private var trailLeft = 0f
    private var dustLeft = 0f
    private var opens = 0f
    private var from: Offset? = null
    private var isChased = false
    private var shownFish = 0
    private var shownSecrets = 0
    private var homeFor = 0f

    override val restsFor: Duration
        get() = when {
            paused() || homeFor > run.tale.endsAt -> Duration.INFINITE
            run.phase == RunPhaseDomain.READY -> DRIFT
            else -> Duration.ZERO
        }

    override fun onFrame(seconds: Float) {
        if (paused()) return
        this.seconds += seconds
        trailLeft -= seconds
        opens = (opens - seconds / OPENS_IN).coerceAtLeast(0f)
        if (trailLeft <= 0) trail = 0
        for (news in onAdvance(seconds)) hear(news)
        if (!isChased && run.cat.x in run.level.chase) beginChase()
        if (run.phase == RunPhaseDomain.HOME) tellTale(seconds)
        leaveDust(seconds)
        cat.onFrame(seconds)
        camera.follow(run = run, seconds = seconds)
        effects.onFrame(seconds)
    }

    override fun onDown(at: Offset) {
        from = at
        onPress()
    }

    override fun onMove(at: Offset) {
        val start = from ?: return
        val moved = at - start
        if (moved.y < SWIPE || moved.y < abs(moved.x)) return
        from = null
        onSwipeDown()
    }

    override fun onUp(at: Offset) = onCancel()

    override fun onCancel() {
        from = null
        onRelease()
    }

    override fun DrawScope.draw(area: Rect) {
        val isHome = run.phase == RunPhaseDomain.ESCAPING ||
            run.phase == RunPhaseDomain.COMING_HOME || run.phase == RunPhaseDomain.HOME
        camera.lookAt(area = area, isHome = isHome)
        with(place) { draw(area = area, camera = camera, seconds = seconds) }
        with(roofs) { draw(run = run, camera = camera, area = area, seconds = seconds) }
        with(street) {
            drawSigns(camera = camera, area = area)
            drawStall(camera)
        }
        with(chaser) { draw(run = run, camera = camera, seconds = seconds) }
        with(things) { draw(camera = camera, area = area, seconds = seconds) }
        with(home) { draw(camera) }
        with(cat) { draw(camera = camera, seconds = seconds) }
        with(effects) { draw() }
        if (run.phase == RunPhaseDomain.READY) drawTitle()
        drawWipe(area)
        if (paused()) drawPaused(area)
    }

    private fun hear(news: EscapeNewsDomain) {
        if (news is EscapeNewsDomain.FishCaught) {
            trail++
            trailLeft = TRAIL_HOLDS
        }
        if (news == EscapeNewsDomain.StartedAgain) {
            opens = 1f
            isChased = false
        }
        sounds.hear(news = news, trail = trail)
        effects.show(news = news, seconds = seconds)
    }

    private fun beginChase() {
        isChased = true
        sounds.play(GameSoundDomain.ROAR)
        val lines = shouts().chases
        effects.shout(lines[(run.level.number - 1) % lines.size])
    }

    private fun leaveDust(seconds: Float) {
        dustLeft -= seconds
        val slides = run.phase == RunPhaseDomain.RUNNING && run.cat.sliding > 0
        if (!slides || dustLeft > 0) return
        dustLeft = DUST_EVERY
        effects.trail()
    }

    // Every noise of it once, in time with what is drawn.
    private fun tellTale(seconds: Float) {
        val before = homeFor
        homeFor += seconds
        val tale = run.tale
        val fish = tale.fishAt(homeFor)
        if (fish != shownFish && (homeFor * 14).toInt() != (before * 14).toInt()) {
            sounds.play(sound = GameSoundDomain.COIN, step = fish / 12, volume = PURRS)
        }
        shownFish = fish
        val secrets = tale.secretsAt(homeFor)
        if (secrets > shownSecrets && secrets <= run.secrets.size) {
            sounds.play(sound = GameSoundDomain.CHIME, step = secrets)
        }
        shownSecrets = secrets
        fun isNow(at: Float) = at in before..homeFor
        if (isNow(tale.pawAt) || isNow(tale.pawAt + FIRST_TAP)) {
            sounds.play(sound = GameSoundDomain.LAND, volume = PURRS)
        }
        if (isNow(tale.fallsAt)) effects.push(run.level.loot)
        if (isNow(tale.breaksAt)) {
            camera.jolt(points = 6f)
            sounds.play(GameSoundDomain.CRASH)
        }
    }

    private fun DrawScope.drawTitle() = with(letters) {
        val lines = listOf(
            Triple(shouts().level, 190f, 44f),
            Triple(shouts().loot.getValue(run.level.loot), 232f, 18f),
            Triple(shouts().start, 690f, 24f),
        )
        for ((text, y, size) in lines) {
            write(
                text = text,
                at = Offset(x = 195f, y = y),
                size = size,
                colour = PaleColour,
                outline = OutlineColour,
            )
        }
    }

    // A circle closes on the cat when it is caught, and opens where it goes on.
    private fun DrawScope.drawWipe(area: Rect) {
        val closed = if (run.phase == RunPhaseDomain.LOST) {
            ((run.phaseSeconds - WIPES_FROM) / WIPES_FOR).coerceIn(0f, 1f)
        } else {
            opens
        }
        if (closed == 0f) return
        val middle = camera.spot(x = run.seen.x, height = run.seen.height + EscapingCat.MIDDLE)
        val radius = (1 - closed) * (area.width + area.height) * 0.6f
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(area)
            addOval(Rect(center = middle, radius = radius))
        }
        drawPath(path = path, color = WipeColour)
    }

    private fun DrawScope.drawPaused(area: Rect) {
        drawRect(color = Color(0x990C0816), topLeft = area.topLeft, size = area.size)
        with(letters) {
            write(
                text = shouts().carryOn,
                at = Offset(x = 195f, y = 420f),
                size = 26f,
                colour = Color.White,
                outline = OutlineColour,
            )
        }
    }
}
''')
# edits to existing drawing files
def ed(f,*p,imp=(),drop=()):
    t=open(D+f).read()
    for a,b in p:
        assert a in t,(f,a[:70]); t=t.replace(a,b)
    L=t.split('\n'); I=[i for i,l in enumerate(L) if l.startswith('import ')]
    if not I:
        assert not imp; open(D+f,'w').write(t); return
    s=sorted((set(L[I[0]:I[-1]+1])|{'import '+x for x in imp})-{''}-{'import '+x for x in drop}); L[I[0]:I[-1]+1]=s
    open(D+f,'w').write('\n'.join(L))
subprocess.run(['git','checkout','-q','HEAD','--']+[ 'shared/games/catrunner/src/commonMain/'+P+x for x in ('presentation/board/PlaceDrawing.kt','presentation/theme/CatColours.kt','domain/run/EscapeRun.kt','domain/run/CatHits.kt','domain/run/EscapeState.kt','domain/level/LevelTuning.kt','domain/level/LevelBuilder.kt','domain/model/level/LevelDomain.kt','presentation/screen/ShopScreen.kt','presentation/components/UpgradeRow.kt','presentation/navigation/CatRunnerHost.kt','presentation/navigation/CatRunnerDestination.kt','domain/usecase/SaveCatUseCase.kt','data/local/LocalCatSaveDataSource.kt','domain/FeelTuning.kt')],cwd=C,check=True)
ed('presentation/board/PlaceDrawing.kt',('''     * @param x how far along the cat is.
     * @param seconds''','''     * @param seconds'''),('draw(area: Rect, x: Float, seconds: Float) {','draw(area: Rect, camera: RunCamera, seconds: Float) {\n        val x = camera.x * PIXEL'),
 ('from = x * FAR_PACE, y = FAR_TOP)','from = x * FAR_PACE, y = FAR_TOP + camera.up * FAR_SINKS)'),('drawStrip(area = area, strip = town, from = x * TOWN_PACE, y = TOWN_TOP)\n        val townEnds = TOWN_TOP +','val townTop = TOWN_TOP + camera.up * TOWN_SINKS\n        drawStrip(area = area, strip = town, from = x * TOWN_PACE, y = townTop)\n        val townEnds = townTop +'),
 ('''    private fun DrawScope.drawCloud(''','''    // Down between the houses it gets dark, so that a gap reads as a gap.
    private fun DrawScope.drawDepth(area: Rect, camera: RunCamera) {
        val top = camera.down(camera.ground)
        if (top > area.bottom) return
        drawRect(
            brush = Brush.verticalGradient(
                0f to place.deepColour.copy(alpha = 0f),
                0.35f to place.deepColour.copy(alpha = 0.6f),
                1f to place.deepColour.copy(alpha = 0.93f),
                startY = top,
                endY = top + DEPTH,
            ),
            topLeft = Offset(x = area.left, y = top),
            size = Size(width = area.width, height = area.bottom - top),
        )
    }

    private fun DrawScope.drawCloud('''),('private const val CLOUD_PACE','// How much of the way up they go down.\nprivate const val FAR_SINKS = 0.09f\nprivate const val TOWN_SINKS = 0.23f\nprivate const val DEPTH = 254f\nprivate const val CLOUD_PACE'),
 ('''height = area.bottom - townEnds),
            )
        }
''','''height = area.bottom - townEnds),
            )
        }
        drawDepth(area = area, camera = camera)
'''),imp=['androidx.compose.ui.graphics.Brush'])
t=open(D+'presentation/board/PlaceDrawing.kt').read().rstrip('\n')+'''

private val PlaceDomain.deepColour: Color
    get() = when (this) {
        PlaceDomain.ROOFTOPS -> Color(0xFF24143C)
        PlaceDomain.GARDENS -> Color(0xFF14352F)
        PlaceDomain.MARKET -> Color(0xFF0D0F2A)
        PlaceDomain.HARBOUR -> Color(0xFF0F2A3A)
        PlaceDomain.SNOW -> Color(0xFF2A2D60)
    }
'''
open(D+'presentation/board/PlaceDrawing.kt','w').write(t)
t=open(D+'presentation/theme/CatColours.kt').read()
t=t[:t.index('// Each power has')].rstrip('\n')+'\n'
for n in('ComboColour','PraiseColour','EyeColour','DangerColour'): t=re.sub(r'internal val %s .*\n'%n,'',t)
t=t.replace('import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain\n',''); open(D+'presentation/theme/CatColours.kt','w').write(t)
t=open(D+'presentation/board/RunEffects.kt').read()
for f,pk,body,imp in list(PEND):
    if f.endswith('board/RunEffects.kt'):
        i=PEND.index((f,pk,body,imp)); PEND[i]=(f,pk,body.replace('''    /** What stood on the edge''','''    /** Behind a cat that slides. */
    fun trail() = puff(across = -18f, pace = -20f)

    /** What stood on the edge'''),imp)
ed('domain/run/EscapeState.kt',('            caught = from.caught\n','            caught = from.caught\n            clean = from.clean\n'),('    var caught = false\n','    var caught = false\n    var clean = true\n'),('        caught = news == ','        clean = false\n        caught = news == '))
ed('domain/run/CatHits.kt',('            cat.powerLeft = state.gear.powerSeconds','            cat.powerLeft = when (level.power) {\n                PowerDomain.SPRINGS -> state.gear.springSeconds\n                else -> state.gear.magnetSeconds\n            }'),('state.gear.magnetReach','FeelTuning.MAGNET_REACH'),('                state.chaser.close = state.gear.closeSeconds','                state.clean = false\n                state.chaser.close = state.gear.closeSeconds'))
ed('domain/FeelTuning.kt',('    const val POWER_SECONDS = 8f\n',''),('''    // How far behind she is. Caught means bumping into something while she is close.
    const val CLOSE_SECONDS = 4.5f
''','''    // How far behind she is. Caught means bumping into something while she is close.
'''))
ed('domain/run/EscapeRun.kt',('    val lantern: Int get() = state.lantern\n','''    val lantern: Int get() = state.lantern
    val isClean: Boolean get() = state.clean

    // Where everybody is between two steps, so that nothing stutters on a fast screen.
    val seen: SeenRunDomain get() = before.towards(now(), left / FeelTuning.STEP)
    val tale: HomeTaleDomain get() = HomeTaleDomain(fish = fish, secrets = level.secrets)
'''),('    private var jumpedFrom = 0f\n','    private var jumpedFrom = 0f\n    private var before = now()\n    private var left = 0f\n'),
('    /** How far a crate has flown','''    /** The next thing that hurts. */
    fun nextDanger(): LevelThingDomain? = level.things.firstOrNull { thing ->
        thing.kind.hurts && thing.x > cat.x + NEXT_FROM && !isGone(thing)
    }

    /** How far a crate has flown'''),('    fun step() {','''    fun advance(seconds: Float) {
        left += seconds
        while (left >= FeelTuning.STEP) {
            left -= FeelTuning.STEP
            before = now()
            step()
        }
    }

    fun step() {'''),('    private fun grab() {','    private fun now() = SeenRunDomain(x = cat.x, height = cat.height, chaserX = chaser.x)\n\n    private fun grab() {'),
('        state.chaser = Chaser.behind(x)\n','        state.chaser = Chaser.behind(x)\n        before = now()\n'),('private const val GRABS_AT = 44f','private const val NEXT_FROM = 4f\nprivate const val GRABS_AT = 44f'),
imp=[PK+'domain.model.level.'+x for x in('HomeTaleDomain','SeenRunDomain')])
new('domain/model/level/SeenRunDomain.kt','''
/** Where the cat and the fishmonger are drawn. */
data class SeenRunDomain(val x: Float, val height: Float, val chaserX: Float) {
    fun towards(next: SeenRunDomain, part: Float) = SeenRunDomain(
        x = x + (next.x - x) * part,
        height = height + (next.height - height) * part,
        chaserX = chaserX + (next.chaserX - chaserX) * part,
    )
}
''')
ed('domain/level/LevelTuning.kt',('    fun tierOf(','''    // Three levels at a time.
    fun placeOf(level: Int): PlaceDomain {
        val places = PlaceDomain.entries
        return places[(level - 1) / LEVELS_TO_A_PLACE % places.size]
    }

    fun tierOf('''),('    const val LEVELS_TO_A_PLACE','    private const val LEVELS_TO_A_PLACE'),imp=[PK+'domain.model.PlaceDomain'])
t=open(D+'domain/level/LevelBuilder.kt').read()
t=t.replace('places[(number - 1) / LevelTuning.LEVELS_TO_A_PLACE % places.size]','LevelTuning.placeOf(number)'); t=re.sub(r' *(private )?val places = .*\n','',t)
t=t.replace('import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain\n',''); open(D+'domain/level/LevelBuilder.kt','w').write(t)
ed('domain/model/level/LevelDomain.kt',('    val secrets: Int get()','    // Its own roof ends there, and what lies on the edge falls.\n    val shelf: Float get() = houses.last().end - SHELF_IN\n    val secrets: Int get()'),('/**\n * One way home','private const val SHELF_IN = 12f\n\n/**\n * One way home'))
ed('data/local/LocalCatSaveDataSource.kt',('"cat-runner"','"cat-runner-levels"'),('private const val KEY','// The old roof without an end was another game.\nprivate const val KEY'))
ed('domain/usecase/SaveCatUseCase.kt',('progress.best','progress.finished'))

# ---------- view model
V='presentation/viewmodel/'
new(V+'contracts/CatRunnerState.kt','''
/**
 * @param ready false until the save has been read.
 * @param run the one on the board, which moves on by itself. It stays there under the [outcome].
 * @param part how much of the way is behind the cat.
 * @param paused it waits for a tap.
 * @param taken the power the cat has just found, for a short note about it.
 */
data class CatRunnerState(
    val ready: Boolean = false,
    val progress: CatProgressDomain = CatProgressDomain(),
    val run: EscapeRun? = null,
    val part: Float = 0f,
    val fish: Int = 0,
    val secrets: Int = 0,
    val paused: Boolean = false,
    val outcome: EscapeOutcomeDomain? = null,
    val taken: PowerDomain? = null,
)
''')
new(V+'contracts/CatRunnerHostViewModelContract.kt','''
abstract class CatRunnerHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<CatRunnerState>

    /** Plays this one next. */
    abstract fun onLevel(level: Int)

    abstract fun onStarted()

    /** Runs on for [seconds] and says what happened. Called for every frame. */
    abstract fun advance(seconds: Float): List<EscapeNewsDomain>

    abstract fun onPress()

    abstract fun onRelease()

    abstract fun onSwipeDown()

    /** The app went away in the middle of a run. */
    abstract fun onPaused()

    /** Goes home. What the cat has so far counts. */
    abstract fun onLeft()

    /** Buys the next level. */
    abstract fun onUpgrade(upgrade: UpgradeDomain)

    /** Buys them, or sends them out next. */
    abstract fun onRunner(runner: RunnerDomain)

    /** Buys it, or puts it on or takes it off. */
    abstract fun onDisguise(disguise: DisguiseDomain)
}
''',imp=['kotlinx.coroutines.flow.StateFlow'])
new(V+'CatRunnerHostViewModel.kt','''
private const val TAG = "CatRunnerHostViewModel"
private const val NOTICE_MILLIS = 2_600L

// A press goes on from the tale at home, but not the one that was still for the last roof.
private const val WATCHES_FOR = 0.8f

// The numbers need far fewer updates than the board.
private const val PUBLISH_SECONDS = 0.1f

class CatRunnerHostViewModel(
    private val getCatSaveUseCase: GetCatSaveUseCase,
    private val saveCatUseCase: SaveCatUseCase,
    private val logManager: LogManager,
) : CatRunnerHostViewModelContract() {

    private val saveMutex = Mutex()
    private var game: CatGame? = null
    private var publishedFor = 0f
    private var noticeJob: Job? = null
    private val mutableState = MutableStateFlow(CatRunnerState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            game = CatGame(getCatSaveUseCase())
            publish()
        }
    }

    override fun onLevel(level: Int) {
        logManager.debug(TAG, "📝 onLevel(level($level))")

        keep { onLevel(level) }
    }

    override fun onStarted() {
        logManager.debug(TAG, "📝 onStarted()")

        val current = game ?: return
        current.onStarted()
        noticeJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                run = current.run,
                outcome = null,
                paused = false,
                taken = null,
            )
        }
        publish()
    }

    override fun advance(seconds: Float): List<EscapeNewsDomain> {
        val current = game ?: return emptyList()
        val run = current.run ?: return emptyList()
        val news = current.advance(seconds)
        if (EscapeNewsDomain.CameHome in news) save()
        if (news.any { it is EscapeNewsDomain.PowerTaken }) tell(run.level.power)
        val isOver = run.phase == RunPhaseDomain.HOME && run.phaseSeconds > run.tale.endsAt
        if (isOver && state.value.outcome == null) showOutcome()
        publishedFor += seconds
        if (publishedFor >= PUBLISH_SECONDS) publish()
        return news
    }

    override fun onPress() {
        logManager.debug(TAG, "📝 onPress()")

        val run = game?.run ?: return
        when {
            state.value.paused -> pause(false)
            run.phase != RunPhaseDomain.HOME -> run.onPress()
            run.phaseSeconds > WATCHES_FOR -> showOutcome()
        }
    }

    override fun onRelease() {
        logManager.debug(TAG, "📝 onRelease()")

        game?.run?.onRelease()
    }

    override fun onSwipeDown() {
        logManager.debug(TAG, "📝 onSwipeDown()")

        game?.run?.onSwipeDown()
    }

    override fun onPaused() {
        logManager.debug(TAG, "📝 onPaused()")

        when (game?.run?.phase) {
            null, RunPhaseDomain.READY, RunPhaseDomain.HOME -> Unit
            else -> pause(true)
        }
    }

    override fun onLeft() {
        logManager.debug(TAG, "📝 onLeft()")

        if (game?.onLeft() == null) return
        publish()
        save()
    }

    override fun onUpgrade(upgrade: UpgradeDomain) {
        logManager.debug(TAG, "📝 onUpgrade(upgrade($upgrade))")

        keep { onUpgrade(upgrade) }
    }

    override fun onRunner(runner: RunnerDomain) {
        logManager.debug(TAG, "📝 onRunner(runner($runner))")

        keep { onRunner(runner) }
    }

    override fun onDisguise(disguise: DisguiseDomain) {
        logManager.debug(TAG, "📝 onDisguise(disguise($disguise))")

        keep { onDisguise(disguise) }
    }

    private fun keep(change: CatGame.() -> Boolean) {
        if (game?.change() != true) return
        publish()
        save()
    }

    private fun showOutcome() {
        mutableState.update { oldState ->
            oldState.copy(
                outcome = game?.outcome,
                taken = null,
            )
        }
        publish()
    }

    private fun pause(paused: Boolean) = mutableState.update { oldState ->
        oldState.copy(
            paused = paused,
        )
    }

    private fun tell(power: PowerDomain) {
        noticeJob?.cancel()
        showTaken(power)
        noticeJob = launch {
            delay(NOTICE_MILLIS)
            showTaken(null)
        }
    }

    private fun showTaken(power: PowerDomain?) = mutableState.update { oldState ->
        oldState.copy(
            taken = power,
        )
    }

    private fun publish() {
        val current = game ?: return
        val run = current.run
        publishedFor = 0f
        mutableState.update { oldState ->
            oldState.copy(
                ready = true,
                progress = current.progress,
                part = run?.let { it.cat.x / it.level.home } ?: oldState.part,
                fish = run?.fish ?: oldState.fish,
                secrets = run?.secrets?.size ?: oldState.secrets,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    val current = game ?: return@withLock
                    saveCatUseCase(current.progress)
                }
            }
        }
    }
}
''',imp='kotlinx.coroutines.Job kotlinx.coroutines.NonCancellable kotlinx.coroutines.delay kotlinx.coroutines.flow.MutableStateFlow kotlinx.coroutines.flow.asStateFlow kotlinx.coroutines.flow.update kotlinx.coroutines.launch kotlinx.coroutines.sync.Mutex kotlinx.coroutines.sync.withLock kotlinx.coroutines.withContext'.split())
# ---------- screens
Sc='presentation/screen/'; Co='presentation/components/'
new(Co+'RunBoard.kt','''
private val BoardArea = PlayArea(top = 62f, bottom = 772f)

/** The roofs, and a cat on them. */
@Composable
internal fun RunBoard(
    run: EscapeRun,
    sheet: PixelSheet,
    margins: BoardMargins,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    paused: Boolean,
    onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onSwipeDown: () -> Unit,
) {
    val placeSheet = rememberPlaceSheet(run.level.place) ?: return
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentPaused by rememberUpdatedState(paused)
    val shouts by rememberUpdatedState(runShouts(run.level.number))
    val scene = remember(run, sheet, placeSheet, letters) {
        RunScene(
            run = run,
            pictures = RunPictures(things = sheet, place = placeSheet),
            letters = letters,
            sounds = sounds,
            runner = runner,
            worn = worn,
            paused = { currentPaused },
            shouts = { shouts },
            onAdvance = onAdvance,
            onPress = onPress,
            onRelease = onRelease,
            onSwipeDown = onSwipeDown,
        )
    }
    val label = stringResource(Res.string.board)
    GameBoard(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cat_board")
            .semantics { contentDescription = label },
        scene = scene,
        playArea = BoardArea,
        margins = margins,
        touch = scene,
    )
}
''',imp=['org.jetbrains.compose.resources.stringResource','androidx.compose.ui.semantics.contentDescription'])
new(Co+'LevelPicker.kt','''
private val CardWidth = 128.dp
private val CardHeight = 96.dp
private val CardShape = RoundedCornerShape(18.dp)
private const val PICTURE_SPAN = 72f

/** Every level that is open, with what was brought home from it. */
@Composable
internal fun LevelPicker(
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onLevel: (level: Int) -> Unit,
) {
    val list = rememberLazyListState(
        initialFirstVisibleItemIndex = (progress.level - 2).coerceAtLeast(0),
    )
    LazyRow(
        modifier = Modifier.selectableGroup(),
        state = list,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        items(count = progress.open, key = { it }) { index ->
            val level = index + 1
            LevelCard(
                level = level,
                best = progress.bests[level],
                isChosen = level == progress.level,
                sheet = sheet,
                onClick = { onLevel(level) },
            )
        }
    }
}

@Composable
private fun LevelCard(
    level: Int,
    best: LevelBestDomain?,
    isChosen: Boolean,
    sheet: PixelSheet,
    onClick: () -> Unit,
) = Column(
    modifier = Modifier
        .width(CardWidth)
        .clip(CardShape)
        .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick)
        .testTag("level_$level"),
) {
    SpriteImage(
        modifier = Modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .then(
                if (isChosen) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CardShape,
                    )
                } else {
                    Modifier
                },
            ),
        span = PICTURE_SPAN,
    ) {
        val place = LevelTuning.placeOf(level)
        drawPixels(sheet = sheet, sprite = sheet[place.cardName], at = Offset.Zero, scale = 1f)
    }
    Column(Modifier.padding(horizontal = LoomSpacing.extraSmall, vertical = LoomSpacing.small)) {
        Text(
            text = stringResource(Res.string.level, level),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = if (best == null) {
                stringResource(Res.string.level_new)
            } else {
                stringResource(Res.string.level_best, best.fish, best.secrets)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
''',imp=['org.jetbrains.compose.resources.stringResource','androidx.compose.foundation.lazy.LazyRow','androidx.compose.foundation.lazy.rememberLazyListState','androidx.compose.foundation.layout.Column','androidx.compose.foundation.shape.RoundedCornerShape','androidx.compose.ui.semantics.Role','androidx.compose.foundation.selection.selectable','androidx.compose.foundation.selection.selectableGroup','androidx.compose.material3.MaterialTheme'])
new(Co+'RunResults.kt','''
/** What the cat got away with this time. */
@Composable
internal fun RunResults(
    outcome: EscapeOutcomeDomain,
    canBuy: Boolean,
    onLeave: () -> Unit,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onShop: () -> Unit,
) = GameResults(
    modifier = Modifier.testTag("cat_results"),
    title = stringResource(
        when {
            outcome.secrets == outcome.secretsOf -> Res.string.verdict_everything
            outcome.clean -> Res.string.verdict_clean
            outcome.isBest -> Res.string.verdict_record
            else -> Res.string.verdict_home
        },
    ),
    text = stringResource(outcome.loot.nameText),
    facts = listOf(
        GameFact(
            value = "+${gameNumber(outcome.paid.toDouble())}",
            label = stringResource(Res.string.fish),
        ),
        GameFact(
            value = "${outcome.secrets}/${outcome.secretsOf}",
            label = stringResource(Res.string.golden),
        ),
    ),
) {
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_next"),
        text = stringResource(Res.string.next_level, outcome.level + 1),
        onClick = onNext,
    )
    LoomTonalButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_again"),
        text = stringResource(Res.string.again),
        onClick = onAgain,
    )
    if (canBuy) {
        GameRow(
            modifier = Modifier.testTag("cat_results_shop"),
            title = stringResource(Res.string.shop),
            text = stringResource(Res.string.shop_affordable),
            marked = true,
            onClick = onShop,
        )
    }
    LoomTonalButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_home"),
        text = stringResource(Res.string.go_home),
        onClick = onLeave,
    )
}
''',imp=['org.jetbrains.compose.resources.stringResource'])
new(Co+'RoofPicture.kt','''
private val PictureArea = PlayArea(top = 0f, bottom = 190f)

// How far down the board this looks, and where along the first level.
private const val LOOKS_AT = 440f

/** The cat with something that is not its own, wherever it runs next. */
@Composable
internal fun RoofPicture(
    sheet: PixelSheet?,
    progress: CatProgressDomain,
    modifier: Modifier = Modifier,
) {
    val place = LevelTuning.placeOf(progress.level)
    val placeSheet = rememberPlaceSheet(place)
    val scene = remember(sheet, placeSheet, progress.level, progress.runner, progress.worn) {
        if (sheet == null || placeSheet == null) return@remember null
        FrontScene(
            run = EscapeRun(LevelBuilder(progress.level).build()),
            pictures = RunPictures(things = sheet, place = placeSheet),
            cat = CatDrawing(sheet = sheet, runner = progress.runner, worn = progress.worn),
        )
    }
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        if (scene != null) with(scene) { draw(area) }
    }
}

private class FrontScene(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val cat: CatDrawing,
) {
    private val camera = RunCamera()
    private val backdrop = PlaceDrawing(sheet = pictures.place, place = run.level.place)
    private val roofs = RoofDrawing(pictures)

    fun DrawScope.draw(area: Rect) = translate(top = -LOOKS_AT) {
        val shown = area.translate(translateX = 0f, translateY = LOOKS_AT)
        camera.lookAt(area = shown, isHome = false)
        with(backdrop) { draw(area = shown, camera = camera, seconds = 0f) }
        with(roofs) { draw(run = run, camera = camera, area = shown, seconds = 0f) }
        with(pictures) {
            draw(name = "fatima_0", at = camera.spot(x = -44f, height = 0f))
            draw(name = "golden", at = camera.spot(x = 108f, height = 58f))
            draw(name = "pigeon_0", at = camera.spot(x = 150f, height = 0f), flip = true)
        }
        with(cat) {
            draw(
                at = camera.spot(x = 42f, height = 34f),
                pose = CatPose.RISE,
                carries = run.level.loot,
            )
        }
    }
}
''',imp=['androidx.compose.ui.graphics.drawscope.translate'])
new(Sc+'RunScreen.kt','''
@Composable
fun RunScreen(
    viewModel: CatRunnerHostViewModelContract,
    sheet: PixelSheet?,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    // A phone that closed the app opens it here again, before anybody chose what to play.
    LaunchedEffect(state.ready) {
        if (state.ready && state.run == null) onLeave()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onPaused() }
    RunInnerScreen(
        run = state.run,
        outcome = state.outcome,
        part = state.part,
        fish = state.fish,
        secrets = state.secrets,
        runner = state.progress.runner,
        worn = state.progress.worn,
        canBuy = state.progress.canBuy,
        paused = state.paused,
        taken = state.taken,
        sheet = sheet,
        onAdvance = viewModel::advance,
        onPress = viewModel::onPress,
        onRelease = viewModel::onRelease,
        onSwipeDown = viewModel::onSwipeDown,
        onNext = viewModel::onStarted,
        onAgain = { level ->
            viewModel.onLevel(level)
            viewModel.onStarted()
        },
        onLeave = onLeave,
        onShop = onShop,
    )
}

@Composable
private fun RunInnerScreen(
    run: EscapeRun?,
    outcome: EscapeOutcomeDomain?,
    part: Float,
    fish: Int,
    secrets: Int,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    canBuy: Boolean,
    paused: Boolean,
    taken: PowerDomain?,
    sheet: PixelSheet?,
    onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onSwipeDown: () -> Unit,
    onNext: () -> Unit,
    onAgain: (level: Int) -> Unit,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    if (run == null || sheet == null) return
    Box {
        GameTable(
            board = { margins ->
                RunBoard(
                    run = run,
                    sheet = sheet,
                    margins = margins,
                    runner = runner,
                    worn = worn,
                    paused = paused,
                    onAdvance = onAdvance,
                    onPress = onPress,
                    onRelease = onRelease,
                    onSwipeDown = onSwipeDown,
                )
            },
            hud = {
                if (outcome == null) {
                    RunHud(
                        level = run.level.number,
                        part = part,
                        fish = fish,
                        secrets = secrets,
                        secretsOf = run.level.secrets,
                        taken = taken,
                        sheet = sheet,
                        onLeave = onLeave,
                    )
                }
            },
        ) {}
        if (outcome != null) {
            RunResults(
                outcome = outcome,
                canBuy = canBuy,
                onLeave = onLeave,
                onNext = onNext,
                onAgain = { onAgain(outcome.level) },
                onShop = onShop,
            )
        }
    }
}

@Composable
private fun RunHud(
    level: Int,
    part: Float,
    fish: Int,
    secrets: Int,
    secretsOf: Int,
    taken: PowerDomain?,
    sheet: PixelSheet,
    onLeave: () -> Unit,
) = Column(
    verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    GameHud(
        title = stringResource(Res.string.level, level),
        detail = stringResource(Res.string.golden_of, secrets, secretsOf),
        part = part.coerceIn(0f, 1f),
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
        extra = { FishCount(fish = fish, sheet = sheet) },
    )
    taken?.let { power -> GameNote(stringResource(power.effectText)) }
}

@Composable
private fun FishCount(fish: Int, sheet: PixelSheet) {
    val spoken = pluralStringResource(Res.plurals.fish_count, fish, fish)
    FloatingSurface(
        Modifier
            .height(FloatingControlSize)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(22.dp), span = 12f) { middle ->
                drawPixels(sheet = sheet, sprite = sheet["fish_0"], at = middle, scale = 1f)
            }
            Text(
                text = fish.toString(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}
''',imp=['org.jetbrains.compose.resources.stringResource','org.jetbrains.compose.resources.pluralStringResource','androidx.compose.ui.semantics.contentDescription','androidx.compose.foundation.layout.Row','androidx.compose.foundation.layout.Column','androidx.compose.material3.MaterialTheme','androidx.lifecycle.Lifecycle','androidx.lifecycle.compose.LifecycleEventEffect'])
new(Sc+'CatFrontScreen.kt','''
@Composable
fun CatFrontScreen(
    viewModel: CatRunnerHostViewModelContract,
    sheet: PixelSheet?,
    onBack: () -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    if (!state.ready) return
    CatFrontInnerScreen(
        progress = state.progress,
        sheet = sheet,
        onBack = onBack,
        onLevel = viewModel::onLevel,
        onRun = {
            viewModel.onStarted()
            onRun()
        },
        onShop = onShop,
    )
}

@Composable
private fun CatFrontInnerScreen(
    progress: CatProgressDomain,
    sheet: PixelSheet?,
    onBack: () -> Unit,
    onLevel: (level: Int) -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
) {
    if (sheet == null) return
    GamePage(
        modifier = Modifier.testTag("cat_front"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.front_text),
        onBack = onBack,
        actions = { Purse(progress.fish) },
        picture = { modifier ->
            RoofPicture(modifier = modifier, sheet = sheet, progress = progress)
        },
        buttons = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("cat_run"),
                text = stringResource(Res.string.play_level, progress.level),
                onClick = onRun,
            )
        },
    ) {
        LevelPicker(progress = progress, sheet = sheet, onLevel = onLevel)
        GameRow(
            modifier = Modifier.testTag("cat_shop"),
            title = stringResource(Res.string.shop),
            text = stringResource(
                if (progress.canBuy) Res.string.shop_affordable else Res.string.shop_row,
            ),
            marked = progress.canBuy,
            onClick = onShop,
        ) { modifier ->
            SpriteImage(modifier = modifier, span = 34f) { middle ->
                drawPixels(
                    sheet = sheet,
                    sprite = sheet[PowerDomain.MAGNET.spriteName],
                    at = middle,
                    scale = 1f,
                )
            }
        }
    }
}

@Composable
internal fun Purse(fish: Int) = Text(
    modifier = Modifier.padding(end = LoomSpacing.content),
    text = pluralStringResource(Res.plurals.fish_count, fish, fish),
    style = MaterialTheme.typography.titleSmall,
)
''',imp=['org.jetbrains.compose.resources.stringResource','org.jetbrains.compose.resources.pluralStringResource','androidx.compose.material3.MaterialTheme'])
t=open(D+Co+'UpgradeRow.kt').read()
a=t.index('@Composable\nprivate fun UpgradePicture('); b=t.index('@Composable\nprivate fun Levels('); c=t.index('@Composable\nprivate fun UpgradeDomain.effect(')
t=t[:a]+'''@Composable
private fun UpgradePicture(modifier: Modifier, upgrade: UpgradeDomain, sheet: PixelSheet) =
    SpriteImage(modifier = modifier, span = PICTURE_SPAN) { middle ->
        val sprite = sheet[upgrade.spriteName]
        val centre = Offset(
            x = sprite.anchor.x - sprite.size.width / 2f,
            y = sprite.anchor.y - sprite.size.height / 2f,
        )
        drawPixels(sheet = sheet, sprite = sprite, at = middle + centre, scale = 1f)
    }

'''+t[b:c]+'''@Composable
private fun UpgradeDomain.effect(level: Int, isLast: Boolean): String {
    val now = number(at(level))
    val next = number(at(level + 1))
    return when (this) {
        UpgradeDomain.MAGNET, UpgradeDomain.SPRINGS -> if (isLast) {
            stringResource(Res.string.lasts_most, now)
        } else {
            stringResource(Res.string.lasts_now, now, next)
        }
        UpgradeDomain.HEAD_START -> if (isLast) {
            stringResource(Res.string.close_most, now)
        } else {
            stringResource(Res.string.close_now, now, next)
        }
        UpgradeDomain.POCKETS -> if (isLast) {
            stringResource(Res.string.pockets_most, now)
        } else {
            stringResource(Res.string.pockets_now, now, next)
        }
        UpgradeDomain.BUBBLE -> stringResource(Res.string.bubble_effect)
    }
}

@Composable
private fun number(value: Float): String {
    val tenths = (value * TENTHS).roundToInt()
    if (tenths % TENTHS == 0) return (tenths / TENTHS).toString()
    return oneDecimal(tenths / TENTHS.toDouble())
}

private val UpgradeDomain.spriteName: String
    get() = when (this) {
        UpgradeDomain.MAGNET -> PowerDomain.MAGNET.spriteName
        UpgradeDomain.SPRINGS -> PowerDomain.SPRINGS.spriteName
        UpgradeDomain.HEAD_START -> "warn"
        UpgradeDomain.POCKETS -> "fish_0"
        UpgradeDomain.BUBBLE -> PowerDomain.SHIELD.spriteName
    }
'''
t=t.replace('POWER_SPAN','PICTURE_SPAN').replace('UpgradePicture(modifier, upgrade, progress, sheet)','UpgradePicture(modifier, upgrade, sheet)')
body=re.sub(r'^package .*\n|^import .*\n','',t,flags=re.M)
PEND.append((D+Co+'UpgradeRow.kt',PK+'presentation.components',body,set(re.findall(r'^import (.*)$',t,re.M))-{x for x in re.findall(r'^import (.*)$',t,re.M) if '.generated.' in x or 'PowerTuning' in x or x.endswith(('.CatDrawing','.CatPose','runtime.remember'))}))
ed('presentation/navigation/CatRunnerDestination.kt',('\n    @Stable @Serializable data object Charges : CatRunnerDestination\n',''))
t=open(D+'presentation/navigation/CatRunnerHost.kt').read()
t=t.replace('        subclass(CatRunnerDestination.Charges::class)\n','').replace('                    onCharges = { navigator.navigateTo(CatRunnerDestination.Charges) },\n','')
t=re.sub(r'\n                is CatRunnerDestination\.Charges -> [\s\S]*?\n                \)\n','\n',t); t=re.sub(r'import .*ChargeSheetScreen\n','',t); t=re.sub(r'\n\n(            \})',r'\n\1',t)
open(D+'presentation/navigation/CatRunnerHost.kt','w').write(t)
# ---------- text
old=open(D+'presentation/text/CatText.kt').read()
if 'mission_' in old: open('/tmp/claude-0/CatText.old','w').write(old)
old=open('/tmp/claude-0/CatText.old').read()
def val(name): 
    m=re.search(r'internal val %s: StringResource\n    get\(\) = when \(this\) \{\n[\s\S]*?\n    \}\n'%name,old); return m.group(0)
LOOT='VASE GERANIUM GNOME TROPHY URN CAKE PUMPKIN CRYSTAL_BALL CARTRIDGES ROBOT POPCORN'.split()
new('presentation/text/CatText.kt','\n'.join([val('DisguiseDomain.nameText'),val('DisguiseDomain.descriptionText'),'''// What a power does, said when the cat finds one.
internal val PowerDomain.effectText: StringResource
    get() = when (this) {
        PowerDomain.MAGNET -> Res.string.power_magnet
        PowerDomain.SHIELD -> Res.string.power_shield
        PowerDomain.SPRINGS -> Res.string.power_springs
    }
''','''internal val UpgradeDomain.nameText: StringResource
    get() = when (this) {
        UpgradeDomain.MAGNET -> Res.string.upgrade_magnet
        UpgradeDomain.SPRINGS -> Res.string.upgrade_springs
        UpgradeDomain.HEAD_START -> Res.string.upgrade_head_start
        UpgradeDomain.POCKETS -> Res.string.upgrade_pockets
        UpgradeDomain.BUBBLE -> Res.string.upgrade_bubble
    }
''',val('RunnerDomain.nameText'),val('RunnerDomain.descriptionText'),'''internal val LootDomain.nameText: StringResource
    get() = when (this) {
'''+''.join(f'        LootDomain.{l} -> Res.string.loot_{l.lower()}\n' for l in LOOT)+'    }\n']),imp=['org.jetbrains.compose.resources.StringResource'])
new('presentation/text/RunShoutsText.kt','''
@Composable
internal fun runShouts(level: Int): RunShouts = RunShouts(
    lessons = mapOf(
        LessonDomain.TAP to stringResource(Res.string.lesson_tap),
        LessonDomain.HOLD to stringResource(Res.string.lesson_hold),
        LessonDomain.SLIDE to stringResource(Res.string.lesson_slide),
        LessonDomain.DASH to stringResource(Res.string.lesson_dash),
        LessonDomain.SLAM to stringResource(Res.string.lesson_slam),
    ),
    loot = LootDomain.entries.associateWith { stringResource(it.nameText) },
    chases = stringArrayResource(Res.array.chase_lines),
    level = stringResource(Res.string.level, level),
    secret = stringResource(Res.string.secret),
    start = stringResource(Res.string.tap_to_start),
    carryOn = stringResource(Res.string.carry_on),
)
''',imp=['org.jetbrains.compose.resources.stringResource','org.jetbrains.compose.resources.stringArrayResource'])
# ---------- tests
new('domain/CatGameTest.kt','''
class CatGameTest {
    @Test
    fun aFinishedLevelOpensTheNextAndPays() {
        val game = CatGame(CatProgressDomain())
        game.onStarted()
        game.playToTheEnd()

        val outcome = checkNotNull(game.outcome)
        assertEquals(2, game.progress.open)
        assertEquals(2, game.progress.level)
        assertEquals(outcome.paid, game.progress.fish)
        assertEquals(1, game.progress.finished)
    }

    @Test
    fun leavingKeepsTheFishAndPaysOnlyOnce() {
        val game = CatGame(CatProgressDomain())
        game.onStarted()
        game.playToTheEnd()
        val fish = game.progress.fish

        assertEquals(fish, game.onLeft()?.fish)
        assertNull(game.onLeft())
    }

    @Test
    fun onlyAnOpenLevelIsPicked() {
        val game = CatGame(CatProgressDomain(open = 3))

        assertTrue(game.onLevel(3))
        assertFalse(game.onLevel(4))
        assertEquals(3, game.progress.level)
    }

    @Test
    fun nothingIsSoldForTooFewFish() {
        val game = CatGame(CatProgressDomain(fish = 160))

        assertFalse(game.onRunner(RunnerDomain.GRANNY))
        assertTrue(game.onUpgrade(UpgradeDomain.MAGNET))
        assertFalse(game.onUpgrade(UpgradeDomain.MAGNET))
        assertEquals(10, game.progress.fish)
        assertTrue(game.progress.gear.magnetSeconds > EscapeGear().magnetSeconds)
    }

    @Test
    fun whatIsBoughtIsNotPaidForAgain() {
        val game = CatGame(CatProgressDomain(fish = 130))

        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertNull(game.progress.worn)
        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertEquals(DisguiseDomain.BOW, game.progress.worn)
        assertEquals(10, game.progress.fish)
    }

    @Test
    fun everythingIsSaved() {
        val progress = CatProgressDomain(
            fish = 12,
            open = 5,
            level = 3,
            bests = mapOf(2 to LevelBestDomain(fish = 90, secrets = 1)),
            disguises = setOf(DisguiseDomain.COSY),
            worn = DisguiseDomain.COSY,
            upgrades = mapOf(UpgradeDomain.POCKETS to 2),
            runners = setOf(RunnerDomain.BLACK_CAT, RunnerDomain.BARON),
            runner = RunnerDomain.BARON,
        )

        assertEquals(progress, progress.toSaved().toDomain())
    }

    // Whoever plays it does not matter here, so nobody hurts this cat.
    private fun CatGame.playToTheEnd() {
        val run = checkNotNull(run)
        run.onPress()
        val end = run.level.lastAwning
        while (run.phase != RunPhaseDomain.HOME) {
            if (run.phase == RunPhaseDomain.RUNNING && run.cat.x < end.x) {
                run.cat.x = end.x + 10
                run.cat.height = end.height + 10
                run.cat.onFeet = false
                run.cat.climbs = null
            }
            advance(FeelTuning.STEP)
        }
    }
}
''',root='commonTest',imp=['kotlin.test.assertNull','kotlin.test.assertFalse'])
f=B+'commonTest/'+P+'presentation/CatRunnerHostViewModelTest.kt'
subprocess.run(['git','checkout','-q','HEAD','--',f],cwd=C)
t=open(f).read()
a=t.index('    @Test\n    fun aRunThatIsLeftCounts'); b=t.index('    private fun playing(')
t=t[:a]+'''    @Test
    fun aLevelThatIsLeftIsPlayedAgain() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.onPress()
        repeat(times = 30) { viewModel.advance(0.05f) }
        viewModel.onLeft()
        runCurrent()

        assertEquals(1, assertNotNull(saved).open)
    }

    @Test
    fun goingHomeWithoutARunSavesNothing() = playing { viewModel ->
        viewModel.onLeft()
        runCurrent()

        assertNull(saved)
    }

    @Test
    fun nothingMovesUntilTheFirstPress() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.advance(5f)
        assertEquals(RunPhaseDomain.READY, viewModel.state.value.run?.phase)

        viewModel.onPress()
        viewModel.advance(1f)
        assertEquals(RunPhaseDomain.RUNNING, viewModel.state.value.run?.phase)
    }

    @Test
    fun aTapGoesOnAfterThePhoneWasAway() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.onPaused()
        assertFalse(viewModel.state.value.paused)

        viewModel.onPress()
        viewModel.advance(1f)
        viewModel.onPaused()
        assertTrue(viewModel.state.value.paused)
        viewModel.onPress()
        assertFalse(viewModel.state.value.paused)
    }

    @Test
    fun onlyAnOpenLevelIsPicked() {
        saved = CatProgressDomain(open = 2)
        playing { viewModel ->
            viewModel.onLevel(3)
            assertEquals(1, viewModel.state.value.progress.level)
            viewModel.onLevel(2)
            assertEquals(2, viewModel.state.value.progress.level)
        }
    }

'''+t[b:]
t=t.replace('import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain\n','import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain\n').replace('import kotlin.test.assertNotNull\n','import kotlin.test.assertFalse\nimport kotlin.test.assertNotNull\n')
open(f,'w').write(t)
# strings
EN={}
def strings(v,change,drop):
    f=B+f'commonMain/composeResources/{v}/strings.xml'
    subprocess.run(['git','checkout','-q','HEAD','--',f],cwd=C)
    t=open(f).read()
    for d in drop:
        t=re.sub(r'    <(string|plurals|string-array) name="%s">[\s\S]*?</\1>\n'%d,'',t)
    for k,x in change.items():
        l=f'    <string name="{k}">{x}</string>\n'
        t,n=re.subn(r'    <string name="%s">.*</string>\n'%k,lambda m:l,t)
        if not n: t=t.replace('</resources>',l+'</resources>')
    open(f,'w').write(t)
drop='''where place_opens run charges charges_text charges_count charge_unknown not_yet furthest metres_short points_short mission_\\w+ note_first note_done vases geraniums gnomes trophies grandads cakes pumpkins crystal_balls cartridges robots popcorns metres points close_shaves evidence evidence_none verdict_\\d pigeon close_shave in_a_row your_best fell_\\d bumped_\\d district_\\w+ signs_\\w+ head_start_\\w+ upgrade_dash upgrade_shield power_dash shout_\\w+ shield_burst chased jump_the_crates escape_pays clean_escape escapes hint_\\w+ escape_lines'''.split()
strings('values',{'card_description':'It was the cat. It is always the cat.','front_text':'Steal something. Get it home. Push it off a shelf.','board':'A cat running over the roofs. Tap to jump, hold to jump higher, swipe down to slam','play_level':'Play level %1$d','level':'Level %1$d','level_new':'Not yet','level_best':'%1$d fish, %2$d golden','golden':'Golden fish','golden_of':'Golden fish %1$d of %2$d','next_level':'Level %1$d','again':'Once more','verdict_everything':'Every last golden fish','verdict_clean':'Not a scratch','verdict_record':'More than last time','verdict_home':'Got away with it','lesson_tap':'Tap','lesson_hold':'Hold','lesson_slide':'Swipe down','lesson_dash':'Tap, tap','lesson_slam':'Slam','secret':'Golden!','tap_to_start':'Tap to start','close_now':'Fátima stays close for %1$s s. Next: %2$s s','close_most':'Fátima stays close for %1$s s','pockets_now':'%1$s% more fish. Next: %2$s%','pockets_most':'%1$s% more fish','bubble_effect':'Every level starts in one','upgrade_head_start':'Stolen boots','upgrade_pockets':'Deep pockets','upgrade_bubble':'Bubble','power_magnet':'Magnet. Fish come to you','power_shield':'Bubble. One mistake is free','power_springs':'Springs. Dash twice','shop_row':'Upgrades, other cats and disguises',
 'disguise_bow_text':'For court','disguise_thimble_text':'Not approved by anybody','disguise_witch_text':'The witch wants it back','disguise_cosy_text':'Warm ears, cold heart','disguise_glasses_text':'Sees the world in sixteen colours','disguise_nightcap_text':'The Duke is missing one','disguise_detective_text':'Investigating himself','disguise_space_text':'Nobody hears the vases','disguise_crown_text':'Self appointed. Nobody dared vote',
 'runner_marmalade_text':'Went straight. Mostly','runner_granny_text':'Three husbands, no witnesses','runner_sausage_text':'Woof. Meow','runner_baron_text':'Has people for this','runner_grandad_text':'Came with the urn'},drop)
strings('values-pt',{'card_description':'Foi o gato. É sempre o gato.','front_text':'Rouba uma coisa. Leva-a para casa. Empurra-a da prateleira.','board':'Um gato a correr pelos telhados. Toca para saltar, mantém para saltar mais alto, desliza para baixo para cair a pique','play_level':'Jogar nível %1$d','level':'Nível %1$d','level_new':'Ainda não','level_best':'%1$d peixes, %2$d dourados','golden':'Peixes dourados','golden_of':'Peixes dourados: %1$d de %2$d','next_level':'Nível %1$d','again':'Mais uma vez','verdict_everything':'Todos os peixes dourados','verdict_clean':'Nem um arranhão','verdict_record':'Mais do que da última vez','verdict_home':'Safou-se','lesson_tap':'Toca','lesson_hold':'Mantém','lesson_slide':'Desliza','lesson_dash':'Toca, toca','lesson_slam':'A pique','secret':'Dourado!','tap_to_start':'Toca para começar','close_now':'A Fátima fica perto durante %1$s s. A seguir: %2$s s','close_most':'A Fátima fica perto durante %1$s s','pockets_now':'Mais %1$s% de peixe. A seguir: %2$s%','pockets_most':'Mais %1$s% de peixe','bubble_effect':'Todos os níveis começam dentro de uma','upgrade_head_start':'Botas roubadas','upgrade_pockets':'Bolsos fundos','upgrade_bubble':'Bolha','power_magnet':'Íman. O peixe vem ter contigo','power_shield':'Bolha. Um erro não conta','power_springs':'Molas. Arranca duas vezes','shop_row':'Melhorias, outros gatos e disfarces',
 'disguise_bow_text':'Para o tribunal','disguise_thimble_text':'Não aprovado por ninguém','disguise_witch_text':'A bruxa quere-o de volta','disguise_cosy_text':'Orelhas quentes, coração frio','disguise_glasses_text':'Vê o mundo em dezasseis cores','disguise_nightcap_text':'Falta um ao Duque','disguise_detective_text':'Investiga-se a si próprio','disguise_space_text':'Ninguém ouve as jarras','disguise_crown_text':'Nomeou-se a si próprio. Ninguém ousou votar',
 'runner_marmalade_text':'Endireitou-se. Quase','runner_granny_text':'Três maridos, zero testemunhas','runner_sausage_text':'Ão. Miau','runner_baron_text':'Tem gente para isto','runner_grandad_text':'Veio com a urna'},drop)
done2()
