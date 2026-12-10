// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.Dp
import eu.akoos.weather.CityWeather
import androidx.compose.runtime.mutableStateMapOf
import eu.akoos.weather.ui.components.BarButton
import eu.akoos.weather.ui.components.BottomFade
import eu.akoos.weather.ui.components.PageDots
import eu.akoos.weather.ui.components.StatusFade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.ui.draw.rotate
import eu.akoos.weather.ui.epochSecondsHourMinute
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import eu.akoos.weather.ui.components.WeatherCard
import eu.akoos.weather.data.isTile
import eu.akoos.weather.data.CardLayout
import eu.akoos.weather.data.Card
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.akoos.weather.HomeState
import eu.akoos.weather.R
import eu.akoos.weather.SearchState
import eu.akoos.weather.data.City
import eu.akoos.weather.data.WidgetStyle
import eu.akoos.weather.domain.Forecast
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import eu.akoos.weather.ui.components.CityPill
import eu.akoos.weather.ui.components.Glyph
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.components.glyphFor
import eu.akoos.weather.ui.conditionLabel
import eu.akoos.weather.ui.degrees
import androidx.compose.ui.platform.LocalConfiguration
import eu.akoos.weather.ui.updatedLabel
import eu.akoos.weather.ui.components.PredictiveBack
import eu.akoos.weather.ui.theme.Tokens

