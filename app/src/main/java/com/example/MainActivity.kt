package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(dynamicColor = false, darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0E0E10) // Dark Noir Charcoal background
                ) {
                    GameApp()
                }
            }
        }
    }
}

// Global Custom Palette Definitions for Noir Theme
object NoirColors {
    val DeepBlack = Color(0xFF0A0A0C)
    val PaperDark = Color(0xFF131316)
    val CrimeRed = Color(0xFFCF142B)      // Saturated Spot Color Crimson
    val AmberGlow = Color(0xFFDCB85D)     // Saturated Spot Color Soft Yellow/Amber
    val SilentCobalt = Color(0xFF4B6F96)   // Ocean/Docks Blue Spot
    val TextGray = Color(0xFFB0B0B5)
    val PureWhite = Color(0xFFFAFAFA)
}

@Composable
fun GameApp(viewModel: GameViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Shared dynamic rain overlay representing the "City of Eternal Rain"
        RainEffectOverlay()

        // Page routing transitions
        AnimatedContent(
            targetState = uiState.currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "screen_routing"
        ) { screen ->
            when (screen) {
                GameScreen.Splash -> SplashScreen(
                    onStart = { viewModel.goToScreen(GameScreen.CharacterSelect) },
                    onDossier = { viewModel.goToScreen(GameScreen.ConceptDossier) }
                )
                GameScreen.CharacterSelect -> CharacterSelectionScreen(
                    onSelect = { hero -> viewModel.selectHero(hero) },
                    onBack = { viewModel.goToScreen(GameScreen.Splash) }
                )
                GameScreen.ConceptDossier -> ConceptDossierScreen(
                    onBack = { viewModel.goToScreen(GameScreen.Splash) }
                )
                GameScreen.CityMap -> CityMapScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
                GameScreen.LocationDetail -> LocationDetailScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
                GameScreen.InvestigationBoard -> InvestigationBoardScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
                GameScreen.Ending -> EndingScreen(
                    uiState = uiState,
                    onRestart = {
                        viewModel.resetGame()
                        viewModel.goToScreen(GameScreen.Splash)
                    }
                )
            }
        }

        // Floating action message snackbar
        uiState.feedbackMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 70.dp)
                    .padding(horizontal = 24.dp)
                    .background(Color(0xE61E1E24), RoundedCornerShape(8.dp))
                    .border(1.dp, NoirColors.CrimeRed, RoundedCornerShape(8.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Text(
                    text = msg,
                    color = NoirColors.PureWhite,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ---------------------------------------------------------
// COMPOSE VISUAL COMPONENT: SHADOW RAIN OVERLAY
// ---------------------------------------------------------
@Composable
fun RainEffectOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "rain")
    val rainYOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain_drift"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .alpha(0.08f) // Deep atmospheric backdrop
    ) {
        val width = size.width
        val height = size.height
        val dropCount = 40
        for (i in 0 until dropCount) {
            val startX = (width / dropCount) * i + (i * 47) % 60
            val speedFactor = 1.0f + (i % 4) * 0.3f
            val currentY = (rainYOffset * speedFactor + i * 140) % height
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(startX, currentY),
                end = androidx.compose.ui.geometry.Offset(startX - 15f, currentY + 50f),
                strokeWidth = 1.2f * speedFactor
            )
        }
    }
}

