package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Screens of the game
enum class GameScreen {
    Splash,
    CharacterSelect,
    ConceptDossier,
    CityMap,
    LocationDetail,
    InvestigationBoard,
    Ending
}

// Protagonist profiles
enum class ProtagonistType(val title: String, val quote: String) {
    Detective("Детектив Илья Морозов", "«Дождь смывает кровь, но оставляет следы. Я найду виновного, даже если это буду я сам.»"),
    Journalist("Журналистка Елена Власова", "«Правда не продается, но ее можно выкупить у тех, кто боится разоблачения.»"),
    Gangster("Гангстер Марк 'Кувалда' Кастелло", "«В этом городе понимают только свинец и сталь. Закон молчания Омерта больше не действует.»")
}

data class HeroProfile(
    val type: ProtagonistType,
    val name: String,
    val age: Int,
    val background: String,
    val motive: String,
    val ability: String,
    val abilityDesc: String,
    val startScene: String,
    var reputation: Int = 50,
    var suspicion: Int = 10,
    var health: Int = 100
)

// Locations on the noir map
data class NoirLocation(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val clueIdToFind: String,
    val characterSpecialUnlock: ProtagonistType? = null,
    var isDiscovered: Boolean = true,
    var actionsCount: Int = 0
)

// Clue definitions in the system with their multiple interpretations
enum class Interpretation {
    Unassigned,
    Truth,       // Правда
    HalfTruth,   // Полуправда
    Fake         // Фальшивка
}

data class Clue(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // "Документ", "Орудие", "Фотография", "Спички" etc.
    var isFound: Boolean = false,
    var interpretation: Interpretation = Interpretation.Unassigned,
    val textTruth: String,
    val textHalfTruth: String,
    val textFake: String
)

// Active linkages made by the player on the corkboard
data class ClueLink(
    val clueId1: String,
    val clueId2: String,
    val description: String
)

// Dialogue state
data class DialogueOption(
    val text: String,
    val nextNodeId: String,
    val effect: ((GameViewModel) -> Unit)? = null
)

data class DialogueNode(
    val id: String,
    val prompt: String,
    val speaker: String,
    val options: List<DialogueOption>
)

