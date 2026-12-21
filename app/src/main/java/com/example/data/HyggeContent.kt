package com.example.data

enum class HyggeWeather(val label: String) {
    RAINY("Rainy Day"),
    SNOWY("Snowy Chill"),
    GOLDEN_DUSK("Golden Dusk"),
    SUNDAY_SUN("Sunday Sun"),
}

enum class HyggeCompany(val label: String) {
    SOLO("Solo"),
    FRIENDS("With Friends"),
    DATE_NIGHT("Date Night"),
}

enum class HyggeEnergy(val label: String) {
    CALM("Ultra Calm"),
    CREATIVE("Creative"),
    SOCIAL("Warm & Social"),
}

data class HyggeActivity(
    val id: String,
    val danishName: String,
    val englishTitle: String,
    val meaning: String,
    val description: String,
    val duration: String,
    val weathers: Set<HyggeWeather>,
    val companies: Set<HyggeCompany>,
    val energies: Set<HyggeEnergy>,
    val steps: List<String>,
)

data class HyggeDrink(
    val id: String,
    val name: String,
    val subtitle: String,
    val prepTime: String,
    val servings: String,
    val isCaffeineFree: Boolean,
    val weathers: Set<HyggeWeather>,
    val energies: Set<HyggeEnergy>,
    val ingredients: List<String>,
    val instructions: List<String>,
)

data class HyggeTrack(
    val title: String,
    val artist: String,
)

data class HyggePlaylist(
    val id: String,
    val title: String,
    val vibeTag: String,
    val duration: String,
    val description: String,
    val weathers: Set<HyggeWeather>,
    val companies: Set<HyggeCompany>,
    val energies: Set<HyggeEnergy>,
    val tracks: List<HyggeTrack>,
)

data class HyggeRitual(
    val weather: HyggeWeather,
    val company: HyggeCompany,
    val energy: HyggeEnergy,
    val activity: HyggeActivity,
    val drink: HyggeDrink,
    val playlist: HyggePlaylist,
) {
    val key: String get() = "${activity.id}|${drink.id}|${playlist.id}"
}

