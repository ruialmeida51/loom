package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishClaimDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

private const val USER = DemoHouseholdStore.USER
private const val ALEX = DemoHouseholdStore.ALEX
private const val SAM = DemoHouseholdStore.SAM

internal fun demoHouseNotes(): List<HouseNoteDomain> =
    listOf(
        HouseNoteDomain(
            id = newId(),
            kind = HouseNoteKindDomain.WIFI,
            title = "NestHome",
            value = "plants-need-water-22",
            version = 1,
        ),
        HouseNoteDomain(
            id = newId(),
            kind = HouseNoteKindDomain.CONTACT,
            title = demoText("Plumber", "Canalizador"),
            body = "Sr. António",
            value = "912 000 000",
            version = 1,
        ),
        HouseNoteDomain(
            id = newId(),
            kind = HouseNoteKindDomain.KEY,
            title = demoText("Spare key", "Chave suplente"),
            body = demoText("With Marta, second floor", "Com a Marta, segundo andar"),
            version = 1,
        ),
        HouseNoteDomain(
            id = newId(),
            kind = HouseNoteKindDomain.BINS,
            title = demoText("Bins", "Lixo"),
            body = demoText(
                "Glass on Tuesdays, paper on Fridays",
                "Vidro à terça, papel à sexta",
            ),
            version = 1,
        ),
    )

internal fun demoHouseActivity(context: HouseholdContextDomain): List<HouseActivityDomain> {
    val now = Clock.System.now()
    return listOf(
        HouseActivityDomain(
            kind = HouseActivityKindDomain.EXPENSE,
            actorId = SAM,
            targetId = null,
            subject = demoText("Friday night dinner", "Jantar de sexta-feira"),
            amount = MoneyDomain(minorUnits = 54_00, currency = context.currency),
            count = 1,
            happenedAt = now - 1.hours,
        ),
        HouseActivityDomain(
            kind = HouseActivityKindDomain.SHOPPING,
            actorId = ALEX,
            targetId = null,
            subject = demoText("Olive oil", "Azeite"),
            amount = null,
            count = 1,
            happenedAt = now - 26.hours,
        ),
        HouseActivityDomain(
            kind = HouseActivityKindDomain.CHORE,
            actorId = USER,
            targetId = null,
            subject = demoText("Clean the bathroom", "Limpar a casa de banho"),
            amount = null,
            count = 1,
            happenedAt = now - 50.hours,
        ),
        HouseActivityDomain(
            kind = HouseActivityKindDomain.SAVINGS,
            actorId = ALEX,
            targetId = null,
            subject = demoText("Japan trip", "Viagem ao Japão"),
            amount = MoneyDomain(minorUnits = 180_00, currency = context.currency),
            count = 1,
            happenedAt = now - 75.hours,
        ),
    )
}

internal fun demoSavingsGoals(today: LocalDate): List<SavingsGoalDomain> {
    val japan = newId()
    val sofa = newId()
    val rainyDay = newId()
    val coffee = newId()
    fun entry(goal: String, who: String, minor: Long, daysAgo: Int, note: String = "") =
        SavingsEntryDomain(
            id = newId(),
            goalId = goal,
            memberId = who,
            amountMinor = minor,
            note = note,
            happenedOn = today.minus(daysAgo, DateTimeUnit.DAY),
        )
    return listOf(
        SavingsGoalDomain(
            id = japan,
            name = demoText("Japan trip", "Viagem ao Japão"),
            icon = SavingsIconDomain.TRIP,
            targetMinor = 4_000_00,
            targetMonth = LocalDate(year = today.year, month = today.month, day = 1)
                .plus(10, DateTimeUnit.MONTH),
            remindMonthly = true,
            entries = listOf(
                entry(goal = japan, who = ALEX, minor = 180_00, daysAgo = 3),
                entry(
                    goal = japan,
                    who = USER,
                    minor = 200_00,
                    daysAgo = 25,
                    note = demoText("birthday money", "dinheiro dos anos"),
                ),
                entry(goal = japan, who = USER, minor = -50_00, daysAgo = 81),
                entry(goal = japan, who = ALEX, minor = 360_00, daysAgo = 100),
                entry(goal = japan, who = USER, minor = 550_00, daysAgo = 120),
            ),
            version = 1,
        ),
        SavingsGoalDomain(
            id = sofa,
            name = demoText("New sofa", "Sofá novo"),
            icon = SavingsIconDomain.HOME,
            targetMinor = 900_00,
            entries = listOf(entry(goal = sofa, who = SAM, minor = 610_00, daysAgo = 20)),
            version = 1,
        ),
        SavingsGoalDomain(
            id = rainyDay,
            name = demoText("Rainy day", "Imprevistos"),
            icon = SavingsIconDomain.REPAIR,
            entries = listOf(entry(goal = rainyDay, who = ALEX, minor = 320_00, daysAgo = 40)),
            version = 1,
        ),
        SavingsGoalDomain(
            id = coffee,
            name = demoText("Coffee machine", "Máquina de café"),
            icon = SavingsIconDomain.SHOPPING,
            targetMinor = 249_00,
            entries = listOf(entry(goal = coffee, who = USER, minor = 249_00, daysAgo = 95)),
            version = 1,
        ),
    )
}

