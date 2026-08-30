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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.conquistafoco.app.core.assets.MascotState
import com.conquistafoco.app.core.assets.PlaceholderAssetCatalog
import kotlin.math.max

@Composable
fun DioramaView(
    mascotState: MascotState,
    focusMode: String?,
    modifier: Modifier = Modifier,
) {
    var cameraX by remember { mutableFloatStateOf(0f) }
    var viewportWidth by remember { mutableFloatStateOf(1f) }
    val scene = InitialDioramaScene
    val worldWidth = viewportWidth * scene.worldWidthInViewports
    val capiX = if (focusMode == "bed") scene.bedAnchor.x else if (focusMode == "pond") scene.pondApproach.x else .5f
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
            val sx = world / size.width
            drawRect(Color(0xFF9EC5A3))
            drawRect(Color(0xFF6F9C68), topLeft = Offset(-cameraX, size.height * .72f), size = androidx.compose.ui.geometry.Size(world, size.height * .28f))
            drawRect(Color(0xFFB98A6B), topLeft = Offset(scene.bedAnchor.x * world - cameraX - 48f, size.height * .58f), size = androidx.compose.ui.geometry.Size(96f, 42f))
            drawCircle(Color(0xFF5C9CC8), radius = 55f, center = Offset(scene.pondApproach.x * world - cameraX, size.height * .68f))
            scene.slots.forEach { slot ->
                drawCircle(Color(0xFF789C67), radius = 18f, center = Offset(slot.position.x * world - cameraX, slot.position.y * size.height))
            }
            val mascotColor = when (mascotState) {
                MascotState.SLEEP_LOOP, MascotState.LIE_DOWN -> Color(0xFF7E63A6)
                MascotState.SWIM_LOOP, MascotState.ENTER_POND -> Color(0xFF3E7FA8)
                MascotState.HAPPY -> Color(0xFFD38B45)
                else -> Color(0xFFE0A05B)
            }
            drawCircle(mascotColor, radius = 30f, center = Offset(capiX * world - cameraX, size.height * .58f))
            drawCircle(Color.White, radius = 5f, center = Offset(capiX * world - cameraX - 9f, size.height * .57f))
            drawCircle(Color.White, radius = 5f, center = Offset(capiX * world - cameraX + 9f, size.height * .57f))
        }
        Button(
            onClick = { cameraX = DioramaCamera.centeredOn(capiX * worldWidth, worldWidth, viewportWidth) },
            modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 24.dp, vertical = 12.dp),
        ) { Text("Encontrar Capi", style = MaterialTheme.typography.labelSmall) }
    }
}