object HyggeContent {
    val activities: List<HyggeActivity> = listOf(
        HyggeActivity(
            id = "a_candles",
            danishName = "Stearinlys & Stilhed",
            englishTitle = "Candlelit Quiet Hour",
            meaning = "Candles & Stillness",
            description = "Turn off overhead lamps, light three real pillar candles, and let the room soften into pure Nordic stillness.",
            duration = "45 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CALM),
            steps = listOf(
                "Dim every ceiling light and switch on a single warm lamp",
                "Put your phone in another room on silent",
                "Wrap up in wool socks and enjoy 30 unhurried minutes",
            ),
        ),
        HyggeActivity(
            id = "a_boardgames",
            danishName = "Brætspilsaften",
            englishTitle = "Slow Board Game Night",
            meaning = "Board Game Evening",
            description = "Gather around the dining table with a bowl of salted licorice or roasted almonds for friendly low-stakes rounds.",
            duration = "90 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.SOCIAL),
            steps = listOf(
                "Clear the table and lay out a cozy runner with snacks",
                "Pick one light game everyone can learn in 3 minutes",
                "Keep score casually—laughs matter more than winning",
            ),
        ),
        HyggeActivity(
            id = "a_baking",
            danishName = "Kanelsnegle-Bagning",
            englishTitle = "Cardamom & Cinnamon Bake",
            meaning = "Baking Cinnamon Swirls",
            description = "Nothing scents a Danish home faster than warm butter, freshly crushed cardamom, and spiraling cinnamon dough.",
            duration = "75 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.SUNDAY_SUN),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.SOCIAL),
            steps = listOf(
                "Preheat the oven and sprinkle flour across the counter",
                "Roll out warm spice butter with cardamom and brown sugar",
                "Enjoy the very first swirl while it is still steamy",
            ),
        ),
        HyggeActivity(
            id = "a_reading",
            danishName = "Hyggekrog & Bog",
            englishTitle = "Build a Reading Nook",
            meaning = "Cozy Corner & Book",
            description = "Carve out your personal hyggekrog by piling extra pillows next to the window and getting lost in a slow chapter.",
            duration = "60 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.SUNDAY_SUN),
            companies = setOf(HyggeCompany.SOLO),
            energies = setOf(HyggeEnergy.CALM),
            steps = listOf(
                "Layer two soft blankets in the brightest chair or window seat",
                "Set your warm mug within easy arm's reach",
                "Read just for pleasure—no timers or page goals",
            ),
        ),
        HyggeActivity(
            id = "a_kagebord",
            danishName = "Søndags-Kagebord",
            englishTitle = "Mini Cake Table Social",
            meaning = "Sunday Cake Table",
            description = "Honor the beloved Danish tradition of sharing small sweet bites, fresh fruit, and unhurried conversation.",
            duration = "60 min",
            weathers = setOf(HyggeWeather.SUNDAY_SUN, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.SOCIAL),
            steps = listOf(
                "Arrange 2–3 simple pastries or biscuits on wooden boards",
                "Light a centerpiece tea candle between the plates",
                "Invite everyone to share one tiny win from their week",
            ),
        ),
        HyggeActivity(
            id = "a_forest",
            danishName = "Skovtur i Frisk Luft",
            englishTitle = "Crisp Golden Walk",
            meaning = "Forest Walk",
            description = "Pull on a scarf and take a gentle walk through trees or a quiet street—so coming back inside feels twice as warm.",
            duration = "40 min",
            weathers = setOf(HyggeWeather.GOLDEN_DUSK, HyggeWeather.SUNDAY_SUN, HyggeWeather.SNOWY),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.SOCIAL),
            steps = listOf(
                "Slip on your warmest coat and leave headphones tucked away",
                "Notice three sensory details: crisp air, light, or leaves",
                "Head straight back indoors to warm hands around a mug",
            ),
        ),
        HyggeActivity(
            id = "a_puzzle",
            danishName = "Puslespil & Snak",
            englishTitle = "Fireside Puzzle & Craft",
            meaning = "Puzzles & Conversation",
            description = "Work on a 500-piece scenic puzzle, sketch with charcoal, or knit a few slow rows while music fills the background.",
            duration = "60 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.CALM),
            steps = listOf(
                "Pick one tactile screen-free project for your hands",
                "Spread pieces across a tray under soft warm light",
                "Stop whenever you like and leave it ready for tomorrow",
            ),
        ),
        HyggeActivity(
            id = "a_letters",
            danishName = "Håndskrevne Breve",
            englishTitle = "Slow Journaling & Notes",
            meaning = "Handwritten Letters",
            description = "Put pen to heavy cream paper—write a thoughtful note to a friend or sketch five tiny things that made you smile.",
            duration = "30 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.GOLDEN_DUSK, HyggeWeather.SUNDAY_SUN),
            companies = setOf(HyggeCompany.SOLO),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.CALM),
            steps = listOf(
                "Grab your favorite smooth pen and unlined notebook",
                "Jot down three favorite memories from the past month",
                "Write one kind postcard or message to brighten someone's day",
            ),
        ),
        HyggeActivity(
            id = "a_cooking",
            danishName = "Sammen-Madlavning",
            englishTitle = "Slow Pot Supper Together",
            meaning = "Cooking Together",
            description = "Chop herbs slowly, simmer a comforting root-vegetable soup or creamy pasta, and linger over second helpings.",
            duration = "80 min",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.SOCIAL),
            steps = listOf(
                "Put on a warm Nordic vinyl playlist before chopping begins",
                "Give each person one calm, unrushed kitchen job",
                "Serve in deep warmed bowls with crusty rye or sourdough",
            ),
        ),
    )

    val drinks: List<HyggeDrink> = listOf(
        HyggeDrink(
            id = "d_glogg",
            name = "Classic Dansk Gløgg",
            subtitle = "Alcohol-free spiced berry & citrus warmer",
            prepTime = "12 min",
            servings = "2 mugs",
            isCaffeineFree = true,
            weathers = setOf(HyggeWeather.SNOWY, HyggeWeather.RAINY, HyggeWeather.GOLDEN_DUSK),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.SOCIAL),
            ingredients = listOf(
                "2 cups blackcurrant or dark grape juice",
                "1 cinnamon stick + 4 whole cloves",
                "3 crushed cardamom pods + strip of orange peel",
                "2 tbsp sliced almonds & golden raisins",
            ),
            instructions = listOf(
                "Simmer juice gently with all spices and orange peel for 10 minutes—do not boil.",
                "Strain into thick heatproof mugs so the aroma rises first.",
                "Spoon warm almonds and raisins into the bottom of each cup and serve.",
            ),
        ),
        HyggeDrink(
            id = "d_cardamom",
            name = "Cardamom Oat Latte",
            subtitle = "Copenhagen bakery-style velvet brew",
            prepTime = "6 min",
            servings = "1 mug",
            isCaffeineFree = false,
            weathers = setOf(HyggeWeather.SUNDAY_SUN, HyggeWeather.RAINY, HyggeWeather.GOLDEN_DUSK),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.SOCIAL),
            ingredients = listOf(
                "1 shot rich espresso (or strong filter coffee)",
                "3/4 cup barista oat milk",
                "1/4 tsp freshly ground green cardamom",
                "1 tsp raw honey or maple syrup + pinch of sea salt",
            ),
            instructions = listOf(
                "Warm oat milk with cardamom, honey, and a tiny pinch of salt until steaming.",
                "Froth lightly until glossy and velvety.",
                "Pour slowly over hot espresso and dust the top with a whisper of cinnamon.",
            ),
        ),
        HyggeDrink(
            id = "d_cocoa",
            name = "Spiced Hygge Hot Cocoa",
            subtitle = "Thick Nordic dark chocolate & orange zest",
            prepTime = "8 min",
            servings = "2 mugs",
            isCaffeineFree = false,
            weathers = setOf(HyggeWeather.SNOWY, HyggeWeather.RAINY),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.SOCIAL),
            ingredients = listOf(
                "2 cups whole milk (or creamy oat milk)",
                "60g chopped 70% dark chocolate",
                "1/2 tsp cinnamon + 1/4 tsp vanilla extract",
                "Fresh orange zest + whipped cream to finish",
            ),
            instructions = listOf(
                "Heat milk gently with cinnamon until tiny bubbles appear at the rim.",
                "Whisk in chopped dark chocolate off the heat until glossy and thick.",
                "Stir in vanilla, top with whipped cream, and grate orange zest over the foam.",
            ),
        ),
        HyggeDrink(
            id = "d_havtorn",
            name = "Sea Buckthorn & Ginger Tea",
            subtitle = "Bright coastal Danish vitamin boost",
            prepTime = "7 min",
            servings = "1 mug",
            isCaffeineFree = true,
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SUNDAY_SUN, HyggeWeather.SNOWY),
            energies = setOf(HyggeEnergy.CREATIVE, HyggeEnergy.CALM),
            ingredients = listOf(
                "1 cup just-boiled water",
                "1 tbsp sea buckthorn juice (or lemon-orange mix)",
                "3 thin coins fresh ginger root",
                "1 tbsp raw heather or wildflower honey",
            ),
            instructions = listOf(
                "Steep fresh ginger coins in hot water for 5 minutes.",
                "Pour in sea buckthorn juice once water cools slightly below boiling.",
                "Swirl in golden honey and breathe in the zesty citrus steam.",
            ),
        ),
        HyggeDrink(
            id = "d_toddy",
            name = "Warm Cinnamon Apple Cider",
            subtitle = "Orchard-spiced Nordic autumn comfort",
            prepTime = "10 min",
            servings = "2 mugs",
            isCaffeineFree = true,
            weathers = setOf(HyggeWeather.GOLDEN_DUSK, HyggeWeather.RAINY, HyggeWeather.SNOWY),
            energies = setOf(HyggeEnergy.SOCIAL, HyggeEnergy.CALM),
            ingredients = listOf(
                "2 cups cloudy unfiltered apple juice",
                "1 cinnamon stick + 1 star anise",
                "2 thin apple slices for garnish",
                "1/2 tsp fresh lemon juice",
            ),
            instructions = listOf(
                "Warm cloudy apple juice slowly with cinnamon stick and star anise.",
                "Add a bright splash of lemon juice right before pouring.",
                "Float thin apple slices on top and serve piping cozy.",
            ),
        ),
        HyggeDrink(
            id = "d_elderflower",
            name = "Elderflower Honey Steamer",
            subtitle = "Soft floral hygge in a porcelain cup",
            prepTime = "5 min",
            servings = "1 mug",
            isCaffeineFree = true,
            weathers = setOf(HyggeWeather.SUNDAY_SUN, HyggeWeather.GOLDEN_DUSK),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.CREATIVE),
            ingredients = listOf(
                "1 chamomile or white tea bag",
                "1.5 tbsp Danish elderflower cordial",
                "1 slice fresh lemon",
                "1 tsp mild clover honey",
            ),
            instructions = listOf(
                "Steep chamomile tea for 4 minutes in steaming water.",
                "Stir in elderflower cordial and honey until fragrant.",
                "Finish with a floating lemon slice for a crisp sunny lift.",
            ),
        ),
        HyggeDrink(
            id = "d_almond_chai",
            name = "Toasted Almond Rooibos Chai",
            subtitle = "Nutty, caffeine-free fireside velvet",
            prepTime = "8 min",
            servings = "2 mugs",
            isCaffeineFree = true,
            weathers = setOf(HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK, HyggeWeather.RAINY),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.SOCIAL),
            ingredients = listOf(
                "2 rooibos tea bags + 1 cup water",
                "1 cup warm almond milk",
                "1/2 tsp ground cinnamon + pinch nutmeg",
                "1/2 tsp almond extract + 2 tsp maple syrup",
            ),
            instructions = listOf(
                "Steep rooibos with cinnamon and nutmeg in hot water for 5 minutes.",
                "Warm almond milk separately with maple syrup and almond extract.",
                "Combine in mugs and top with toasted slivered almonds.",
            ),
        ),
    )

    val playlists: List<HyggePlaylist> = listOf(
        HyggePlaylist(
            id = "p_piano",
            title = "Copenhagen Rain & Soft Piano",
            vibeTag = "Felt Piano",
            duration = "58 min",
            description = "Intimate hushed upright piano melodies crafted for window seats and misty Scandinavian afternoons.",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CALM, HyggeEnergy.CREATIVE),
            tracks = listOf(
                HyggeTrack("Riverside", "Agnes Obel"),
                HyggeTrack("Says", "Nils Frahm"),
                HyggeTrack("Saman", "Ólafur Arnalds"),
                HyggeTrack("Visa från Utanmyra", "Jan Johansson"),
            ),
        ),
        HyggePlaylist(
            id = "p_folk",
            title = "Sunday Bakery Indie Folk",
            vibeTag = "Acoustic Folk",
            duration = "64 min",
            description = "Warm fingerpicked guitars and gentle Nordic vocals that pair effortlessly with cardamom buns and coffee.",
            weathers = setOf(HyggeWeather.SUNDAY_SUN, HyggeWeather.GOLDEN_DUSK),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.SOCIAL, HyggeEnergy.CREATIVE),
            tracks = listOf(
                HyggeTrack("Heartbeats", "José González"),
                HyggeTrack("Modern Drift", "Efterklang"),
                HyggeTrack("One More Cup", "Teitur"),
                HyggeTrack("To Build a Home", "The Cinematic Orchestra"),
            ),
        ),
        HyggePlaylist(
            id = "p_candle",
            title = "Warm Strings & Stearinlys",
            vibeTag = "Chamber Ambient",
            duration = "52 min",
            description = "Glowing bowed cellos and slow-motion harmonies designed for deep evening wind-downs after dusk.",
            weathers = setOf(HyggeWeather.SNOWY, HyggeWeather.GOLDEN_DUSK, HyggeWeather.RAINY),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.CALM),
            tracks = listOf(
                HyggeTrack("On the Nature of Daylight", "Max Richter"),
                HyggeTrack("Dorian", "Agnes Obel"),
                HyggeTrack("Sæglópur", "Sigur Rós"),
                HyggeTrack("Near Light", "Ólafur Arnalds"),
            ),
        ),
        HyggePlaylist(
            id = "p_table",
            title = "Fireside Board Game Groove",
            vibeTag = "Nordic Chill",
            duration = "72 min",
            description = "Easygoing warm jazz brushes and smiling Scandinavian indie grooves that keep the table lively without shouting.",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.GOLDEN_DUSK, HyggeWeather.SUNDAY_SUN),
            companies = setOf(HyggeCompany.FRIENDS, HyggeCompany.DATE_NIGHT),
            energies = setOf(HyggeEnergy.SOCIAL),
            tracks = listOf(
                HyggeTrack("Autumn Leaves (Soft)", "Chet Baker"),
                HyggeTrack("Hold On", "Marie Key"),
                HyggeTrack("La Femme d'Argent", "Air"),
                HyggeTrack("Sundown", "Kasper Winding"),
            ),
        ),
        HyggePlaylist(
            id = "p_craft",
            title = "Studio Window & Warm Tea",
            vibeTag = "Lo-Fi Acoustic",
            duration = "60 min",
            description = "Gentle tape-hiss acoustic loops and calm wooden percussion ideal for baking, sketching, or journaling.",
            weathers = setOf(HyggeWeather.RAINY, HyggeWeather.SUNDAY_SUN, HyggeWeather.SNOWY),
            companies = setOf(HyggeCompany.SOLO, HyggeCompany.FRIENDS),
            energies = setOf(HyggeEnergy.CREATIVE),
            tracks = listOf(
                HyggeTrack("Snowfall", "Øneheart & reidenshi"),
                HyggeTrack("Bloom", "The Paper Kites"),
                HyggeTrack("København", "Rasmus Faber"),
                HyggeTrack("Ambre", "Nils Frahm"),
            ),
        ),
    )

    fun generateRitual(
        weather: HyggeWeather,
        company: HyggeCompany,
        energy: HyggeEnergy,
        previousKey: String? = null,
    ): HyggeRitual {
        val matchingActivities = activities.filter {
            weather in it.weathers || company in it.companies || energy in it.energies
        }.ifEmpty { activities }
        val strongActivities = activities.filter {
            company in it.companies && energy in it.energies
        }.ifEmpty { matchingActivities }

        val matchingDrinks = drinks.filter {
            weather in it.weathers && energy in it.energies
        }.ifEmpty {
            drinks.filter { weather in it.weathers }.ifEmpty { drinks }
        }

        val matchingPlaylists = playlists.filter {
            company in it.companies && energy in it.energies
        }.ifEmpty {
            playlists.filter { weather in it.weathers }.ifEmpty { playlists }
        }

        repeat(6) {
            val candidate = HyggeRitual(
                weather = weather,
                company = company,
                energy = energy,
                activity = strongActivities.random(),
                drink = matchingDrinks.random(),
                playlist = matchingPlaylists.random(),
            )
            if (candidate.key != previousKey) return candidate
        }

        return HyggeRitual(
            weather = weather,
            company = company,
            energy = energy,
            activity = activities.random(),
            drink = drinks.random(),
            playlist = playlists.random(),
        )
    }

    fun resolveSavedRitual(key: String): HyggeRitual? {
        val parts = key.split("|")
        if (parts.size != 3) return null
        val act = activities.firstOrNull { it.id == parts[0] } ?: return null
        val drk = drinks.firstOrNull { it.id == parts[1] } ?: return null
        val pl = playlists.firstOrNull { it.id == parts[2] } ?: return null
        return HyggeRitual(
            weather = act.weathers.firstOrNull() ?: HyggeWeather.RAINY,
            company = act.companies.firstOrNull() ?: HyggeCompany.SOLO,
            energy = act.energies.firstOrNull() ?: HyggeEnergy.CALM,
            activity = act,
            drink = drk,
            playlist = pl,
        )
    }
}
