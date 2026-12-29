package com.eyther.lumbridge.features.receipts.domain.model

/**
 * The same thing under its Portuguese, English and till-printed names. A list written in English
 * then finds a receipt in Portuguese, and "Dish soap" finds "DETERG LOICA".
 */
internal object GroceryWordsDomain {
    // One thing per line. The first name stands for all of them. A plural only needs a name of its
    // own where singular() gets it wrong.
    private val Things = """
        abacate|avocado
        abacaxi|ananas|pineapple
        abobora|pumpkin|squash
        aboborinha|curgete|courgette|zucchini|curg
        acucar|sugar
        agua|water
        aipo|celery
        alface|lettuce
        alho|garlic
        alho frances|leek
        almondega|meatball
        amaciador|amaciador roupa|fabric softener|softener
        ameixa|plum
        amendoa|almond
        amendoim|peanut
        areia gato|cat litter|litter
        arroz|rice
        atum|tuna
        aveia|oat|flocos aveia
        azeite|olive oil|aze virgem|azeite virgem
        azeitona|olive
        bacalhau|cod|bacal
        bacon
        banana
        batata|potato|potatoes|bat branca|bat vermelha
        batata doce|sweet potato|sweet potatoes|bat doce
        batata frita|crisps|chips|bat frita|batata pala
        beringela|aubergine|eggplant
        beterraba|beetroot|beet
        bolacha|biscuit|cookie|cookies|bol maria|bol
        bolo|cake
        brocolo|broccoli|broc
        cafe|coffee
        camarao|shrimp|prawn|camar
        canela|cinnamon
        carne|meat
        carne picada|mince|minced meat|ground beef|beef mince|carne pic|pic novilho
        cebola|onion
        cenoura|carrot|cen
        cereal
        cereja|cherry
        cerveja|beer|cerv
        cha|tea
        champo|shampoo|champu|shamp
        chocolate|choc
        cogumelo|mushroom|cog
        compota|jam
        couve|cabbage
        couve flor|cauliflower
        detergente loica|dish soap|washing up liquid|deterg loica|det loica|detergente louca
        detergente roupa|laundry detergent|washing powder|deterg roupa|det roupa|laundry
        ervilha|pea
        escova dentes|toothbrush|toothbrushes
        esparguete|spaghetti|esparg
        espinafre|spinach|espin
        esponja|sponge
        farinha|flour|far trigo|farinha trigo
        feijao|bean|feij
        fiambre|ham|fiamb
        frango|chicken|frg|peito frango|chicken breast
        gelado|ice cream
        gengibre|ginger
        grao|chickpea|grao bico
        guardanapo|napkin|guard
        hamburguer|burger|hamburger|hamb
        iogurte|yogurt|yoghurt|iog
        kiwi
        laranja|orange|lar
        leite|milk|leite mg|leite meio gordo
        leite aveia|bebida aveia|beb aveia|oat milk
        leite condensado|condensed milk
        leite amendoa|bebida amendoa|beb amendoa|almond milk
        leite soja|bebida soja|beb soja|soy milk
        lenco papel|tissue|lenco
        lentilha|lentil
        lima|lime
        limao|lemon
        lixivia|bleach
        maca|apple
        maionese|mayo|mayonnaise|maion
        manga|mango|mangoes
        manteiga|butter|mant
        manteiga amendoim|peanut butter|mant amendoim|creme amendoim
        massa|pasta|macarrao
        mel|honey
        melancia|watermelon
        melao|melon
        milho|corn|sweetcorn
        mirtilo|blueberry
        morango|strawberry
        mostarda|mustard
        nata|cream
        noz|nut|walnut|nozes
        oleo|vegetable oil|sunflower oil|oleo girassol
        ovo|egg
        pao|bread
        pao forma|sliced bread|toast bread
        pao ralado|breadcrumb
        papel aluminio|foil|aluminium foil|tin foil|folha aluminio
        papel cozinha|kitchen roll|paper towel|kitchen paper|rolo cozinha|papel coz
        papel higienico|toilet paper|toilet roll|loo roll|pap higienico|papel hig|pap hig
        pasta dentes|toothpaste|pasta dentifrica|dentifrico|pasta dent
        peixe|fish
        pepino|cucumber
        pera|pear
        peru|turkey
        pessego|peach|peaches
        pilha|battery
        pimenta|black pepper
        pimento|bell pepper|pepper
        polpa tomate|passata|tomato sauce|molho tomate|polpa tom
        porco|pork
        queijo|cheese|qj|quj
        quinoa
        racao|pet food|racao gato|racao cao|cat food|dog food
        refrigerante|soda|soft drink|refrig
        requeijao|ricotta
        rucula|rocket|arugula
        sabonete|soap|hand soap|sabonete liquido
        saco lixo|bin bag|trash bag|garbage bag|rubbish bag
        sal|salt
        salada|salad
        salmao|salmon
        salsa|parsley
        salsicha|sausage|sals
        sumo|juice
        tofu
        tomate|tomato|tomatoes|tom
        tomate cherry|cherry tomato|cherry tomatoes|tom cherry|tomate cereja
        tortilha|tortilla|wrap
        uva|grape
        vinagre|vinegar
        vinho|wine
        vinho branco|white wine
        vinho tinto|red wine
    """
        .trimIndent()