private const val PILL_HEIGHT_DP = 48
private const val SLIDE_MS = 280
private const val BAR_MS = 260
private const val PREFETCH_DELAY_MS = 4000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    home: HomeState,
    search: SearchState,
    onRefresh: () -> Unit,
    onSelectCity: (Long) -> Unit,
    onRemoveCity: (Long) -> Unit,
    onMoveCity: (Long, Int) -> Unit,
    onMoveCard: (Long, Card, Int) -> Unit,
    onPlaceCards: (Long, List<Card>, Card, Boolean) -> Unit,
    onResetCards: (Long) -> Unit,
    onSetCardHidden: (Long, Card, Boolean) -> Unit,
    onQuery: (String) -> Unit,
    onAddCity: (City) -> Unit,
    onClearSearch: () -> Unit,
    onLanguage: (String) -> Unit,
    onWidgetStyle: (((WidgetStyle) -> WidgetStyle)) -> Unit,
) {
    var showSheet by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var showCities by remember { mutableStateOf(false) }
    var showRadar by remember { mutableStateOf(false) }
    var showCards by remember { mutableStateOf(false) }
    var showWidgetStyle by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    BackHandler(enabled = editing) { editing = false }
    var scrolled by remember { mutableStateOf(false) }
    var barVisible by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val support = remember { MapSupport(context) }
    val controllers = remember { mutableStateMapOf<Long, RadarController>() }
    LaunchedEffect(home.cities.map { it.id }) {
        delay(PREFETCH_DELAY_MS)
        support.prefetch(home.cities.map { it.latitude to it.longitude })
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val latest by rememberUpdatedState(home)
    val selectedIndex = home.cities.indexOfFirst { it.id == home.selected?.id }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = selectedIndex) { home.cities.size }
    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex) pagerState.animateScrollToPage(selectedIndex)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val city = latest.cities.getOrNull(page) ?: return@collect
            if (city.id != latest.selected?.id) onSelectCity(city.id)
        }
    }

    val backdrop = rememberGraphicsLayer()
    Box(Modifier.fillMaxSize().background(Tokens.bg)) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { home.cities.getOrNull(it)?.id ?: it },
            modifier = Modifier.fillMaxSize().drawWithContent {
                backdrop.record { this@drawWithContent.drawContent() }
                drawLayer(backdrop)
            },
        ) { page ->
            val city = home.cities.getOrNull(page)
            if (city != null) {
                val isCurrent = page == pagerState.settledPage
                CityPage(
                    weather = home.weather[city.id],
                    home = home,
                    isCurrent = isCurrent,
                    city = city,
                    support = support,
                    controllers = controllers,
                    top = top,
                    bottom = bottom,
                    onRefresh = onRefresh,
                    onOpenRadar = { showRadar = true },
                    editing = editing,
                    onEditing = { editing = it },
                    onPlace = { card, anchor, after -> onPlaceCards(city.id, listOf(card), anchor, after) },
                    onSetHidden = { card, hidden -> onSetCardHidden(city.id, card, hidden) },
                    onReset = { onResetCards(city.id) },
                    onOpenCities = { showSheet = true },
                    onScrolled = { scrolled = it },
                    onBarVisible = { barVisible = it },
                )
            }
        }
        val fadeAlpha by animateFloatAsState(if (scrolled) 1f else 0f, label = "statusFade")
        val editPill by animateFloatAsState(if (editing && scrolled) 1f else 0f, label = "editPill")
        if (editPill > 0f) {
            Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = Tokens.space2, top = Tokens.space2).graphicsLayer { alpha = editPill }) {
                EditActions(onReset = { home.cities.getOrNull(pagerState.currentPage)?.let { onResetCards(it.id) } }, onDone = { editing = false }, pill = true)
            }
        }
        StatusFade(Modifier.fillMaxWidth().height(top + Tokens.statusFade).graphicsLayer { alpha = fadeAlpha })
        AnimatedVisibility(
            visible = barVisible,
            enter = slideInVertically(tween(BAR_MS)) { it } + fadeIn(tween(BAR_MS)),
            exit = slideOutVertically(tween(BAR_MS)) { it } + fadeOut(tween(BAR_MS)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Box(Modifier.fillMaxWidth().height(bottom + Tokens.barHeight)) {
                BottomFade(Modifier.matchParentSize())
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = Tokens.space4, end = Tokens.space4, bottom = bottom + Tokens.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BarButton(Glyph.List, onClick = { showSheet = true })
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (home.cities.size > 1) PageDots(home.cities.size, pagerState.currentPage)
                    }
                    BarButton(Glyph.Sliders, onClick = { showSettings = true })
                }
            }
        }
        CityPill(
            name = home.selected?.name.orEmpty(),
            visible = scrolled && !pagerState.isScrollInProgress,
            backdrop = backdrop,
            onClick = { showSheet = true },
            modifier = Modifier.statusBarsPadding().padding(start = Tokens.space1, top = Tokens.space2),
        )
    }

    if (showSheet) {
        CitySheet(
            cities = home.cities,
            selectedId = home.selected?.id,
            onSelect = onSelectCity,
            onMove = onMoveCity,
            onRemove = onRemoveCity,
            onAdd = { showAdd = true },
            onAllCities = { showCities = true },
            onDismiss = { showSheet = false },
        )
    }
    SideScreen(showSettings) {
        SettingsScreen(
            cities = home.cities,
            language = home.language,
            onLanguage = onLanguage,
            onRemoveCity = onRemoveCity,
            onMoveCity = onMoveCity,
            onAddCity = { showAdd = true },
            onAllCities = { showCities = true },
            onCards = { showCards = true },
            onWidgetStyle = { showWidgetStyle = true },
            widgetStyle = home.widgetStyle,
            current = home.current,
            currentCity = home.selected?.name,
            onLicenses = { showLicenses = true },
            onClose = { showSettings = false },
        )
    }
    SideScreen(showCities) {
        CitiesScreen(
            cities = home.cities,
            onMove = onMoveCity,
            onRemove = onRemoveCity,
            onAdd = { showAdd = true },
            onClose = { showCities = false },
        )
    }
    SideScreen(showCards) {
        val city = home.selected
        if (city != null) {
            CardsScreen(
                cityName = city.name,
                layout = home.layouts[city.id] ?: CardLayout(),
                onMove = { card, offset -> onMoveCard(city.id, card, offset) },
                onSetHidden = { card, hidden -> onSetCardHidden(city.id, card, hidden) },
                onClose = { showCards = false },
            )
        }
    }
    SideScreen(showWidgetStyle) {
        WidgetStyleScreen(
            style = home.widgetStyle,
            current = home.current,
            city = home.selected?.name,
            onChange = onWidgetStyle,
            onClose = { showWidgetStyle = false },
        )
    }
    SideScreen(showLicenses) { LicensesScreen(onClose = { showLicenses = false }) }
    SideScreen(showAdd) {
        val close = {
            showAdd = false
            onClearSearch()
        }
        PredictiveBack(onBack = close, modifier = Modifier.fillMaxSize().background(Tokens.bg).statusBarsPadding().imePadding().padding(Tokens.space6)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.add_city), style = Tokens.title, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                    WeatherGlyph(
                        Glyph.Close,
                        size = 24.dp,
                        modifier = Modifier.clickable(onClick = close).padding(Tokens.space2),
                    )
                }
                Spacer(Modifier.height(Tokens.space4))
                CitySearchPanel(search, onQuery, onPick = {
                    onAddCity(it)
                    showAdd = false
                })
            }
        }
    }
    SideScreen(showRadar) {
        val controller = controllers[home.selected?.id]
        if (controller != null) {
            PredictiveBack(onBack = { showRadar = false }, modifier = Modifier.fillMaxSize().background(Tokens.bg)) {
                RadarHost(controller, interactive = true, modifier = Modifier.fillMaxSize())
                WeatherGlyph(
                    Glyph.Close,
                    size = 24.dp,
                    modifier = Modifier
                        .align(TopEnd)
                        .statusBarsPadding()
                        .padding(Tokens.space2)
                        .clip(CircleShape)
                        .background(Tokens.bg)
                        .clickable { showRadar = false }
                        .padding(Tokens.space2),
                )
            }
        }
    }
}

