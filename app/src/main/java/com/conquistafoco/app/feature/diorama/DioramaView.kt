package com.conquistafoco.app.feature.diorama

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.conquistafoco.app.core.assets.MascotState
import com.conquistafoco.app.core.assets.AssetCatalog
import com.conquistafoco.app.core.assets.InteractivePropType
import com.conquistafoco.app.R
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun DioramaView(
    mascotState: MascotState,
    focusMode: String?,
    assetCatalog: AssetCatalog,
    showFindCapi: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var cameraX by remember { mutableFloatStateOf(0f) }
    var viewportWidth by remember { mutableFloatStateOf(1f) }
    var viewportHeight by remember { mutableFloatStateOf(1f) }
    val scene = InitialDioramaScene
    val backdrop = ImageBitmap.imageResource(R.drawable.diorama_base_v1)
    var reaction by remember { androidx.compose.runtime.mutableStateOf<MascotState?>(null) }
    val timeline = remember(mascotState, focusMode, reaction) {
        CapiAnimation.timeline(reaction ?: mascotState, if (reaction == null) focusMode else null)
    }
    val frame by produceState(initialValue = timeline.first(), timeline) {
        var index = 0
        while (isActive) {
            value = timeline[index]
            delay(timeline[index].durationMillis)
            index = (index + 1) % timeline.size
        }
    }
    val mascotImage = assetCatalog.mascot(frame.state).drawableResId?.let { ImageBitmap.imageResource(it) }
    val spriteSheet = when (frame.state) {
        MascotState.WALK -> ImageBitmap.imageResource(
            if (focusMode == "pond") R.drawable.capi_pond_walk_sheet else R.drawable.capi_walk_sheet,
        )
        MascotState.LIE_DOWN -> ImageBitmap.imageResource(R.drawable.capi_lie_down_sheet)
        MascotState.SLEEP_LOOP -> ImageBitmap.imageResource(R.drawable.capi_sleep_loop_sheet)
        MascotState.ENTER_POND -> ImageBitmap.imageResource(R.drawable.capi_enter_pond_sheet)
        MascotState.SWIM_LOOP -> ImageBitmap.imageResource(R.drawable.capi_float_loop_sheet)
        else -> null
    }
    val spriteFrameCount = when (frame.state) {
        MascotState.ENTER_POND -> 10
        MascotState.SWIM_LOOP -> 16
        else -> 12
    }
    val spriteFrameIndex by produceState(initialValue = 0, frame.state) {
        var index = 0
        while (isActive) {
            value = index
            delay(167)
            index = (index + 1) % spriteFrameCount
        }
    }
    val bedImage = assetCatalog.interactiveProp(InteractivePropType.BED, "basic").drawableResId?.let { ImageBitmap.imageResource(it) }
    val pondImage = assetCatalog.interactiveProp(InteractivePropType.POND, "basic").drawableResId?.let { ImageBitmap.imageResource(it) }
    val worldWidth = DioramaLayout.worldWidth(viewportWidth, viewportHeight, backdrop.width, backdrop.height)
    val capiX = if (focusMode == "bed") scene.bedAnchor.x else if (focusMode == "pond") scene.pondApproach.x else .10f
    val animatedXOffset by animateFloatAsState(frame.xOffset, tween(700, easing = FastOutSlowInEasing), label = "capi walk")
    val infiniteTransition = rememberInfiniteTransition(label = "capi life")
    val breathe by infiniteTransition.animateFloat(
        initialValue = .985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(tween(1_100), RepeatMode.Reverse),
        label = "capi breathe",
    )
    val bob by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "capi bob",
    )
    val scope = rememberCoroutineScope()
    LaunchedEffect(capiX, animatedXOffset, viewportWidth, viewportHeight) {
        if (focusMode != null) cameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth)
    }
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .onSizeChanged {
                    viewportWidth = it.width.toFloat()
                    viewportHeight = it.height.toFloat()
                }
                .pointerInput(worldWidth, viewportWidth) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        cameraX = DioramaCamera.clampX(cameraX - dragAmount.x, worldWidth, viewportWidth)
                    }
                }
                .pointerInput(focusMode) {
                    detectTapGestures { tap ->
                        val capiScreenX = (capiX + animatedXOffset) * worldWidth - cameraX
                        if (focusMode == null && kotlin.math.abs(tap.x - capiScreenX) < size.width * .16f) {
                            scope.launch {
                                reaction = MascotState.HAPPY
                                delay(1_200)
                                reaction = null
                            }
                        }
                    }
                },
        ) {
            val world = DioramaLayout.worldWidth(size.width, size.height, backdrop.width, backdrop.height)
            drawImage(
                image = backdrop,
                dstOffset = IntOffset(-cameraX.roundToInt(), 0),
                dstSize = IntSize(world.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            bedImage?.let { image ->
                val width = size.width * .30f
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromBaseline(size.height * .83f, height)
                drawImage(image, dstOffset = IntOffset((scene.bedAnchor.x * world - cameraX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            pondImage?.let { image ->
                val width = size.width * .52f
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromBaseline(size.height * .87f, height)
                drawImage(image, dstOffset = IntOffset((scene.pondApproach.x * world - cameraX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            mascotImage?.let { fallbackImage ->
                val image = spriteSheet ?: fallbackImage
                val usesSheet = spriteSheet != null
                val sheetRows = (spriteFrameCount + 3) / 4
                val sourceWidth = if (usesSheet) image.width / 4 else image.width
                val sourceHeight = if (usesSheet) image.height / sheetRows else image.height
                val referenceHeight = if (usesSheet) (sourceHeight - 28).toFloat() else DioramaLayout.MASCOT_REFERENCE_HEIGHT_PX
                val spriteScale = size.height * .13f / referenceHeight * breathe
                val width = sourceWidth * spriteScale
                val height = sourceHeight * spriteScale
                val baselineY = when (focusMode) {
                    "pond" -> size.height * .835f
                    "bed" -> size.height * .79f
                    else -> size.height * .80f
                }
                val centerX = (capiX + animatedXOffset) * world - cameraX
                drawOval(
                    color = Color.Black.copy(alpha = .16f),
                    topLeft = Offset(centerX - width * .34f, baselineY - height * .05f),
                    size = androidx.compose.ui.geometry.Size(width * .68f, height * .12f),
                )
                val top = DioramaLayout.topFromBaseline(baselineY, height) + bob
                if (usesSheet) {
                    drawImage(
                        image = image,
                        srcOffset = IntOffset((spriteFrameIndex % 4) * sourceWidth, (spriteFrameIndex / 4) * sourceHeight),
                        srcSize = IntSize(sourceWidth, sourceHeight),
                        dstOffset = IntOffset((centerX - width / 2).roundToInt(), top.roundToInt()),
                        dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                        filterQuality = FilterQuality.None,
                    )
                } else {
                    drawImage(image, dstOffset = IntOffset((centerX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
                }
            }
        }
        if (showFindCapi) {
            Button(
                onClick = { cameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth) },
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 24.dp, vertical = 12.dp),
            ) { Text("Encontrar Capi", style = MaterialTheme.typography.labelSmall) }
        }
    }
}