// Main Game State
data class GameUIState(
    val currentScreen: GameScreen = GameScreen.Splash,
    val selectedHero: HeroProfile? = null,
    val currentTurn: Int = 1,
    val timeLeftDays: Int = 4,
    val locations: List<NoirLocation> = emptyList(),
    val currentLocId: String? = null,
    val clues: List<Clue> = emptyList(),
    val clueLinks: List<ClueLink> = emptyList(),
    val activeDialogue: DialogueNode? = null,
    val currentSearchGrid: List<Boolean> = List(16) { false }, // 4x4 search grid for local clue hunt
    val keyClueIndexInGrid: Int = 5,
    val searchCompleted: Boolean = false,
    val evaluatedAccuracy: Int = 0,
    val endingType: String = "",
    val endingTitle: String = "",
    val endingDescription: String = "",
    val feedbackMessage: String? = null
)

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUIState())
    val uiState: StateFlow<GameUIState> = _uiState.asStateFlow()

    init {
        resetGame()
    }

    fun resetGame() {
        _uiState.value = GameUIState(
            currentScreen = GameScreen.Splash,
            locations = initializeLocations(),
            clues = initializeClues(),
            currentSearchGrid = generateRandomGrid()
        )
    }

    fun goToScreen(screen: GameScreen) {
        _uiState.update { it.copy(currentScreen = screen, feedbackMessage = null) }
    }

    fun selectHero(type: ProtagonistType) {
        val hero = when (type) {
            ProtagonistType.Detective -> HeroProfile(
                type = type,
                name = "Илья Морозов",
                age = 42,
                background = "Бывший инспектор убойного отдела, за выслугу лет получивший только цинизм и чахоточный кашель. Живет в дешевой съемной коморке.",
                motive = "Выяснить, кто убил его бывшего напарника — Виктора Картера, который был найден мертвым в закрытом VIP-кабинете джаз-клуба.",
                ability = "Полицейский Архив & Дедукция",
                abilityDesc = "Может сопоставлять криминалистические детали в архивах, получая двойную точность по вещдокам.",
                startScene = "Дождь монотонно стучит в темное окно конторы. На столе догорает сигарета. Из-под входной двери просунут серый конверт с вашими инициалами..."
            )
            ProtagonistType.Journalist -> HeroProfile(
                type = type,
                name = "Елена Власова",
                age = 28,
                background = "Репортер криминальной хроники газеты «Дневная Правда». Умеет уходить от погонь и выведывать секреты у сильных мира сего.",
                motive = "Доказать невиновность своего младшего брата, которого спешно обвинили в этом убийстве и упрятали в тюрьму.",
                ability = "Маскировка & Шантаж",
                abilityDesc = "Легко втирается в доверие в светском кругу, открывая скрытые опции в диалогах.",
                startScene = "Полуночная редакция наполнена дымом и грохотом печатных станков. На вашем столе резко звонит телефон: хриплый голос называет адрес VIP-ложи клуба..."
            )
            ProtagonistType.Gangster -> HeroProfile(
                type = type,
                name = "Марк 'Кувалда' Кастелло",
                age = 36,
                background = "Бывший вышибала синдиката Дона Фальконе. Отсидел пять лет за налет, вышел и обнаружил, что старую банду подмял под себя кто-то новый.",
                motive = "Месть за предательство и кражу семейных денег. Виктор Картер знал секретный шифр от сейфа мафии.",
                ability = "Запугивание & Сила",
                abilityDesc = "Встречи со старыми криминальными друзьями проходят без лишних формальностей, сокращая время допроса.",
                startScene = "Темный переулок за клубом 'Смоляной Лаунж'. Свечение неоновой вывески отражается в луже бензина. Кастет приятно холодит руку..."
            )
        }
        _uiState.update {
            it.copy(
                selectedHero = hero,
                currentScreen = GameScreen.CityMap
            )
        }
        showHeroIntroDialogue(type)
    }

    private fun generateRandomGrid(): List<Boolean> {
        // Set item index and generate grid where target is at 5, others false
        return List(16) { false }
    }

    private fun initializeLocations(): List<NoirLocation> = listOf(
        NoirLocation("smoly_lounge", "Джаз-бар 'Смоляной Лаунж'", "Свет приглушенных красных неонов, плотная пелена дыма и вечный плач саксофона. Место убийства Виктора Картера.", "music_note", "clue_lipstick"),
        NoirLocation("rainy_docks", "Дождливая Гавань (Доки)", "Густой туман с залива, гниющие причалы и зловещий гул сирен. Место тайного транзита.", "anchor", "clue_dagger"),
        NoirLocation("police_archive", "Полицейский Архив", "Запах старой бумаги, тусклые лампы и тиканье настенных часов. Здесь хранятся досье грехов города.", "folder", "clue_autopsy", characterSpecialUnlock = ProtagonistType.Detective),
        NoirLocation("newsroom", "Редакция газеты 'Дневная Правда'", "Круглосуточное стрекотание пишущих машинок. Здесь заваривают самый горький кофе в городе.", "description", "clue_notebook"),
        NoirLocation("warehouse", "Заброшенный склад в окраинах", "Ржавые балки, полуразрушенные ящики. Безопасное убежище для беглецов и мафии.", "home", "clue_matches")
    )

    private fun initializeClues(): List<Clue> = listOf(
        Clue(
            id = "clue_lipstick",
            title = "Красная Помада",
            description = "Золотой тюбик дорогой помады 'Siren Crimson' со следами темно-красного цвета.",
            category = "Гримерка",
            textTruth = "Помада со следами яда кураре. Певица Рита держала ее для самообороны от Картера.",
            textHalfTruth = "Обычная помада Мерилин, оставленная в VIP комнате. Скорее всего, Картер просто развлекался.",
            textFake = "Помада подброшена мафией, чтобы подставить заведение и лишить Риту алиби."
        ),
        Clue(
            id = "clue_dagger",
            title = "Ржавый Окопный Кинжал",
            description = "Армейский окопный нож времен Великой войны с грубо выбитыми инициалами 'В.К.'.",
            category = "Орудие",
            textTruth = "Убийственное оружие. На нем следы крови Картера и отпечатки пальцев коррумпированного копа Вэнса.",
            textHalfTruth = "Нож действительно принадлежал Виктору Картеру. Возможно, им оборонялись в потасовке.",
            textFake = "Сувенирный кинжал, подброшенный в доки, чтобы увести подозрение в сторону портовых банд."
        ),
        Clue(
            id = "clue_autopsy",
            title = "Заключение Коронера",
            description = "Медицинская карта доктора Ланда с результатами вскрытия, заляпанная засохшим кофе.",
            category = "Документ",
            textTruth = "Официальное время занижено на 2 часа. Доктор Ланд изменил время под давлением полиции.",
            textHalfTruth = "В отчете указана асфиксия, но есть следы подкожного пореза. Нож был применен после смерти.",
            textFake = "Абсолютно фальшивый документ. Настоящее вскрытие вообще не проводилось из-за кражи тела."
        ),
        Clue(
            id = "clue_notebook",
            title = "Зашифрованный Блокнот",
            description = "Маленькая черная тетрадь с обгоревшими краями, заполненная математическими матрицами.",
            category = "Дневник",
            textTruth = "Записи доказывают, что этот мир — циклическая симуляция ума Картера перед его гибелью.",
            textHalfTruth = "Список взяток высокопоставленным чиновникам мэрии с буквенными шифрами мафии.",
            textFake = "Кодовая книга для передачи цен со склада контрабанды в гавани."
        ),
        Clue(
            id = "clue_matches",
            title = "Сгоревшие спички",
            description = "Размокший коробок спичек с эмблемой 'Smoly Lounge', выброшенный в водосток у гавани.",
            category = "Улика",
            textTruth = "Принадлежал киллеру, ожидавшему Картера на пирсе. Спичка зажжена редким шведским фосфором.",
            textHalfTruth = "Улика указывает, что Картер перед смертью тайно встречался с кем-то в районе складов гавани.",
            textFake = "Потерян обычным пьяным матросом, не имеет отношения к заговору вокруг архивиста."
        )
    )

    // Dialogue System
    private fun showHeroIntroDialogue(type: ProtagonistType) {
        val introNode = when (type) {
            ProtagonistType.Detective -> DialogueNode(
                id = "det_intro",
                speaker = "Офицер Вэнс (в прошлом ваш коллега)",
                prompt = "«Слушай, Морозов. Держи нос подальше от дела Картера. Он залез в архивы, в которые никому соваться не велено. Забирай свои манатки из конторы, пока тебя самого не нашли в сточной канаве.»",
                options = listOf(
                    DialogueOption("«Я распутаю это, Вэнс. Виктор был моим другом.»", "map_tutorial_1") {
                        it.adjustSuspicion(5)
                    },
                    DialogueOption("«Имя убийцы уже записано на твоей совести, Вэнс?» (Запугать)", "map_tutorial_2") {
                        it.adjustReputation(10)
                        it.adjustSuspicion(15)
                    }
                )
            )
            ProtagonistType.Journalist -> DialogueNode(
                id = "jour_intro",
                speaker = "Главный редактор мистер Смит",
                prompt = "«Елена, твоя статья о клубе должна лежать на моем столе к утру. Очисти имя брата в прессе, пока судья не выписал ему смертный приговор. У тебя 4 дня, больше деликатный шеф полиции ждать не станет!»",
                options = listOf(
                    DialogueOption("«Я найду зацепку прямо в клубе 'Смоляной Лаунж'.»", "map_tutorial_1") {
                        it.adjustReputation(5)
                    },
                    DialogueOption("«Я напишу такое, от чего у мэра затрясутся колени.»", "map_tutorial_2") {
                        it.adjustSuspicion(10)
                    }
                )
            )
            ProtagonistType.Gangster -> DialogueNode(
                id = "gang_intro",
                speaker = "Одноглазый Джони (старый связной)",
                prompt = "«Здорово, Марк. Вернулся? Зря. Семья Фальконе разваливается. Картер должен был передать шифр от тайных активов мафии, но его убрали. Кажется, тут поработал легавый крысеныш...»",
                options = listOf(
                    DialogueOption("«Кто у руля улик? С кем мне нужно поговорить?»", "map_tutorial_1") {
                        it.adjustReputation(10)
                    },
                    DialogueOption("«Я сломаю челюсть каждому, кто тронул Виктора.»", "map_tutorial_2") {
                        it.adjustSuspicion(15)
                        it.adjustHealth(-10)
                    }
                )
            )
        }
        _uiState.update { it.copy(activeDialogue = introNode, currentScreen = GameScreen.LocationDetail) }
    }

    fun makeDialogueChoice(nextNodeId: String) {
        if (nextNodeId.startsWith("map_tutorial")) {
            _uiState.update {
                it.copy(
                    activeDialogue = null,
                    currentScreen = GameScreen.CityMap,
                    feedbackMessage = "Вы получили вводные. Исследуйте город и используйте 'Калейдоскоп истины'!"
                )
            }
            return
        }

        // Generate next dialogue based on loc and characters
        val nextNode = when (nextNodeId) {
            "lounge_singer_talk" -> DialogueNode(
                id = "singer_main",
                speaker = "Певица Рита",
                prompt = "«Виктор? Он был очень вежлив для архивиста. Часто сидел здесь в углу, слушал мой саксофон. Но в ту ночь... к нему заходил человек в длинном плаще без знаков отличия. Они спорили о каком-то 'Времени'. Это звучало безумно.»",
                options = listOf(
                    DialogueOption("«Я слышал, вы обронили помаду у него в ложе.»", "singer_lipstick_clue") {
                        it.discoverClue("clue_lipstick")
                    },
                    DialogueOption("«Кто-то стирает память свидетелям?» (Дедукция)", "singer_loop_hint") {
                        it.adjustReputation(15)
                    }
                )
            )
            "singer_lipstick_clue" -> DialogueNode(
                id = "singer_lip_end",
                speaker = "Певица Рита",
                prompt = "«Да... это моя помада. Но умоляю вас, не открывайте ее! Она содержит капсулу, которую Виктор просил меня спрятать. Это не помада, это... вакцина от вечного сна этого проклятого города!»",
                options = listOf(
                    DialogueOption("«Спасибо. Я внесу это на Доску расследования.»", "close_dialogue")
                )
            )
            "singer_loop_hint" -> DialogueNode(
                id = "singer_loop_end",
                speaker = "Певица Рита",
                prompt = "«Оглянитесь вокруг. В этом городе круглые сутки льет дождь и стоит ночь 22 мая 1946 года. Вам не кажется странным, что часы никогда не бьют полночь? Мы все — узники в его голове.»",
                options = listOf(
                    DialogueOption("«Жутко. Надо копать глубже.»", "close_dialogue")
                )
            )
            "docks_worker_talk" -> DialogueNode(
                id = "worker_main",
                speaker = "Одноглазый Джо (Грузчик)",
                prompt = "«Я видел, как копы выбрасывали сверток на третьем пирсе. Сказали мне молчать, если не хочу познакомиться с рыбами. Один из них выронил странный размокший нож.»",
                options = listOf(
                    DialogueOption("«Указать пальцем на пирс.» (Поиск улик)", "worker_search_unlock") {
                        it.discoverClue("clue_dagger")
                    },
                    DialogueOption("«Сколько копы заплатили тебе?»", "worker_bribe") {
                        it.adjustReputation(-5)
                    }
                )
            )
            "worker_search_unlock" -> DialogueNode(
                id = "worker_search_end",
                speaker = "Одноглазый Джо",
                prompt = "«Забирайте свой кинжал. От него пахнет ржавчиной, смертью и дешевым коньяком, который глушит лейтенант Вэнс.»",
                options = listOf(
                    DialogueOption("«Улика записана.»", "close_dialogue")
                )
            )
            "worker_bribe" -> DialogueNode(
                id = "worker_bribe_end",
                speaker = "Одноглазый Джо",
                prompt = "«Наших грошей едва хватает на хлеб! Копы берут мзду, гангстеры крадут грузы. А мы просто смотрим, как капли дождя топят корабли. Ищите улики около пирса.»",
                options = listOf(
                    DialogueOption("«Осмотреться пристальней.»", "close_dialogue")
                )
            )
            "police_officer_vance_talk" -> DialogueNode(
                id = "vance_main",
                speaker = "Коррумпированный коп Вэнс",
                prompt = "«А, это опять ты. Нужны результаты вскрытия Картера? Копии под грифом секретно. Но за скромную сумму в 100 баксов или если уши твоего расследования не будут торчать во вчерашнем заговоре, я могу оставить шкаф архива открытым...»",
                options = listOf(
                    DialogueOption("«Сдать коррумпированности Вэнса.» (Запугать)", "vance_intimidate") {
                        it.discoverClue("clue_autopsy")
                        it.adjustSuspicion(20)
                    },
                    DialogueOption("«Согласиться на сделку.»", "vance_deal") {
                        it.adjustReputation(-15)
                        it.discoverClue("clue_autopsy")
                    }
                )
            )
            "vance_intimidate" -> DialogueNode(
                id = "vance_int_end",
                speaker = "Офицер Вэнс",
                prompt = "«Шантажируешь меня? Храбрый дурак. Забирай эту бумажку коронера. Но знай — доктор Ланд пишет то, что я диктую. Правда здесь принадлежит тому, у кого револьвер.»",
                options = listOf(
                    DialogueOption("«Назад к расследованию.»", "close_dialogue")
                )
            )
            "vance_deal" -> DialogueNode(
                id = "vance_deal_end",
                speaker = "Офицер Вэнс",
                prompt = "«Мудрый выбор. Вот тебе справка коронера о смерти Картера. На ней написано то, что понравится судье. А на настоящую правду не купишь виски.»",
                options = listOf(
                    DialogueOption("«Взять указку коронера.»", "close_dialogue")
                )
            )
            "newsroom_clerk_talk" -> DialogueNode(
                id = "clerk_main",
                speaker = "Архивариус редакции",
                prompt = "«Картер приходил к нам за два часа до убийства. Он копался в архивном выпуске о 'Великом Проекте Города 1940 года' и оставил блокнот у нас на столе. Я не смог прочесть ни строчки — там сплошные уравнения.»",
                options = listOf(
                    DialogueOption("«Забрать блокнот.»", "clerk_notebook_reveal") {
                        it.discoverClue("clue_notebook")
                    }
                )
            )
            "clerk_notebook_reveal" -> DialogueNode(
                id = "clerk_note_end",
                speaker = "Архивариус редакции",
                prompt = "«Берегите его. По слухам, Виктор нашел в архивах градостроительный план, где наш мегаполис отмечен как чертеж в куполе. Это бред сумасшедшего... или величайшая сенсация.»",
                options = listOf(
                    DialogueOption("«Зафиксировать дневник.»", "close_dialogue")
                )
            )
            "warehouse_informant_talk" -> DialogueNode(
                id = "informant_main",
                speaker = "Таинственный Информант в Шляпе",
                prompt = "«Вы близко подобрались к занавесу. В переулке у склада я нашел обгоревший коробок спичек. Тот, кто поджег склад Картера, зажег фитиль необычным шведским фосфором, который выдают только личным чистильщикам Аль Капоне.»",
                options = listOf(
                    DialogueOption("«Забрать спички.»", "informant_matches_reveal") {
                        it.discoverClue("clue_matches")
                    }
                )
            )
            "informant_matches_reveal" -> DialogueNode(
                id = "informant_match_end",
                speaker = "Таинственный Информант",
                prompt = "«Правда в том, что Виктор никогда не умирал. И вы тоже. Калейдоскоп Истины на вашей доске — это штурвал перезагрузки. До встречи в сотом цикле!»",
                options = listOf(
                    DialogueOption("«Забрать коробку и отступить.»", "close_dialogue")
                )
            )
            "close_dialogue" -> {
                _uiState.update {
                    it.copy(
                        activeDialogue = null,
                        currentScreen = GameScreen.CityMap,
                        feedbackMessage = "Диалог завершен. Вы вернулись на карту."
                    )
                }
                return
            }
            else -> null
        }

        if (nextNode != null) {
            _uiState.update { it.copy(activeDialogue = nextNode) }
        } else {
            _uiState.update { it.copy(activeDialogue = null, currentScreen = GameScreen.CityMap) }
        }
    }

    // Helper statistics adjustments
    fun adjustReputation(amt: Int) {
        _uiState.update {
            val hero = it.selectedHero?.copy(reputation = (it.selectedHero.reputation + amt).coerceIn(0, 100))
            it.copy(selectedHero = hero)
        }
    }

    fun adjustSuspicion(amt: Int) {
        _uiState.update {
            val hero = it.selectedHero?.copy(suspicion = (it.selectedHero.suspicion + amt).coerceIn(0, 100))
            it.copy(selectedHero = hero)
        }
    }

    fun adjustHealth(amt: Int) {
        _uiState.update {
            val hero = it.selectedHero?.copy(health = (it.selectedHero.health + amt).coerceIn(0, 100))
            it.copy(selectedHero = hero)
        }
    }

    // Location Interactions
    fun selectLocationAndTravel(locId: String) {
        val loc = _uiState.value.locations.find { it.id == locId } ?: return
        
        // Time mechanics
        if (_uiState.value.timeLeftDays <= 0) {
            _uiState.update { it.copy(feedbackMessage = "Время на исходе! Пора собрать мозаику на Доске Расследования.") }
            goToScreen(GameScreen.InvestigationBoard)
            return
        }

        val updatedLocs = _uiState.value.locations.map {
            if (it.id == locId) it.copy(actionsCount = it.actionsCount + 1) else it
        }

        // Random events dependent on Suspicion and Reputation
        val rand = (1..6).random()
        var eventMsg: String? = null
        val curSusp = _uiState.value.selectedHero?.suspicion ?: 10
        val curRep = _uiState.value.selectedHero?.reputation ?: 50

        if (rand == 3 && curSusp > 30) {
            eventMsg = "⚠️ ЗАСАДА! Бандиты опознали вас в подворотне. Пришлось отстреливаться."
            adjustHealth(-15)
        } else if (rand == 5 && curRep > 60) {
            eventMsg = "💼 ПОДДЕРЖКА! Честный торговец дал вам подсказку, снизив подозрение копов."
            adjustSuspicion(-10)
        }

        _uiState.update {
            it.copy(
                currentLocId = locId,
                locations = updatedLocs,
                timeLeftDays = (it.timeLeftDays - 1).coerceAtLeast(0),
                currentScreen = GameScreen.LocationDetail,
                feedbackMessage = eventMsg ?: "Вы прибыли в ${loc.name}. Исследуйте обстановку.",
                currentSearchGrid = generateRandomGrid(),
                searchCompleted = false
            )
        }

        // Trigger dialogue for location entry
        triggerEntryDialogue(locId)
    }

    private fun triggerEntryDialogue(locId: String) {
        val entryDialogue = when (locId) {
            "smoly_lounge" -> DialogueNode(
                id = "entrance_lounge",
                speaker = "Вышибала Билл",
                prompt = "«Проходи быстрее, приятель. Рита как раз заканчивает песню. Здесь не любят полицейские расспросы после того, что случилось со старым архивариусом Картером...»",
                options = listOf(
                    DialogueOption("«Поговорить с Певицей Ритой»", "lounge_singer_talk"),
                    DialogueOption("«Осмотреться у барной стойки (Поиск Улик)»", "search_mini_game")
                )
            )
            "rainy_docks" -> DialogueNode(
                id = "entrance_docks",
                speaker = "Крики чаек в порту",
                prompt = "Ветер завывает между контейнерами. В темноте курит одноглазый портовый грузчик, подозрительно оглядывающий пирсы.",
                options = listOf(
                    DialogueOption("«Допросить портового рабочего»", "docks_worker_talk"),
                    DialogueOption("«Обыскать заброшенные сети у воды»", "search_mini_game")
                )
            )
            "police_archive" -> DialogueNode(
                id = "entrance_archive",
                speaker = "Тишина архива",
                prompt = "Здесь пахнет формальдегидом и ложью. В глубине рядов с досье спит архивариус, на столе горит лампа-ночник.",
                options = listOf(
                    DialogueOption("«Вскрыть сейф убойного отдела»", "police_officer_vance_talk"),
                    DialogueOption("«Искать скрытую папку по делу Картера»", "search_mini_game")
                )
            )
            "newsroom" -> DialogueNode(
                id = "entrance_newsroom",
                speaker = "Секретарша Молли",
                prompt = "«О, вы расследуете гибель Виктора Картера? Говорят, он оставил предсмертный материал прямо в ячейке архива... Наш верстальщик нашел что-то забавное на его месте.»",
                options = listOf(
                    DialogueOption("«Расспросить верстальщика о вещах Картера»", "newsroom_clerk_talk"),
                    DialogueOption("«Обыскать мусорные ведра за редакторским столом»", "search_mini_game")
                )
            )
            "warehouse" -> DialogueNode(
                id = "entrance_warehouse",
                speaker = "Тени за балками",
                prompt = "Двери склада вырваны с мясом. Сквозь дыры в крыше дождь затапливает обгоревшие остатки ящиков, в которых хранилась документация Картера.",
                options = listOf(
                    DialogueOption("«Встретить человека в черном плаще»", "warehouse_informant_talk"),
                    DialogueOption("«Искать следы поджога в руинах склада»", "search_mini_game")
                )
            )
            else -> null
        }

        if (entryDialogue != null) {
            _uiState.update { it.copy(activeDialogue = entryDialogue) }
        }
    }

    fun startSearchMiniGame() {
        val targetIndex = (0..15).random()
        _uiState.update {
            it.copy(
                activeDialogue = null,
                currentSearchGrid = List(16) { false },
                keyClueIndexInGrid = targetIndex,
                searchCompleted = false
            )
        }
    }

    fun tapSearchCell(index: Int) {
        if (_uiState.value.searchCompleted) return

        val state = _uiState.value
        val isTarget = index == state.keyClueIndexInGrid
        
        val newGrid = state.currentSearchGrid.mapIndexed { i, v ->
            if (i == index) true else v
        }

        if (isTarget) {
            // Uncover the clue linked to current location!
            val loc = state.locations.find { it.id == state.currentLocId }
            var bonusClue: String? = null
            if (loc != null) {
                bonusClue = loc.clueIdToFind
                discoverClue(bonusClue)
            }

            _uiState.update {
                it.copy(
                    currentSearchGrid = newGrid,
                    searchCompleted = true,
                    feedbackMessage = "🎯 НАХОДКА! Мелькнувшая тень выдала улику: " + (clueTitleOf(bonusClue) ?: "Новый след")
                )
            }
        } else {
            // Consume action
            _uiState.update {
                it.copy(
                    currentSearchGrid = newGrid,
                    feedbackMessage = "💨 Пусто. Здесь только старая пыль и ржавые шестеренки..."
                )
            }
        }
    }

    private fun clueTitleOf(id: String?): String? {
        return _uiState.value.clues.find { it.id == id }?.title
    }

    fun discoverClue(clueId: String) {
        val updatedClues = _uiState.value.clues.map {
            if (it.id == clueId) it.copy(isFound = true) else it
        }
        _uiState.update {
            it.copy(
                clues = updatedClues,
                feedbackMessage = "🕵️ Вы раскрыли важную улику! Она добавлена на доску «Калейдоскопа Истины»."
            )
        }
    }

    // Deduction corkboard modifiers
    fun setClueInterpretation(clueId: String, interp: Interpretation) {
        val updatedClues = _uiState.value.clues.map {
            if (it.id == clueId) it.copy(interpretation = interp) else it
        }
        _uiState.update {
            it.copy(
                clues = updatedClues,
                feedbackMessage = "Изменена гипотеза улики '${it.clues.find { c -> c.id == clueId }?.title}'"
            )
        }
    }

    fun addClueLink(id1: String, id2: String, label: String) {
        if (id1 == id2) return
        val existing = _uiState.value.clueLinks.any {
            (it.clueId1 == id1 && it.clueId2 == id2) || (it.clueId1 == id2 && it.clueId2 == id1)
        }
        if (existing) {
            _uiState.update { it.copy(feedbackMessage = "Эти улики уже связаны между собой.") }
            return
        }

        val newLink = ClueLink(id1, id2, label)
        _uiState.update {
            it.copy(
                clueLinks = it.clueLinks + newLink,
                feedbackMessage = "Создана логическая связь: $label"
            )
        }
    }

    fun clearAllLinks() {
        _uiState.update {
            it.copy(
                clueLinks = emptyList(),
                feedbackMessage = "Связи на доске дедукции полностью сброшены."
            )
        }
    }

    // Calculate accuracy and resolve game endings
    fun evaluateDeductionAndSubmit() {
        val clues = _uiState.value.clues
        val foundCluesCount = clues.count { it.isFound }
        val hero = _uiState.value.selectedHero ?: return

        if (foundCluesCount < 3) {
            _uiState.update {
                it.copy(feedbackMessage = "❌ Недостаточно данных! Найдите хотя бы 3 ключевые улики перед выдвижением обвинений.")
            }
            return
        }

        // Objective Truth configuration depends on the chosen hero, adding deep asymmetry!
        // Detective truth: Lipstick is Truth, Autopsy is HalfTruth, Notebook is Truth, Matches is Fake, Dagger is HalfTruth
        // Journalist truth: Lipstick is HalfTruth, Autopsy is Fake, Notebook is Truth, Matches is Truth, Dagger is Fake
        // Gangster truth: Lipstick is Fake, Autopsy is Truth, Notebook is HalfTruth, Matches is Truth, Dagger is Truth
        val truthMap = when (hero.type) {
            ProtagonistType.Detective -> mapOf(
                "clue_lipstick" to Interpretation.Truth,
                "clue_dagger" to Interpretation.HalfTruth,
                "clue_autopsy" to Interpretation.HalfTruth,
                "clue_notebook" to Interpretation.Truth,
                "clue_matches" to Interpretation.Fake
            )
            ProtagonistType.Journalist -> mapOf(
                "clue_lipstick" to Interpretation.HalfTruth,
                "clue_dagger" to Interpretation.Fake,
                "clue_autopsy" to Interpretation.Fake,
                "clue_notebook" to Interpretation.Truth,
                "clue_matches" to Interpretation.Truth
            )
            ProtagonistType.Gangster -> mapOf(
                "clue_lipstick" to Interpretation.Fake,
                "clue_dagger" to Interpretation.Truth,
                "clue_autopsy" to Interpretation.Truth,
                "clue_notebook" to Interpretation.HalfTruth,
                "clue_matches" to Interpretation.Truth
            )
        }

        // Calculation of alignment with exact/half accuracy
        var scoreSum = 0.0
        var possibleMax = clues.size * 20.0 // 100 points maximum

        clues.forEach { clue ->
            val correctInterp = truthMap[clue.id] ?: Interpretation.Unassigned
            val userInterp = clue.interpretation

            if (userInterp != Interpretation.Unassigned) {
                if (userInterp == correctInterp) {
                    scoreSum += 20.0
                } else if ((userInterp == Interpretation.HalfTruth && correctInterp == Interpretation.Truth) ||
                    (userInterp == Interpretation.Truth && correctInterp == Interpretation.HalfTruth)) {
                    scoreSum += 10.0 // Partial correctness
                }
            }
        }

        // Additional points for connecting clues (logic complexity)
        val linkBonus = (_uiState.value.clueLinks.size * 5.0).coerceAtMost(10.0)
        val finalPercentage = ((scoreSum + linkBonus) / (possibleMax) * 100.0).toInt().coerceIn(0, 100)

        // Check for the Secret Mind Simulation Loop Twist configuration!
        // To trigger the Loop Breaker twist, player must interpret all clues as HalfTrust (Полуправда), refusing the fake black-white divide!
        val allHalfTruths = clues.filter { it.isFound }.all { it.interpretation == Interpretation.HalfTruth }
        val secretEndingTriggered = allHalfTruths && _uiState.value.clueLinks.size >= 2

        val (title, type, desc) = when {
            secretEndingTriggered -> Triple(
                "Разрушитель Симуляции (Твист 100%!)",
                "LoopBreaker",
                "Вы отказались делить мир на белое и черное. Спиленные углы Калейдоскопа высвободили пугающий свет. Окружающая вас 2D-картинка черно-белого города пошла цифровой рябью. Вы осознали: мертвый Виктор Картер — это ВЫ сами, создавшие эту симуляцию 99 циклов назад, чтобы пережить терапию после аварии. Вы просыпаетесь в настоящей клинике в лучах утреннего весеннего солнца. Симуляция закрыта!"
            )
            finalPercentage < 35 -> Triple(
                "Трагический Тупик в темном переулке",
                "Fail",
                "Ваша версия преступления оказалась соткана из явной лжи и подброшенных фальшивок. Обвиненная вами певица Рита оказалась беззащитной жертвой, а лейтенант Вэнс просто застрелил вас при попытке ареста в тупиковом бульваре под неоновой вывеской. Дождь продолжает смывать ваши следы."
            )
            finalPercentage in 35..75 -> Triple(
                "Субъективный Компромисс",
                "Compromise",
                "Вам удалось зацепить половину правды. Вы посадили мелких сошек мафии и лишили Вэнса жетона, но теневые кукловоды мегаполиса остались на своих теплых креслах в мэрии. Вы будете продолжать этот вечный допрос изо дня в день под непрекращающийся джазовый плач саксофона."
            )
            else -> Triple(
                "Сенсационное Разоблачение Синдиката",
                "SuperClear",
                "Великолепный триумф! Калейдоскоп Истины сошелся! Вы собрали неопровержимые доказательства, вскрыли тайные архивы и приперли руководство полиции к стенке. По наводке журналистки или вещдокам детектива мафия схвачена за горло. Ночью город наконец получил долгожданный сухой рассвет, сквозь облака пробились лучи солнца..."
            )
        }

        _uiState.update {
            it.copy(
                evaluatedAccuracy = if (secretEndingTriggered) 100 else finalPercentage,
                endingTitle = title,
                endingType = type,
                endingDescription = desc,
                currentScreen = GameScreen.Ending
            )
        }
    }
}