// ---------------------------------------------------------
// COMPONENT: ROTATING VINYL PHONOGRAPH WIDGET
// ---------------------------------------------------------
@Composable
fun RotatingVinylDisc() {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_rotate"
    )

    Box(
        modifier = Modifier
            .size(170.dp)
            .graphicsLayer { rotationZ = rotationAngle }
            .background(Color.Black, shape = CircleShape)
            .border(2.dp, Color(0xFF2C2C30), CircleShape)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Concentric audio groove animations
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, Color(0xFF151518), CircleShape)
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, Color(0xFF38383F), CircleShape)
                    .padding(14.dp)
            ) {
                // Blood label center piece
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NoirColors.CrimeRed, CircleShape)
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NoirColors.DeepBlack, CircleShape)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------
// 1. SPLASH / INTRO SCREEN
// ---------------------------------------------------------
@Composable
fun SplashScreen(
    onStart: () -> Unit,
    onDossier: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Glowing red detective label
        Text(
            text = "KALEIDOSCOPE OF NOIR",
            color = NoirColors.PureWhite,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "КАЛЕЙДОСКОП ИСТИНЫ",
            color = NoirColors.CrimeRed,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )

        Text(
            text = "«Правда имеет три стороны — твою, чужую и объективную»",
            color = NoirColors.TextGray,
            fontSize = 12.sp,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(vertical = 16.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Interactive vinyl player visual
        RotatingVinylDisc()

        Spacer(modifier = Modifier.height(40.dp))

        // Actions
        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(52.dp)
                .testTag("start_game_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NoirColors.CrimeRed),
            shape = RoundedCornerShape(4.dp)
        ) {
            Icon(Icons.Filled.Search, contentDescription = "Start", tint = Color.White)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "НАЧАТЬ РАССЛЕДОВАНИЕ",
                color = NoirColors.PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onDossier,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(50.dp)
                .testTag("dossier_concept_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NoirColors.PureWhite),
            border = BorderStroke(1.dp, Color(0xFF55555C)),
            shape = RoundedCornerShape(4.dp)
        ) {
            Icon(Icons.Filled.MenuBook, contentDescription = "Concept", tint = NoirColors.AmberGlow)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "КОНЦЕПТ-ДОКУМЕНТ ИГРЫ",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "v1.0.4 • 1947 Noir Studio S.A.",
            fontSize = 10.sp,
            color = Color(0xFF4C4C52)
        )
    }
}

// ---------------------------------------------------------
// 2. DETAILED GAME DESIGN CONCEPT DOCUMENT SCREEN
// ---------------------------------------------------------
@Composable
fun ConceptDossierScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("concept_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NoirColors.PureWhite)
            }
            Text(
                text = "АРХИВНОЕ ДЕЛО: КОНЦЕПТ ИГРЫ",
                fontWeight = FontWeight.Bold,
                color = NoirColors.AmberGlow,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dossier folder container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(NoirColors.PaperDark, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFF2E2E33), RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = "КОНЦЕПЦИЯ МОБИЛЬНОЙ ИГРЫ: " + "«КАЛЕЙДОСКОП ИСТИНЫ»",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NoirColors.PureWhite,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Слоган: «Если правда у каждого своя, выбери, за какую ложь ты готов заплатить.»",
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = NoirColors.CrimeRed,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                Divider(color = Color(0xFF333338))

                Spacer(modifier = Modifier.height(14.dp))

                DossierSectionTitle("1. Сеттинг и Графический Стиль")
                DossierBodyText(
                    "• Мегаполис «Эверфолл» (1940-е). Город скован вечным дождем, бесконечной ночью, и застрял во времени 22 мая 1946 года.\n" +
                    "• Эстетика: Трафаретная 2D-графика с густыми чернильными тенями в духе классических нуарных комиксов Фрэнка Миллера. Палитра полностью монохромна, кроме редких вспышек насыщенных акцентов: кроваво-красная помада Риты, зловещее свечение уличного фонаря цвета охры, и электрические голубые блики доков."
                )

                DossierSectionTitle("2. Протагонисты и перекрестный сюжет")
                DossierBodyText(
                    "Игрок выбирает одного из 3 персонажей, чьи пути пересекаются в загадочной гибели главного архивариуса города Виктора Картера:\n\n" +
                    "• Частный Детектив (Илья Морозов).\n" +
                    "  - Мотив: Честь. Виктор был его лучшим другом и напарником по убойному отделу. Илья хочет отомстить за смерть друга.\n" +
                    "  - Механика: Вскрытие полицейских сейфов и доступ к закрытому полицейскому архиву.\n\n" +
                    "• Криминальный Репортер (Елена Власова).\n" +
                    "  - Мотив: Защита семьи. Ее брата ложно обвинили в убийстве. Елена должна выкрасть улики и очистить фамилию.\n" +
                    "  - Механика: Светский шантаж, использование маскировки в джаз-клубе.\n\n" +
                    "• Вышибала-Гангстер (Марк Кастелло).\n" +
                    "  - Мотив: Алчность и Омерта. Картер знал шифр от золотого гос-хранилища мафии. Марк идет по кровавому следу денег.\n" +
                    "  - Механика: Использование грубой силы и связей в портовых бандах."
                )

                DossierSectionTitle("3. Инновационная механика «Калейдоскоп Истины»")
                DossierBodyText(
                    "• Все найденные факты помещаются на Corkboard-доску расследования. Они изначально не имеют ярлыка правды.\n" +
                    "• Каждая улика имеет 3 толкования:\n" +
                    "  - ПРАВДА (П): Линейная истина, указывающая на реальные преступления.\n" +
                    "  - ПОЛУПРАВДА (ПП): Частичная правда, используемая фигурантами для защиты.\n" +
                    "  - ФАЛЬШИВКА (Ф): Специальная дезинформация, пущенная легавыми или мафией.\n" +
                    "• Игрок вручную кликает на улики, распределяя ярлыки, и чертит нити связей на экране! В финале система сопоставляет вашу «субъективную мозаику» с скрытым шаблоном истины."
                )

                DossierSectionTitle("4. Визуальный Язык Иконок")
                DossierBodyText(
                    "• Иконка Приложения: Минималистичный силуэт фетровой шляпы и линзы лупы, утопающей в диагональных каплях дождя, с золотистым бликом от фонаря.\n" +
                    "• Набор Системных Иконок:\n" +
                    "  - Действия:\n" +
                    "    · Осмотреть: Глаз с перекрестьем прицела.\n" +
                    "    · Допросить: Череп у микрофона.\n" +
                    "    · Слежка: Приоткрытые оконные жалюзи.\n" +
                    "    · Дедукция: Красная нить, закрученная петлей.\n" +
                    "  - Прогресс Калейдоскопа:\n" +
                    "    · Связать факты: Двойное кольцо цепи.\n" +
                    "    · Метить ПП: Косая черта.\n" +
                    "    · Метить Ф: Красный крест."
                )

                DossierSectionTitle("5. Геймплейный Цикл")
                DossierBodyText(
                    "• Начало Дня (Утро): Получение утренних сводок и криминальных депеш.\n" +
                    "• Путешествие: Перемещение по точкам мрачной интерактивной карты (Джаз-клуб, Доки, Архив, Склад, Редакция). Каждая поездка тратит драгоценное время.\n" +
                    "• Обыск: Мини-игра «Сетка зацепок» для локального поиска вещдоков.\n" +
                    "• Встречи: Ситуативные случайные нападения или сделки от продажных полицейских в зависимости от репутации игрока."
                )

                DossierSectionTitle("6. Сюжетный Твист «Циклическое Одиночество»")
                DossierBodyText(
                    "В финале раскрывается страшная тайна: жертва — Виктор Картер — это САМ протагонист в своей прошлой петле времени. Этот мрачный мегаполис — всего лишь его умирающее в коме сознание, бесконечно пересобирающее осколки разбитых воспоминаний. Единственный способ проснуться — выставить ВСЕ улики на доске как «Полуправду» (калейдоскоп серого), отказавшись от фальшивых бинарных обвинений копов или мафии. Так ломается симуляция Эверфолла!"
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DossierSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = NoirColors.AmberGlow,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

@Composable
fun DossierBodyText(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = NoirColors.TextGray,
        lineHeight = 18.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

// ---------------------------------------------------------
// 3. CHARACTER SELECTION SCREEN
// ---------------------------------------------------------
@Composable
fun CharacterSelectionScreen(
    onSelect: (ProtagonistType) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("char_select_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "ВЫБЕРИТЕ ПРОТАГОНИСТА",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = NoirColors.PureWhite
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grid-like list of the three characters
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProtagonistCard(
                type = ProtagonistType.Detective,
                name = "Илья Морозов",
                role = "Частный Детектив",
                motive = "Отомстить за напарника Виктора",
                skill = "Полицейские Архивы",
                color = NoirColors.CrimeRed,
                onSelect = { onSelect(ProtagonistType.Detective) }
            )

            ProtagonistCard(
                type = ProtagonistType.Journalist,
                name = "Елена Власова",
                role = "Криминальный Репортер",
                motive = "Оправдать брата в газете",
                skill = "Шантаж & Обаяние",
                color = NoirColors.AmberGlow,
                onSelect = { onSelect(ProtagonistType.Journalist) }
            )

            ProtagonistCard(
                type = ProtagonistType.Gangster,
                name = "Марк Кастелло",
                role = "Бывший Вышибала",
                motive = "Найти украденную казну Омерты",
                skill = "Запугивание & Сила",
                color = NoirColors.SilentCobalt,
                onSelect = { onSelect(ProtagonistType.Gangster) }
            )
        }
    }
}

@Composable
fun ProtagonistCard(
    type: ProtagonistType,
    name: String,
    role: String,
    motive: String,
    skill: String,
    color: Color,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2C2C32), RoundedCornerShape(6.dp))
            .clickable { onSelect() }
            .testTag("char_card_${type.name.lowercase()}"),
        colors = CardDefaults.cardColors(containerColor = NoirColors.PaperDark)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual symbol representing the class
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (type) {
                        ProtagonistType.Detective -> Icons.Filled.Policy
                        ProtagonistType.Journalist -> Icons.Filled.MenuBook
                        ProtagonistType.Gangster -> Icons.Filled.Gavel
                    },
                    contentDescription = role,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NoirColors.PureWhite
                )
                Text(
                    text = role,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Мотив: $motive",
                    color = NoirColors.TextGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Способность: $skill",
                    color = NoirColors.TextGray,
                    fontSize = 11.sp
                )
            }

            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Select",
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------------------------------------------------------
// 4. MAIN MAP / EXPLORATION DISTRICTS SCREEN
// ---------------------------------------------------------
@Composable
fun CityMapScreen(
    uiState: GameUIState,
    viewModel: GameViewModel
) {
    val hero = uiState.selectedHero ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp)
    ) {
        // Player dashboard info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NoirColors.PaperDark),
            border = BorderStroke(1.dp, Color(0xFF2C2C32))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = hero.name,
                            fontWeight = FontWeight.Bold,
                            color = NoirColors.PureWhite,
                            fontSize = 15.sp
                        )
                        Text(
                            text = hero.type.title,
                            color = NoirColors.CrimeRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Calendar timer
                    Box(
                        modifier = Modifier
                            .background(NoirColors.CrimeRed.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .border(1.dp, NoirColors.CrimeRed, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ОСТАЛОСЬ: ${uiState.timeLeftDays} ЧАС.",
                            color = NoirColors.PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatIndicator("Репутация", "${hero.reputation}%", Icons.Filled.Star, NoirColors.AmberGlow, Modifier.weight(1f))
                    StatIndicator("Подозрение", "${hero.suspicion}%", Icons.Filled.Visibility, NoirColors.CrimeRed, Modifier.weight(1f))
                    StatIndicator("Здоровье", "${hero.health}%", Icons.Filled.Favorite, Color.Green, Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Intercept summary
        Text(
            text = "ГОРОД ВЕЧНОГО ДОЖДЯ (MAP)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = NoirColors.TextGray,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // Maps Locations Scroll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            uiState.locations.forEach { loc ->
                // Check character special unlock constraints
                val isLocked = loc.characterSpecialUnlock != null && loc.characterSpecialUnlock != hero.type
                val cardBorder = if (uiState.currentLocId == loc.id) BorderStroke(1.5.dp, NoirColors.CrimeRed) else BorderStroke(1.dp, Color(0xFF2E2E33))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isLocked) { viewModel.selectLocationAndTravel(loc.id) }
                        .testTag("location_travel_${loc.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLocked) Color(0xFF131317).copy(alpha = 0.5f) else NoirColors.PaperDark
                    ),
                    border = cardBorder
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (isLocked) Color.DarkGray.copy(alpha = 0.1f) else NoirColors.CrimeRed.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (loc.icon) {
                                    "music_note" -> Icons.Filled.MusicNote
                                    "anchor" -> Icons.Filled.Anchor
                                    "folder" -> Icons.Filled.Folder
                                    "description" -> Icons.Filled.Description
                                    else -> Icons.Filled.Home
                                },
                                contentDescription = loc.name,
                                tint = if (isLocked) NoirColors.TextGray else NoirColors.CrimeRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isLocked) "🤐 ${loc.name} [ЗАКРЫТО]" else loc.name,
                                fontWeight = FontWeight.Bold,
                                color = if (isLocked) NoirColors.TextGray else NoirColors.PureWhite,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (isLocked) "Улика этого дела скрыта архивами для других классов." else loc.description,
                                color = NoirColors.TextGray,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        if (!isLocked) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsWalk,
                                contentDescription = "Travel",
                                tint = NoirColors.AmberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Open Investigation Board (Decisive button)
        Button(
            onClick = { viewModel.goToScreen(GameScreen.InvestigationBoard) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("open_board_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NoirColors.AmberGlow),
            shape = RoundedCornerShape(4.dp)
        ) {
            Icon(Icons.Filled.AccountTree, contentDescription = "Board", tint = Color.Black)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "ДОСКА ДЕДУКЦИИ (КАЛЕЙДОСКОП)",
                color = Color.Black,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun StatIndicator(
    label: String,
    valStr: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF1B1B1F), RoundedCornerShape(4.dp))
            .border(0.5.dp, Color(0xFF2C2C32), RoundedCornerShape(4.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(13.dp))
            Column {
                Text(text = label, color = NoirColors.TextGray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                Text(text = valStr, color = NoirColors.PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------------------------------------------------------
// 5. DISTRICT DETAILS (DIALOGUE & GRID SEARCH SEARCH AREA)
// ---------------------------------------------------------
@Composable
fun LocationDetailScreen(
    uiState: GameUIState,
    viewModel: GameViewModel
) {
    val loc = uiState.locations.find { it.id == uiState.currentLocId } ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp)
    ) {
        // Core Header Tool
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.goToScreen(GameScreen.CityMap) },
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Map", tint = Color.White)
            }
            Text(
                text = loc.name.uppercase(),
                fontWeight = FontWeight.ExtraBold,
                color = NoirColors.PureWhite,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Large Atmospheric Comic Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E1E24), NoirColors.DeepBlack)
                    ),
                    RoundedCornerShape(6.dp)
                )
                .border(1.dp, Color(0xFF32323A), RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            // Stylized red lights and shadows
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ОКРУГ: ${loc.id.uppercase()}",
                        color = NoirColors.CrimeRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = loc.description,
                        color = NoirColors.PureWhite,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(NoirColors.CrimeRed.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, NoirColors.CrimeRed.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Camera,
                        contentDescription = "Scene",
                        tint = NoirColors.CrimeRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interrogate Dialogue Node
        if (uiState.activeDialogue != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, Color(0xFF2E2E35), RoundedCornerShape(6.dp)),
                colors = CardDefaults.cardColors(containerColor = NoirColors.PaperDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(NoirColors.CrimeRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.activeDialogue.speaker.uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = NoirColors.AmberGlow,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = uiState.activeDialogue.prompt,
                            color = NoirColors.PureWhite,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.activeDialogue.options.forEachIndexed { i, opt ->
                            Button(
                                onClick = {
                                    opt.effect?.invoke(viewModel)
                                    if (opt.nextNodeId == "search_mini_game") {
                                        viewModel.startSearchMiniGame()
                                    } else {
                                        viewModel.makeDialogueChoice(opt.nextNodeId)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dialogue_choice_${i}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E24)),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Forum,
                                        contentDescription = "Speak",
                                        tint = NoirColors.CrimsonOrAmber(i),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = opt.text,
                                        color = NoirColors.PureWhite,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Clue Search Interactive Sub-Grid (Minigame)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, Color(0xFF2E2E35), RoundedCornerShape(6.dp)),
                colors = CardDefaults.cardColors(containerColor = NoirColors.PaperDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "СЕТКА ТЕНЕЙ: ПОИСК УЛИК",
                            fontWeight = FontWeight.Bold,
                            color = NoirColors.AmberGlow,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (uiState.searchCompleted) "Вы нашли скрытую улику этого места!" else "Нажимайте на теневые секторы, чтобы нащупать ключевые следы.",
                            color = NoirColors.TextGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                        )

                        // 4x4 Grid rendering
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .border(1.dp, Color(0xFF3E3E44))
                        ) {
                            Column {
                                for (row in 0 until 4) {
                                    Row(modifier = Modifier.weight(1f)) {
                                        for (col in 0 until 4) {
                                            val cellIdx = row * 4 + col
                                            val isRevealed = uiState.currentSearchGrid[cellIdx]
                                            val isTarget = cellIdx == uiState.keyClueIndexInGrid
                                            
                                            // Style of cell
                                            val cellBg = when {
                                                isRevealed && isTarget -> NoirColors.CrimeRed
                                                isRevealed -> Color(0xFF1E1E24)
                                                else -> Color(0xFF0F0F12)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(cellBg)
                                                    .border(0.5.dp, Color(0xFF2C2C32))
                                                    .clickable { viewModel.tapSearchCell(cellIdx) }
                                                    .testTag("search_cell_$cellIdx"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isRevealed) {
                                                    Icon(
                                                        imageVector = if (isTarget) Icons.Filled.Adjust else Icons.Filled.Close,
                                                        contentDescription = "cell",
                                                        tint = if (isTarget) Color.White else Color(0xFF4C4C54),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Reset or travel back triggers
                    Button(
                        onClick = { viewModel.goToScreen(GameScreen.CityMap) },
                        colors = ButtonDefaults.buttonColors(containerColor = NoirColors.CrimeRed),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(44.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(text = "ЗАКОНЧИТЬ ПОИСК И НАЗАД", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// 6. CORKBOARD: KALEIDOSCOPE OF TRUTH DEDUCTION SCREEN
// ---------------------------------------------------------
@Composable
fun InvestigationBoardScreen(
    uiState: GameUIState,
    viewModel: GameViewModel
) {
    val foundClues = uiState.clues.filter { it.isFound }
    var selectedClueId1 by remember { mutableStateOf<String?>(null) }
    var selectedClueId2 by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp)
    ) {
        // Upper Panel Tools
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.goToScreen(GameScreen.CityMap) }, modifier = Modifier.testTag("board_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "КАЛЕЙДОСКОП ИСТИНЫ (CORKBOARD)",
                    fontWeight = FontWeight.ExtraBold,
                    color = NoirColors.PureWhite,
                    fontSize = 13.sp
                )
            }

            TextButton(onClick = { viewModel.clearAllLinks() }) {
                Text(text = "Сброс нитей", color = NoirColors.CrimeRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Brief tutorial tips
        Text(
            text = "Настройте интерпретацию каждой улики. Чтобы протянуть нить связи, выберите две улики (подсвечиваются красным ободком) и нажмите «Связать умозаключения».",
            fontSize = 10.sp,
            color = NoirColors.TextGray,
            lineHeight = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Mid core lists
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (foundClues.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(NoirColors.PaperDark, RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFF2E2E33), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.LeakRemove, contentDescription = "empty", tint = Color.Gray, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "НЕТ КЛЮЧЕВЫХ УЛИК!", color = NoirColors.PureWhite, fontWeight = FontWeight.Bold)
                        Text(text = "Исследуйте карту для нахождения следов.", color = NoirColors.TextGray, fontSize = 11.sp)
                    }
                }
            } else {
                foundClues.forEach { clue ->
                    val isS1 = selectedClueId1 == clue.id
                    val isS2 = selectedClueId2 == clue.id
                    val isSelected = isS1 || isS2
                    
                    val cardBorder = if (isSelected) BorderStroke(1.5.dp, NoirColors.CrimeRed) else BorderStroke(1.dp, Color(0xFF2E2E34))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isSelected) NoirColors.CrimeRed else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable {
                                when {
                                    selectedClueId1 == clue.id -> selectedClueId1 = null
                                    selectedClueId2 == clue.id -> selectedClueId2 = null
                                    selectedClueId1 == null -> selectedClueId1 = clue.id
                                    selectedClueId2 == null -> selectedClueId2 = clue.id
                                    else -> {
                                        selectedClueId1 = clue.id
                                        selectedClueId2 = null
                                    }
                                }
                            }
                            .testTag("clue_corkboard_${clue.id}"),
                        colors = CardDefaults.cardColors(containerColor = NoirColors.PaperDark),
                        border = cardBorder
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Header Clue
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (clue.category) {
                                            "Орудие" -> Icons.Filled.Gavel
                                            "Дневник" -> Icons.Filled.MenuBook
                                            "Документ" -> Icons.Filled.Description
                                            else -> Icons.Filled.BookmarkBorder
                                        },
                                        contentDescription = "Clue",
                                        tint = NoirColors.AmberGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = clue.title.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = NoirColors.PureWhite,
                                        fontSize = 13.sp
                                    )
                                }

                                // Interactive indicator
                                Box(
                                    modifier = Modifier
                                        .background(
                                            when (clue.interpretation) {
                                                Interpretation.Truth -> Color.Green.copy(alpha = 0.15f)
                                                Interpretation.HalfTruth -> NoirColors.AmberGlow.copy(alpha = 0.15f)
                                                Interpretation.Fake -> NoirColors.CrimeRed.copy(alpha = 0.15f)
                                                else -> Color.Gray.copy(alpha = 0.15f)
                                            },
                                            RoundedCornerShape(4.dp)
                                        )
                                        .border(
                                            1.dp,
                                            when (clue.interpretation) {
                                                Interpretation.Truth -> Color.Green
                                                Interpretation.HalfTruth -> NoirColors.AmberGlow
                                                Interpretation.Fake -> NoirColors.CrimeRed
                                                else -> Color.Gray
                                            },
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = when (clue.interpretation) {
                                            Interpretation.Truth -> "ПРАВДА"
                                            Interpretation.HalfTruth -> "ПОЛУПРАВДА"
                                            Interpretation.Fake -> "ФАЛЬШИВКА"
                                            else -> "НЕОПРЕДЕЛЕНО"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = NoirColors.PureWhite
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = clue.description,
                                color = NoirColors.TextGray,
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic
                            )

                            // Narrative text on chosen interpretation
                            val userInterpText = when (clue.interpretation) {
                                Interpretation.Truth -> "Интерпретация: ${clue.textTruth}"
                                Interpretation.HalfTruth -> "Интерпретация: ${clue.textHalfTruth}"
                                Interpretation.Fake -> "Интерпретация: ${clue.textFake}"
                                else -> "Кликните ниже, чтобы составить гипотезу для этой улики."
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF19191D), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = userInterpText,
                                    fontSize = 11.sp,
                                    color = if (clue.interpretation == Interpretation.Unassigned) Color.Gray else NoirColors.PureWhite,
                                    lineHeight = 15.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Action buttons to toggle status values
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InterpretationButton(
                                    label = "Правда",
                                    selected = clue.interpretation == Interpretation.Truth,
                                    color = Color.Green,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setClueInterpretation(clue.id, Interpretation.Truth) }
                                )

                                InterpretationButton(
                                    label = "Полуправда",
                                    selected = clue.interpretation == Interpretation.HalfTruth,
                                    color = NoirColors.AmberGlow,
                                    modifier = Modifier.weight(1.1f),
                                    onClick = { viewModel.setClueInterpretation(clue.id, Interpretation.HalfTruth) }
                                )

                                InterpretationButton(
                                    label = "Фальшивка",
                                    selected = clue.interpretation == Interpretation.Fake,
                                    color = NoirColors.CrimeRed,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setClueInterpretation(clue.id, Interpretation.Fake) }
                                )
                            }
                        }
                    }
                }
            }

            // Drawn Wire Links Render section
            if (uiState.clueLinks.isNotEmpty()) {
                Text(
                    text = "ПРОТЯНУТЫЕ СВЯЗУЮЩИЕ НИТИ (${uiState.clueLinks.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NoirColors.CrimeRed,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                uiState.clueLinks.forEach { link ->
                    val c1 = uiState.clues.find { it.id == link.clueId1 }?.title ?: "?"
                    val c2 = uiState.clues.find { it.id == link.clueId2 }?.title ?: "?"
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E24), RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color(0xFF32323A), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "$c1 ➔ $c2", fontWeight = FontWeight.Bold, color = NoirColors.PureWhite, fontSize = 11.sp)
                                Text(text = "Гипотеза: ${link.description}", color = NoirColors.TextGray, fontSize = 10.sp)
                            }
                            Icon(Icons.Filled.Link, contentDescription = "link", tint = NoirColors.CrimeRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Actions Bottom Drawer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val linkEnabled = selectedClueId1 != null && selectedClueId2 != null
            Button(
                onClick = {
                    val id1 = selectedClueId1
                    val id2 = selectedClueId2
                    if (id1 != null && id2 != null) {
                        val labels = listOf("Полицейский заговор", "Мафиозный след Омерты", "Тайный дневниковый шифр", "След из будущего цикла")
                        viewModel.addClueLink(id1, id2, labels.random())
                        selectedClueId1 = null
                        selectedClueId2 = null
                    }
                },
                enabled = linkEnabled,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("create_link_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NoirColors.CrimeRed,
                    disabledContainerColor = Color(0xFF1F1F24)
                ),
                shape = RoundedCornerShape(4.dp)
            ) {
                Icon(Icons.Filled.Link, contentDescription = "link", tint = if (linkEnabled) Color.White else Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "СВЯЗАТЬ УЛИКИ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (linkEnabled) Color.White else Color.Gray)
            }

            // Submit Accusations
            Button(
                onClick = { viewModel.evaluateDeductionAndSubmit() },
                modifier = Modifier
                    .weight(1.1f)
                    .height(48.dp)
                    .testTag("submit_verdict_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NoirColors.AmberGlow),
                shape = RoundedCornerShape(4.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Accuse", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "ВЫДВИНУТЬ ВЕРДИКТ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun InterpretationButton(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (selected) color.copy(alpha = 0.25f) else Color(0xFF141418)
    val stroke = if (selected) color else Color(0xFF333338)
    val textC = if (selected) color else NoirColors.TextGray

    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(4.dp))
            .border(1.dp, stroke, RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textC
        )
    }
}

// ---------------------------------------------------------
// 7. DECISIVE ENDING NARRATIVE GAME OVER SCREEN
// ---------------------------------------------------------
@Composable
fun EndingScreen(
    uiState: GameUIState,
    onRestart: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(16.dp))

            // Heading Logo Accent
            Text(
                text = "МОЗАИКА СОБРАНА • ИТОГ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NoirColors.TextGray,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Massive percentage badge
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(NoirColors.CrimeRed.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, NoirColors.CrimeRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.evaluatedAccuracy}%",
                        color = NoirColors.PureWhite,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "ТОЧНОСТЬ",
                        color = NoirColors.TextGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = uiState.endingTitle.uppercase(),
                color = NoirColors.AmberGlow,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Full scrollable result narrative
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(NoirColors.PaperDark, RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFF2C2C32), RoundedCornerShape(6.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    Text(
                        text = uiState.endingDescription,
                        fontSize = 13.sp,
                        color = NoirColors.PureWhite,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        // Restart block
        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(52.dp)
                .testTag("restart_game_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NoirColors.CrimeRed),
            shape = RoundedCornerShape(4.dp)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart")
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "ВЕРНУТЬСЯ В НАЧАЛО ЦИКЛА",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White
            )
        }
    }
}

// Inline helper extension for dialogue color styling accents
fun NoirColors.CrimsonOrAmber(itemIndex: Int): Color {
    return if (itemIndex == 0) this.CrimeRed else this.AmberGlow
}
