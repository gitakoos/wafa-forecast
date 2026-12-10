// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import eu.akoos.weather.R
import eu.akoos.weather.data.RadarFrames
import eu.akoos.weather.domain.Country
import eu.akoos.weather.domain.LatLon
import eu.akoos.weather.domain.bounds
import eu.akoos.weather.domain.countryAt
import eu.akoos.weather.domain.fitZoom
import eu.akoos.weather.domain.parseCountries
import eu.akoos.weather.domain.ringAt
import kotlinx.coroutines.suspendCancellableCoroutine
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.tileprovider.modules.SqlTileWriter
import org.osmdroid.util.BoundingBox
import kotlin.coroutines.resume
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import eu.akoos.weather.ui.components.WeatherCard
import eu.akoos.weather.ui.epochSecondsHourMinute
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import eu.akoos.weather.ui.theme.Tokens
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.TilesOverlay

private const val CARD_HEIGHT_DP = 340
private const val FRAME_MS = 600L
private const val LAST_FRAME_MS = 1800L
private const val PRELOAD_MS = 2500L
private const val START_ZOOM = 6.0
private const val MAX_ZOOM = 7.0
private const val MIN_ZOOM = 4.0
private const val BORDER_WIDTH = 3f
private const val BORDER_ALPHA = 0.85f
private const val WIDE_COUNTRY_ZOOM = 5.0
private const val VIEW_TILES_WIDE = 2.5
private const val VIEW_TILES_TALL = 2.5
private val DefaultCenter = GeoPoint(47.2, 19.5)
private val Invisible = ColorMatrixColorFilter(
    ColorMatrix(floatArrayOf(1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
)

private val DarkBaseMap = EsriTileSource("EsriDarkGrayBase", "Canvas/World_Dark_Gray_Base")
private val LabelsMap = EsriTileSource("EsriDarkGrayReference", "Canvas/World_Dark_Gray_Reference")

class MapFocus(val country: Country?, val center: GeoPoint, val zoom: Double) {
    fun box(): BoundingBox {
        val tile = 360.0 / 2.0.pow(zoom)
        return BoundingBox(
            center.latitude + tile * VIEW_TILES_TALL, center.longitude + tile * VIEW_TILES_WIDE,
            center.latitude - tile * VIEW_TILES_TALL, center.longitude - tile * VIEW_TILES_WIDE,
        )
    }
}

class MapSupport(private val context: Context) {
    private val countries: Deferred<List<Country>> = CoroutineScope(Dispatchers.Default).async {
        parseCountries(context.resources.openRawResource(R.raw.country_borders).bufferedReader().use { it.readText() })
    }

    suspend fun viewFor(latitude: Double, longitude: Double): MapFocus {
        val all = countries.await()
        val country = all.countryAt(latitude, longitude)
        val ring = country?.ringAt(latitude, longitude)
        val bounds = ring?.bounds()
        val fit = bounds?.let { fitZoom(it) } ?: START_ZOOM
        val center = if (bounds == null || fit < WIDE_COUNTRY_ZOOM) GeoPoint(latitude, longitude) else GeoPoint(bounds.centerLat, bounds.centerLon)
        return MapFocus(country, center, fit.coerceIn(MIN_ZOOM, MAX_ZOOM))
    }

    suspend fun prefetch(places: List<Pair<Double, Double>>) {
        for ((latitude, longitude) in places) {
            val view = viewFor(latitude, longitude)
            for (source in listOf(DarkBaseMap, LabelsMap)) {
                download(source, view.box(), floor(view.zoom).toInt(), ceil(view.zoom).toInt())
            }
        }
    }

    private suspend fun download(source: OnlineTileSourceBase, box: BoundingBox, low: Int, high: Int) =
        suspendCancellableCoroutine { continuation ->
            val manager = CacheManager(source, SqlTileWriter(), low, high)
            val finish = { if (continuation.isActive) continuation.resume(Unit) }
            val task = manager.downloadAreaAsyncNoUI(
                context, box, low, high,
                object : CacheManager.CacheManagerCallback {
                    override fun onTaskComplete() = finish()
                    override fun onTaskFailed(errors: Int) = finish()
                    override fun updateProgress(progress: Int, currentZoomLevel: Int, zoomMin: Int, zoomMax: Int) = Unit
                    override fun downloadStarted() = Unit
                    override fun setPossibleTilesInArea(total: Int) = Unit
                },
            )
            continuation.invokeOnCancellation { task.cancel(true) }
        }
}

class RadarController(
    private val context: Context,
    private val support: MapSupport,
    private val latitude: Double,
    private val longitude: Double,
) {
    private val mapView = createMap(context)
    private var overlays: List<TilesOverlay> = emptyList()
    private var cardHost: FrameLayout? = null
    private var currentHost: FrameLayout? = null
    private var borders: List<Polygon> = emptyList()
    private var destroyed = false
    private var targetCenter = GeoPoint(latitude, longitude)
    private var targetZoom = START_ZOOM
    var frameTime by mutableStateOf<Long?>(null)

    init {
        resetView()
    }

    fun attach(container: FrameLayout, interactive: Boolean) {
        if (!interactive) cardHost = container
        (mapView.parent as? ViewGroup)?.removeView(mapView)
        container.addView(mapView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        currentHost = container
        mapView.setMultiTouchControls(interactive)
        if (!interactive) resetView()
    }

    fun release(container: FrameLayout) {
        if (cardHost === container) cardHost = null
        if (currentHost !== container) return
        container.removeView(mapView)
        currentHost = null
        cardHost?.let { attach(it, interactive = false) }
    }

    fun resume() = mapView.onResume()

    fun pause() = mapView.onPause()

    fun destroy() {
        destroyed = true
        mapView.onDetach()
    }

    suspend fun play(data: RadarFrames, animate: Boolean, onFrame: (Long) -> Unit) {
        if (data.frames.isEmpty()) return
        val frameOverlays = data.frames.map { radarOverlay(context, data.host, it.path) }
        overlays = frameOverlays
        try {
            onFrame(data.frames.last().epochSeconds)
            if (!animate) {
                attachOnly(setOf(frameOverlays.lastIndex), shown = frameOverlays.lastIndex)
                awaitCancellation()
            }
            frameOverlays.forEachIndexed { i, _ ->
                attachOnly(setOf(i, frameOverlays.lastIndex), shown = frameOverlays.lastIndex, keep = (0..i).toSet())
                delay(PRELOAD_MS / frameOverlays.size)
            }
            var index = 0
            while (true) {
                attachOnly(setOf(index, (index + 1) % frameOverlays.size), shown = index)
                onFrame(data.frames[index].epochSeconds)
                delay(if (index == frameOverlays.lastIndex) LAST_FRAME_MS else FRAME_MS)
                index = (index + 1) % frameOverlays.size
            }
        } finally {
            mapView.overlays.removeAll(frameOverlays.toSet())
            frameOverlays.forEach { it.onDetach(mapView) }
            overlays = emptyList()
        }
    }

    private fun attachOnly(wanted: Set<Int>, shown: Int, keep: Set<Int> = emptySet()) {
        overlays.forEachIndexed { i, overlay ->
            val attached = overlay in mapView.overlays
            if ((i in wanted || i in keep) && !attached) mapView.overlays.add(0, overlay)
            if (i !in wanted && i !in keep && attached) mapView.overlays.remove(overlay)
            overlay.setColorFilter(if (i == shown) null else Invisible)
        }
        mapView.invalidate()
    }

    suspend fun focus() {
        val view = support.viewFor(latitude, longitude)
        if (destroyed) return
        targetZoom = view.zoom
        targetCenter = view.center
        mapView.overlays.removeAll(borders.toSet())
        borders = view.country?.rings.orEmpty().map { borderOverlay(it) }
        mapView.overlays.addAll(borders)
        resetView()
    }

    private fun resetView() {
        mapView.controller.setZoom(targetZoom)
        mapView.controller.setCenter(targetCenter)
        mapView.invalidate()
    }
}

@Composable
fun RadarCard(controller: RadarController, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    WeatherCard(
        modifier,
        label = stringResource(R.string.radar_title),
        trailing = controller.frameTime?.epochSecondsHourMinute(),
    ) {
        Box(Modifier.fillMaxWidth().height(CARD_HEIGHT_DP.dp).clip(RoundedCornerShape(Tokens.space3))) {
            RadarHost(controller, interactive = false, modifier = Modifier.fillMaxWidth().height(CARD_HEIGHT_DP.dp))
            Box(Modifier.fillMaxWidth().height(CARD_HEIGHT_DP.dp).clickable(onClick = onOpen))
        }
        Text(
            stringResource(R.string.radar_attribution),
            style = Tokens.caption,
            color = Tokens.fgMuted,
            modifier = Modifier.padding(top = Tokens.space2),
        )
    }
}

@Composable
fun RadarHost(controller: RadarController, interactive: Boolean, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> FrameLayout(context).also { controller.attach(it, interactive) } },
        modifier = modifier,
        onRelease = { controller.release(it as FrameLayout) },
    )
}

private fun createMap(context: Context): MapView = MapView(context).apply {
    setDestroyMode(false)
    setTileSource(DarkBaseMap)
    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
    minZoomLevel = MIN_ZOOM
    maxZoomLevel = MAX_ZOOM
    isHorizontalMapRepetitionEnabled = false
    isVerticalMapRepetitionEnabled = false
    controller.setZoom(START_ZOOM)
    controller.setCenter(DefaultCenter)
    overlayManager.tilesOverlay.loadingBackgroundColor = AndroidColor.BLACK
    overlayManager.tilesOverlay.loadingLineColor = AndroidColor.BLACK
    setBackgroundColor(AndroidColor.BLACK)
    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    overlays.add(transparentOverlay(context, LabelsMap))
}

private fun borderOverlay(ring: List<LatLon>): Polygon = Polygon().apply {
    points = ring.map { GeoPoint(it.latitude, it.longitude) }
    fillPaint.color = AndroidColor.TRANSPARENT
    outlinePaint.color = Tokens.fgPrimary.copy(alpha = BORDER_ALPHA).toArgb()
    outlinePaint.strokeWidth = BORDER_WIDTH
    infoWindow = null
}

private fun radarOverlay(context: Context, host: String, path: String): TilesOverlay =
    transparentOverlay(context, RadarTileSource(host, path))

private fun transparentOverlay(context: Context, source: OnlineTileSourceBase): TilesOverlay =
    TilesOverlay(MapTileProviderBasic(context, source), context).apply {
        loadingBackgroundColor = AndroidColor.TRANSPARENT
        loadingLineColor = AndroidColor.TRANSPARENT
    }

private class EsriTileSource(name: String, service: String) : OnlineTileSourceBase(
    name, 0, 16, 256, ".png",
    arrayOf("https://services.arcgisonline.com/ArcGIS/rest/services/$service/MapServer/tile/"),
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        return "$baseUrl$z/$y/$x"
    }
}

private class RadarTileSource(private val host: String, private val path: String) :
    OnlineTileSourceBase("RV" + path.substringAfterLast('/'), 0, 7, 256, ".png", arrayOf(host)) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        return "$host$path/256/$z/$x/$y/2/1_1.png"
    }
}
