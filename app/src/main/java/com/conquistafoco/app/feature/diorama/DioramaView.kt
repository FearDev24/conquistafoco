package com.conquistafoco.app.feature.diorama

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.animation.core.animate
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
    val lawnTextureImage = ImageBitmap.imageResource(R.drawable.garden_lawn_texture_v3)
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
    val capiX = if (focusMode == "bed") scene.bedAnchor.x else if (focusMode == "pond") scene.pondApproach.x else scene.idleAnchor.x
    val targetXOffset = if (focusMode == "pond" && frame.state == MascotState.ENTER_POND) {
        CapiAnimation.pondEntryOffset(spriteFrameIndex)
    } else {
        frame.xOffset
    }
    val targetCapiX = capiX + targetXOffset
    val animatedCapiX by animateFloatAsState(
        targetCapiX,
        when {
            frame.snapPosition -> snap()
            frame.state == MascotState.ENTER_POND -> tween(spriteFrameMillis.toInt(), easing = LinearEasing)
            else -> tween(
                frame.movementDurationMillis ?: frame.durationMillis.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                easing = LinearEasing,
            )
        },
        label = "capi world position",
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
    LaunchedEffect(focusMode, capiX, viewportWidth, viewportHeight, worldWidth) {
        val targetCameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth)
        if (focusMode == null) {
            cameraX = targetCameraX
        } else {
            animate(
                initialValue = cameraX,
                targetValue = targetCameraX,
                animationSpec = tween(
                    (CapiAnimation.APPROACH_LEAD_IN_MILLIS + CapiAnimation.APPROACH_WALK_MILLIS).toInt(),
                    easing = LinearEasing,
                ),
            ) { value, _ -> cameraX = value }
        }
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
            val unit = world / 2f
            val sceneHeight = unit * 2f
            val sceneTop = size.height * .06f
            // A shared width-based stage keeps objects stable on tall phones.
            // The backdrop has its own distant plane, with the forest behind the wall only.
            drawRect(Brush.verticalGradient(listOf(Color(0xFFBAD7C0), Color(0xFF69866A), Color(0xFF345446))))
            val skyHeight = world * skyImage.height / skyImage.width
            drawImage(
                image = skyImage,
                dstOffset = IntOffset(-cameraX.roundToInt(), (sceneTop - unit * .20f).roundToInt()),
                dstSize = IntSize(world.roundToInt(), skyHeight.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            val wallHeight = world * wallImage.height / wallImage.width
            drawImage(
                image = wallImage,
                dstOffset = IntOffset(-cameraX.roundToInt(), (sceneTop + unit * .12f).roundToInt()),
                dstSize = IntSize(world.roundToInt(), wallHeight.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            val groundHeight = world * groundImage.height / groundImage.width
            val groundTop = sceneTop + unit * .62f
            val lawnBlendTop = groundTop + groundHeight * .43f
            val lawnBlendBottom = groundTop + groundHeight * .64f
            val lawnHeight = world * lawnTextureImage.height / lawnTextureImage.width
            val lawnOffset = IntOffset(-cameraX.roundToInt(), lawnBlendTop.roundToInt())
            val lawnSize = IntSize(world.roundToInt(), lawnHeight.roundToInt())
            clipRect(bottom = lawnBlendBottom) {
                drawImage(
                    image = groundImage,
                    dstOffset = IntOffset(-cameraX.roundToInt(), groundTop.roundToInt()),
                    dstSize = IntSize(world.roundToInt(), groundHeight.roundToInt()),
                    filterQuality = FilterQuality.None,
                )
            }
            // Mescla os dois gramados em faixas estreitas para não formar uma linha de corte.
            val blendBands = 12
            val blendBandHeight = (lawnBlendBottom - lawnBlendTop) / blendBands
            repeat(blendBands) { index ->
                val bandTop = lawnBlendTop + blendBandHeight * index
                val bandBottom = bandTop + blendBandHeight
                val progress = (index + 1f) / blendBands
                val alpha = progress * progress * (3f - 2f * progress)
                clipRect(top = bandTop, bottom = bandBottom) {
                    drawImage(
                        image = lawnTextureImage,
                        dstOffset = lawnOffset,
                        dstSize = lawnSize,
                        alpha = alpha,
                        filterQuality = FilterQuality.None,
                    )
                }
            }
            clipRect(top = lawnBlendBottom) {
                drawImage(
                    image = lawnTextureImage,
                    dstOffset = lawnOffset,
                    dstSize = lawnSize,
                    filterQuality = FilterQuality.None,
                )
            }
            bedImage?.let { image ->
                val width = unit * .65f * bedAsset.defaultScale
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromCenter(sceneTop + sceneHeight * DioramaLayout.PROP_CENTER_Y, height)
                val centerX = scene.bedAnchor.x * world - cameraX
                drawOval(
                    color = Color(0x241B3A22),
                    topLeft = Offset(centerX - width * .34f, top + height * .72f),
                    size = Size(width * .68f, height * .13f),
                )
                drawImage(image, dstOffset = IntOffset((scene.bedAnchor.x * world - cameraX - width / 2).roundToInt(), top.roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            pondImage?.let { image ->
                val width = unit * .65f * pondAsset.defaultScale
                val height = width * image.height / image.width
                val top = DioramaLayout.topFromCenter(sceneTop + sceneHeight * DioramaLayout.PROP_CENTER_Y, height)
                val centerX = scene.pondApproach.x * world - cameraX
                drawOval(
                    color = Color(0x201B3A22),
                    topLeft = Offset(centerX - width * .36f, top + height * .73f),
                    size = Size(width * .72f, height * .12f),
                )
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
                val spriteScale = sceneHeight * .13f / referenceHeight
                val width = sourceWidth * spriteScale
                val height = sourceHeight * spriteScale
                val baselineY = sceneTop + sceneHeight * animatedBaselineRatio
                val centerX = animatedCapiX * world - cameraX
                val top = DioramaLayout.topFromBaseline(baselineY, height)
                if (frame.state == MascotState.IDLE || frame.state == MascotState.WALK) {
                    drawOval(
                        color = Color(0x261B3A22),
                        topLeft = Offset(centerX - width * .27f, baselineY - sceneHeight * .008f),
                        size = Size(width * .54f, sceneHeight * .016f),
                    )
                }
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
                    val width = unit * .65f * bedAsset.defaultScale
                    val height = width * image.height / image.width
                    val left = scene.bedAnchor.x * world - cameraX - width / 2
                    val top = DioramaLayout.topFromCenter(sceneTop + sceneHeight * DioramaLayout.PROP_CENTER_Y, height)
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
                    val width = unit * .65f * pondAsset.defaultScale
                    val height = width * image.height / image.width
                    val left = scene.pondApproach.x * world - cameraX - width / 2
                    val top = DioramaLayout.topFromCenter(sceneTop + sceneHeight * DioramaLayout.PROP_CENTER_Y, height)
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
    }
}