internal fun demoDinnerBook(today: LocalDate): DinnerBookDomain {
    fun cooked(daysFromToday: Int, key: String, name: String, cook: String) =
        DinnerDayDomain(
            day = today.plus(daysFromToday, DateTimeUnit.DAY),
            kind = DinnerKindDomain.MEAL,
            starterKey = key,
            title = name,
            cookId = cook,
        )
    val bras = "Bacalhau à Brás"
    val curry = demoText("Chickpea curry", "Caril de grão")
    val pasta = demoText("Spaghetti bolognese", "Esparguete à bolonhesa")
    return DinnerBookDomain(
        meals = listOf(
            MealDomain(
                id = newId(),
                starterKey = "bacalhau_bras",
                name = bras,
                minutes = 40,
                ingredients = listOf(
                    IngredientDomain(
                        name = demoText("Shredded salt cod", "Bacalhau desfiado"),
                        amount = "400 g",
                    ),
                    IngredientDomain(
                        name = demoText("Potato sticks", "Batata palha"),
                        amount = "200 g",
                    ),
                    IngredientDomain(
                        name = demoText("Free-range eggs", "Ovos do campo"),
                        amount = "6",
                    ),
                    IngredientDomain(name = demoText("Onions", "Cebolas"), amount = "2"),
                ),
                notes = demoText(
                    "Alex likes it creamy, so turn the heat off early.",
                    "O Alex gosta cremoso, por isso desliga o lume cedo.",
                ),
                lovedBy = setOf(ALEX),
                version = 1,
            ),
        ),
        days = listOf(
            cooked(daysFromToday = -64, key = "caril_grao", name = curry, cook = USER),
            cooked(daysFromToday = -43, key = "bacalhau_bras", name = bras, cook = SAM),
            cooked(daysFromToday = -36, key = "caril_grao", name = curry, cook = ALEX),
            cooked(daysFromToday = -22, key = "bacalhau_bras", name = bras, cook = SAM),
            cooked(daysFromToday = -1, key = "bolonhesa", name = pasta, cook = SAM),
            cooked(daysFromToday = 0, key = "bacalhau_bras", name = bras, cook = ALEX),
            cooked(daysFromToday = 1, key = "caril_grao", name = curry, cook = USER),
            DinnerDayDomain(
                day = today.plus(3, DateTimeUnit.DAY),
                kind = DinnerKindDomain.LEFTOVERS,
                title = demoText("Lunch leftovers", "Restos do almoço"),
            ),
            DinnerDayDomain(
                day = today.plus(4, DateTimeUnit.DAY),
                kind = DinnerKindDomain.AWAY,
                title = demoText("Porto weekend", "Fim de semana no Porto"),
            ),
        ),
    )
}

