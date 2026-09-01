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
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

@Composable
fun DioramaView(
    mascotState: MascotState,
    focusMode: String?,
    assetCatalog: AssetCatalog,
    modifier: Modifier = Modifier,
) {
    var cameraX by remember { mutableFloatStateOf(0f) }
    var viewportWidth by remember { mutableFloatStateOf(1f) }
    val scene = InitialDioramaScene
    val backdrop = ImageBitmap.imageResource(R.drawable.diorama_base_v1)
    val mascotImage = assetCatalog.mascot(mascotState).drawableResId?.let { ImageBitmap.imageResource(it) }
    val bedImage = assetCatalog.interactiveProp(InteractivePropType.BED, "basic").drawableResId?.let { ImageBitmap.imageResource(it) }
    val pondImage = assetCatalog.interactiveProp(InteractivePropType.POND, "basic").drawableResId?.let { ImageBitmap.imageResource(it) }
    val worldWidth = viewportWidth * scene.worldWidthInViewports
    val capiX = if (focusMode == "bed") scene.bedAnchor.x else if (focusMode == "pond") scene.pondApproach.x else .25f
    LaunchedEffect(capiX, viewportWidth) {
        if (focusMode != null) cameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth)
    }
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .onSizeChanged { viewportWidth = it.width.toFloat() }
                .pointerInput(worldWidth, viewportWidth) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        cameraX = DioramaCamera.clampX(cameraX - dragAmount.x, worldWidth, viewportWidth)
                    }
                },
        ) {
            val world = max(size.width * scene.worldWidthInViewports, 1f)
            drawImage(
                image = backdrop,
                dstOffset = IntOffset(-cameraX.roundToInt(), 0),
                dstSize = IntSize(world.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.None,
            )
            bedImage?.let { image ->
                val width = size.width * .34f
                val height = width * image.height / image.width
                drawImage(image, dstOffset = IntOffset((scene.bedAnchor.x * world - cameraX - width / 2).roundToInt(), (size.height * .57f - height / 2).roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            pondImage?.let { image ->
                val width = size.width * .42f
                val height = width * image.height / image.width
                drawImage(image, dstOffset = IntOffset((scene.pondApproach.x * world - cameraX - width / 2).roundToInt(), (size.height * .67f - height / 2).roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
            mascotImage?.let { image ->
                val width = size.width * .20f
                val height = width * image.height / image.width
                val centerY = if (focusMode == "pond") size.height * .61f else size.height * .54f
                drawImage(image, dstOffset = IntOffset((capiX * world - cameraX - width / 2).roundToInt(), (centerY - height / 2).roundToInt()), dstSize = IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.None)
            }
        }
        Button(
            onClick = { cameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth) },
            modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 24.dp, vertical = 12.dp),
        ) { Text("Encontrar Capi", style = MaterialTheme.typography.labelSmall) }
    }
}