    // Receipts drop these: "leite de aveia" is "LEITE AVEIA".
    private val LinkingWords = setOf("and", "as", "com", "da", "das", "de", "do", "dos", "of", "os")

    // Sizes, packaging and little words, which say nothing about what a thing is.
    private val Ignored = setOf(
        "beb", "bebida", "bio", "cx", "em", "emb", "extra", "for", "fresco", "fresh", "grande",
        "kg", "large", "lt", "ml", "nac", "nacional", "no", "pack", "para", "pct", "sem", "small",
        "some", "the", "un", "uni", "with",
    )
    private const val LONGEST_NAME = 3
    private val Words = Regex("[a-z]{2,}")

    // Short for "salsicha". Without its "s" it would be salt.
    private const val SAUSAGE_AT_THE_TILL = "sals"

    // Every name beside the thing it stands for. No name may stand for two.
    internal val names: List<Pair<String, String>> = Things
        .lines()
        .flatMap { line ->
            val names = line.split('|').map { it.words().joinToString(separator = " ") }
            names.map { it to names.first() }
        }
    private val thingByName: Map<String, String> = names.toMap()

    /** What [text] names, in one vocabulary and in the order it is written. */
    fun thingsIn(text: String): List<String> {
        val words = text.words()
        val things = mutableListOf<String>()
        var index = 0
        while (index < words.size) {
            val length = (LONGEST_NAME downTo 2).firstOrNull { size ->
                index + size <= words.size && words.name(from = index, size = size) in thingByName
            } ?: 1
            val name = words.name(from = index, size = length)
            things += thingByName[name] ?: name
            index += length
        }
        return things.filter { it !in Ignored }
    }

    /** A word with a meaning of its own, rather than one the till cut short. */
    fun isKnown(thing: String): Boolean = thing in thingByName

    private fun List<String>.name(from: Int, size: Int): String =
        subList(from, from + size).joinToString(separator = " ")

    private fun String.words(): List<String> =
        Words
            .findAll(folded())
            .map { it.value }
            .filter { it !in LinkingWords }
            .map { it.singular() }
            .toList()

    /** The same crude rule for lists, receipts and the names above, so its mistakes agree. */
    private fun String.singular(): String =
        when {
            length <= 3 || endsWith("ss") || this == SAUSAGE_AT_THE_TILL -> this
            endsWith("oes") || endsWith("aes") -> dropLast(3) + "ao"
            endsWith("ais") -> dropLast(2) + "l"
            endsWith("ies") -> dropLast(3) + "y"
            endsWith("ns") -> dropLast(2) + "m"
            endsWith("s") -> dropLast(1)
            else -> this
        }
}