internal fun demoWishlists(today: LocalDate): WishlistsDomain {
    val alexDay = today.plus(24, DateTimeUnit.DAY)
    fun wish(
        owner: String,
        title: String,
        detail: String = "",
        price: Long? = null,
        link: String = "",
        daysOld: Int = 30,
        claims: List<WishClaimDomain> = emptyList(),
    ) =
        WishDomain(
            id = newId(),
            ownerId = owner,
            title = title,
            detail = detail,
            link = link,
            priceMinor = price,
            createdOn = today.minus(daysOld, DateTimeUnit.DAY),
            claims = claims,
            version = 1,
        )
    fun idea(forUser: String, title: String, detail: String = "", givenOn: LocalDate? = null) =
        GiftIdeaDomain(
            id = newId(),
            authorId = USER,
            forUserId = forUser,
            title = title,
            detail = detail,
            givenOn = givenOn,
            version = 1,
        )
    return WishlistsDomain(
        profiles = listOf(
            WishlistProfileDomain(userId = USER, birthday = BirthdayDomain(month = 8, day = 9)),
            WishlistProfileDomain(
                userId = ALEX,
                birthday = BirthdayDomain(month = alexDay.month.number, day = alexDay.day),
            ),
            WishlistProfileDomain(userId = SAM, birthday = BirthdayDomain(month = 5, day = 21)),
        ),
        wishes = listOf(
            wish(
                owner = ALEX,
                title = demoText("Pottery class", "Aula de cerâmica"),
                price = 60_00,
                daysOld = 2,
            ),
            wish(
                owner = ALEX,
                title = demoText("Wool blanket, green", "Manta de lã verde"),
                price = 45_00,
                link = "https://example.com/blanket",
                claims = listOf(WishClaimDomain(userId = USER, amountMinor = null)),
            ),
            wish(
                owner = ALEX,
                title = demoText("Hiking boots", "Botas de caminhada"),
                detail = demoText("Size 41", "Tamanho 41"),
                price = 130_00,
                claims = listOf(
                    WishClaimDomain(userId = USER, amountMinor = 50_00),
                    WishClaimDomain(userId = SAM, amountMinor = 40_00, buyer = true),
                ),
            ),
            wish(
                owner = ALEX,
                title = demoText("Cookbook", "Livro de receitas"),
                price = 20_00,
                claims = listOf(WishClaimDomain(userId = SAM, amountMinor = null)),
            ),
            wish(
                owner = ALEX,
                title = demoText("Bathroom fern", "Feto para a casa de banho"),
                detail = demoText("Any size", "Qualquer tamanho"),
                daysOld = 4,
            ),
            wish(owner = SAM, title = demoText("Running socks", "Meias de corrida")),
            wish(owner = SAM, title = demoText("Board game", "Jogo de tabuleiro")),
            wish(owner = SAM, title = demoText("Tea sampler", "Seleção de chás")),
            wish(
                owner = USER,
                title = demoText("Cast iron pan", "Frigideira de ferro"),
                price = 40_00,
                link = "https://example.com/pan",
            ),
            wish(
                owner = USER,
                title = demoText("Museum pass", "Passe dos museus"),
                detail = demoText("For a year", "Para um ano"),
                price = 36_00,
            ),
            wish(
                owner = USER,
                title = demoText("Good umbrella", "Um bom guarda-chuva"),
                detail = demoText("Dark green, please", "Verde-escuro, por favor"),
                // Hidden from the signed-in person, like the server does.
                claims = listOf(WishClaimDomain(userId = ALEX, amountMinor = null)),
            ),
            wish(
                owner = USER,
                title = demoText("Surprise me", "Surpreendam-me"),
                detail = demoText("Something for the balcony", "Algo para a varanda"),
            ),
        ),
        ideas = listOf(
            idea(
                forUser = ALEX,
                title = demoText("Film camera", "Câmara de rolo"),
                detail = demoText("Mentioned it in Sintra", "Falou nisso em Sintra"),
            ),
            idea(
                forUser = ALEX,
                title = demoText("Cooking class, ramen", "Aula de ramen"),
                detail = demoText("About €55", "Cerca de 55 €"),
            ),
            idea(
                forUser = ALEX,
                title = demoText("Frame the Porto photo", "Emoldurar a foto do Porto"),
                detail = demoText("Free, needs a frame", "Grátis, falta a moldura"),
            ),
            idea(
                forUser = ALEX,
                title = demoText("Headlamp", "Lanterna de cabeça"),
                givenOn = today.minus(341, DateTimeUnit.DAY),
            ),
            idea(
                forUser = ALEX,
                title = demoText("Slippers", "Pantufas"),
                givenOn = today.minus(363, DateTimeUnit.DAY),
            ),
            idea(
                forUser = SAM,
                title = demoText("Better headphones", "Auscultadores melhores"),
            ),
        ),
    )
}