@Composable
private fun SideScreen(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(tween(SLIDE_MS)) { it },
        exit = slideOutHorizontally(tween(SLIDE_MS)) { it },
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityPage(
    weather: CityWeather?,
    home: HomeState,
    isCurrent: Boolean,
    city: City,
    support: MapSupport,
    controllers: MutableMap<Long, RadarController>,
    top: Dp,
    bottom: Dp,
    onRefresh: () -> Unit,
    onOpenRadar: () -> Unit,
    editing: Boolean,
    onEditing: (Boolean) -> Unit,
    onPlace: (Card, Card, Boolean) -> Unit,
    onSetHidden: (Card, Boolean) -> Unit,
    onReset: () -> Unit,
    onOpenCities: () -> Unit,
    onScrolled: (Boolean) -> Unit,
    onBarVisible: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val radar = remember(city.id) { RadarController(context, support, city.latitude, city.longitude) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(radar, lifecycle) {
        controllers[city.id] = radar
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> radar.resume()
                Lifecycle.Event.ON_PAUSE -> radar.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            controllers.remove(city.id)
            radar.destroy()
        }
    }
    LaunchedEffect(radar) { radar.focus() }
    LaunchedEffect(radar, home.radar, isCurrent) {
        home.radar?.let { radar.play(it, animate = isCurrent) { time -> radar.frameTime = time } }
    }
    val listState = rememberLazyGridState()
    val layout = (home.layouts[city.id] ?: CardLayout()).normalized()
    val shown = if (editing) layout.order else layout.visible
    val drag = remember(listState) { CardDrag(listState) }
    val wobbleDegrees = if (editing) wobble() else null
    LaunchedEffect(drag.key) {
        while (drag.key != null) {
            drag.autoScroll()
            delay(16)
        }
    }
    LaunchedEffect(isCurrent) { if (!isCurrent) listState.scrollToItem(0) }
    val scrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }
    LaunchedEffect(scrolled, isCurrent) { if (isCurrent) onScrolled(scrolled) }
    val barVisible by remember { derivedStateOf { !listState.canScrollBackward || listState.lastScrolledBackward } }
    LaunchedEffect(barVisible, isCurrent) { if (isCurrent) onBarVisible(barVisible) }
    PullToRefreshBox(
        isRefreshing = home.pulling && isCurrent,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            GridCells.Fixed(2),
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = Tokens.space4,
                end = Tokens.space4,
                top = top + Tokens.space2,
                bottom = bottom + Tokens.space6,
            ),
            verticalArrangement = Arrangement.spacedBy(Tokens.space4),
            horizontalArrangement = Arrangement.spacedBy(Tokens.space3),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.height(PILL_HEIGHT_DP.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        city.name,
                        style = Tokens.title.copy(fontWeight = FontWeight.Medium),
                        color = Tokens.fgPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).then(if (editing) Modifier else Modifier.clickable(onClick = onOpenCities)),
                    )
                    if (editing) EditActions(onReset = onReset, onDone = { onEditing(false) })
                }
            }
            if (weather == null) {
                if (home.refreshFailed && isCurrent) {
                    item(span = { GridItemSpan(maxLineSpan) }) { Text(stringResource(R.string.no_data), style = Tokens.body, color = Tokens.fgMuted) }
                } else {
                    item(span = { GridItemSpan(maxLineSpan) }) { HomeSkeleton() }
                }
            } else {
                val forecast = weather.forecast
                item(span = { GridItemSpan(maxLineSpan) }) { CurrentBlock(forecast, weather.fetchedAtMillis, home.refreshFailed && isCurrent) }
                shown.forEachIndexed { index, card ->
                    item(key = card.name, span = { GridItemSpan(if (card.isTile) 1 else maxLineSpan) }) {
                        EditableCard(
                            card = card,
                            editing = editing,
                            hidden = card in layout.hidden,
                            drag = drag,
                            wobbleDegrees = wobbleDegrees,
                            sign = if (index % 2 == 0) 1f else -1f,
                            onStartEditing = { onEditing(true) },
                            onDrag = { amount -> drag.drag(amount, layout.order, onPlace) },
                            onToggleHidden = { onSetHidden(card, card !in layout.hidden) },
                            modifier = if (drag.key == card.name) Modifier else Modifier.animateItem(),
                        ) {
                            when (card) {
                                Card.Hourly -> HourlyCard(forecast)
                                Card.Daily -> DailyCard(forecast.daily, forecast.current.time.toLocalDate())
                                Card.Radar -> RadarCard(radar, onOpen = { if (!editing) onOpenRadar() })
                                else -> DetailTile(forecast.current, card)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentBlock(forecast: Forecast, fetchedAtMillis: Long, refreshFailed: Boolean) {
    val current = forecast.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(current.temperature.degrees(), style = Tokens.display, color = Tokens.fgPrimary)
            Spacer(Modifier.width(Tokens.space6))
            WeatherGlyph(glyphFor(current.condition, current.isDay), size = 32.dp)
            Spacer(Modifier.width(Tokens.space3))
            Text(conditionLabel(current.condition, current.isDay), style = Tokens.title, color = Tokens.fgPrimary)
        }
        Spacer(Modifier.height(Tokens.space2))
        Text(
            stringResource(R.string.feels_like, current.feelsLike.degrees()),
            style = Tokens.body,
            color = Tokens.fgPrimary,
        )
        Text(
            stringResource(R.string.updated, fetchedAtMillis.updatedLabel(LocalConfiguration.current.locales[0])),
            style = Tokens.caption,
            color = Tokens.fgMuted,
        )
        if (refreshFailed) {
            Text(stringResource(R.string.refresh_failed), style = Tokens.caption, color = Tokens.fgMuted)
        }
    }
}

@Composable
private fun EditActions(onReset: () -> Unit, onDone: () -> Unit, pill: Boolean = false) {
    Row(
        Modifier
            .then(if (pill) Modifier.clip(CircleShape).background(Tokens.surface) else Modifier)
            .padding(horizontal = if (pill) Tokens.space2 else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.reset_layout), style = Tokens.body, color = Tokens.fgMuted, modifier = Modifier.clickable(onClick = onReset).padding(Tokens.space2))
        Text(stringResource(R.string.done), style = Tokens.body, color = Tokens.accent, modifier = Modifier.clickable(onClick = onDone).padding(Tokens.space2))
    }
}
