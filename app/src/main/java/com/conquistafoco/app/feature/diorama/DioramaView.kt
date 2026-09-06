package com.conquistafoco.app.feature.diorama

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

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
    val skyAsset = assetCatalog.environment("sky_forest")
    val wallAsset = assetCatalog.environment("wall_basic")
    val groundAsset = assetCatalog.environment("ground_grass")
    val skyImage = ImageBitmap.imageResource(requireNotNull(skyAsset.drawableResId))
    val wallImage = ImageBitmap.imageResource(requireNotNull(wallAsset.drawableResId))
    val groundImage = ImageBitmap.imageResource(requireNotNull(groundAsset.drawableResId))
    val timeline = remember(mascotState, focusMode) { CapiAnimation.timeline(mascotState, focusMode) }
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
        MascotState.IDLE -> ImageBitmap.imageResource(R.drawable.capi_idle_sheet)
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
        MascotState.IDLE -> 40
        MascotState.ENTER_POND -> 18
        MascotState.SWIM_LOOP -> 16
        else -> 12
    }
    val spriteFrameMillis = when (frame.state) {
        MascotState.IDLE, MascotState.SWIM_LOOP -> 250L
        else -> 167L
    }
    var spriteFrameIndex by remember(frame.state, spriteFrameCount) { mutableIntStateOf(0) }
    LaunchedEffect(frame.state, spriteFrameCount, spriteFrameMillis) {
        while (isActive) {
            delay(spriteFrameMillis)
            spriteFrameIndex = (spriteFrameIndex + 1) % spriteFrameCount
        }
    }
    val bedAsset = assetCatalog.interactiveProp(InteractivePropType.BED, "garden")
    val bedImage = bedAsset.drawableResId?.let { ImageBitmap.imageResource(it) }
    val pondAsset = assetCatalog.interactiveProp(InteractivePropType.POND, CapiAnimation.pondVariant(frame.state, spriteFrameIndex))
    val pondImage = pondAsset.drawableResId?.let { ImageBitmap.imageResource(it) }
    val worldWidth = DioramaLayout.worldWidth(viewportWidth, viewportHeight, skyImage.width, skyImage.height)
    val capiX = if (focusMode == "bed") scene.bedAnchor.x else if (focusMode == "pond") scene.pondApproach.x else .10f
    val targetXOffset = if (focusMode == "pond" && frame.state == MascotState.ENTER_POND) {
        CapiAnimation.pondEntryOffset(spriteFrameIndex)
    } else {
        frame.xOffset
    }
    val animatedXOffset by animateFloatAsState(
        targetXOffset,
        when {
            frame.snapPosition -> snap()
            frame.state == MascotState.ENTER_POND -> tween(spriteFrameMillis.toInt(), easing = LinearEasing)
            else -> tween(
                frame.movementDurationMillis ?: frame.durationMillis.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                easing = LinearEasing,
            )
        },
        label = "capi grounded walk",
    )
    val targetBaselineRatio = when {
        focusMode == "bed" -> DioramaLayout.BED_MASCOT_BASELINE
        focusMode == "pond" && frame.state == MascotState.ENTER_POND -> {
            val settleProgress = CapiAnimation.pondSettleProgress(spriteFrameIndex)
            DioramaLayout.POND_ENTRY_BASELINE +
                (DioramaLayout.POND_MASCOT_BASELINE - DioramaLayout.POND_ENTRY_BASELINE) * settleProgress
        }
        focusMode == "pond" && frame.state in setOf(MascotState.SWIM_LOOP, MascotState.EXIT_POND) ->
            DioramaLayout.POND_MASCOT_BASELINE
        focusMode == "pond" -> DioramaLayout.POND_ENTRY_BASELINE
        else -> DioramaLayout.IDLE_MASCOT_BASELINE
    }
    val animatedBaselineRatio by animateFloatAsState(
        targetBaselineRatio,
        tween(
            if (frame.state == MascotState.ENTER_POND) spriteFrameMillis.toInt() else 350,
            easing = LinearEasing,
        ),
        label = "capi vertical action transition",
    )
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
                },
        ) {
            val world = DioramaLayout.worldWidth(size.width, size.height, skyImage.width, skyImage.height)
            val skyHeight = world * skyImage.height / skyImage.width
            drawImage(
                image = skyImage,
                dstOffset = IntOffset(-cameraX.roundToInt(), 0),
                dstSize = IntSize(world.roundToInt(), skyHeight.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            val wallHeight = world * wallImage.height / wallImage.width
            drawImage(
                image = wallImage,
                dstOffset = IntOffset(-cameraX.roundToInt(), 0),
                dstSize = IntSize(world.roundToInt(), wallHeight.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            val groundHeight = world * groundImage.height / groundImage.width
            drawImage(
                image = groundImage,
                dstOffset = IntOffset(-cameraX.roundToInt(), (size.height * .50f).roundToInt()),
                dstSize = IntSize(world.roundToInt(), groundHeight.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            bedImage?.let { image ->
                val width = size.width * bedAsset.defaultScale
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromCenter(size.height * DioramaLayout.PROP_CENTER_Y, height)
                drawImage(image, dstOffset = IntOffset((scene.bedAnchor.x * world - cameraX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            pondImage?.let { image ->
                val width = size.width * pondAsset.defaultScale
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromCenter(size.height * DioramaLayout.PROP_CENTER_Y, height)
                drawImage(image, dstOffset = IntOffset((scene.pondApproach.x * world - cameraX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            mascotImage?.let { fallbackImage ->
                val image = spriteSheet ?: fallbackImage
                val usesSheet = spriteSheet != null
                val sheetRows = (spriteFrameCount + 3) / 4
                val sourceWidth = if (usesSheet) image.width / 4 else image.width
                val sourceHeight = if (usesSheet) image.height / sheetRows else image.height
                val referenceHeight = if (usesSheet) {
                    when (frame.state) {
                        MascotState.IDLE -> (sourceHeight - 28).toFloat()
                        MascotState.WALK -> if (focusMode == "pond") 478f else 452f
                        MascotState.LIE_DOWN, MascotState.SLEEP_LOOP -> 452f
                        MascotState.ENTER_POND, MascotState.SWIM_LOOP -> 478f
                        else -> (sourceHeight - 28).toFloat()
                    }
                } else DioramaLayout.MASCOT_REFERENCE_HEIGHT_PX
                val spriteScale = size.height * .13f / referenceHeight
                val width = sourceWidth * spriteScale
                val height = sourceHeight * spriteScale
                val baselineY = size.height * animatedBaselineRatio
                val centerX = (capiX + animatedXOffset) * world - cameraX
                val top = DioramaLayout.topFromBaseline(baselineY, height)
                withTransform({
                    if (frame.facingLeft) {
                        scale(-1f, 1f, Offset(centerX, top + height / 2f))
                    }
                }) {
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
            if (CapiAnimation.showsBedForeground(frame.state)) {
                bedImage?.let { image ->
                    val width = size.width * bedAsset.defaultScale
                    val height = width * image.height / image.width
                    val left = scene.bedAnchor.x * world - cameraX - width / 2
                    val top = DioramaLayout.topFromCenter(size.height * DioramaLayout.PROP_CENTER_Y, height)
                    clipRect(top = top + height * DioramaLayout.BED_FOREGROUND_START_RATIO) {
                        drawImage(
                            image,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                            filterQuality = FilterQuality.None,
                        )
                    }
                }
            }
            if (CapiAnimation.showsPondForeground(frame.state, spriteFrameIndex)) {
                pondImage?.let { image ->
                    val width = size.width * pondAsset.defaultScale
                    val height = width * image.height / image.width
                    val left = scene.pondApproach.x * world - cameraX - width / 2
                    val top = DioramaLayout.topFromCenter(size.height * DioramaLayout.PROP_CENTER_Y, height)
                    clipRect(top = top + height * DioramaLayout.POND_FOREGROUND_START_RATIO) {
                        drawImage(
                            image,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                            filterQuality = FilterQuality.None,
                        )
                    }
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
