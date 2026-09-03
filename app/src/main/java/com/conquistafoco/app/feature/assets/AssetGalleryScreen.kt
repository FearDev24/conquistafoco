package com.conquistafoco.app.feature.assets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.conquistafoco.app.core.assets.AssetCatalog
import com.conquistafoco.app.core.assets.InteractivePropType
import com.conquistafoco.app.core.assets.MascotState
import com.conquistafoco.app.core.assets.VisualAsset

private data class GalleryEntry(
    val asset: VisualAsset,
    val metadata: String,
)

@Composable
fun AssetGalleryRoute(catalog: AssetCatalog, onBack: () -> Unit) {
    val entries = buildList {
        add(GalleryEntry(catalog.environment("sky_forest"), "SKY · camada modular · largura do mundo"))
        add(GalleryEntry(catalog.environment("wall_basic"), "WALL · camada modular · proporção preservada"))
        add(GalleryEntry(catalog.environment("ground_grass"), "GROUND · camada modular · proporção preservada"))
        MascotState.entries.forEach { add(GalleryEntry(catalog.mascot(it), "MASCOT · baseline inferior · estado ${it.name}")) }
        add(GalleryEntry(catalog.interactiveProp(InteractivePropType.BED, "garden"), "BED · bottom center · escala 0.55 viewport"))
        add(GalleryEntry(catalog.interactiveProp(InteractivePropType.POND, "leaves"), "POND EMPTY · bottom center · escala 0.72 viewport"))
        add(GalleryEntry(catalog.interactiveProp(InteractivePropType.POND, "clear"), "POND OCCUPIED · mesmo anchor e escala"))
        add(GalleryEntry(catalog.decoration("basic_pot"), "POT · GROUND_* · z 12"))
        add(GalleryEntry(catalog.decoration("garden_flower"), "FLOWER · GROUND_* · z 12"))
        add(GalleryEntry(catalog.decoration("shelf_plant"), "SHELF_PLANT · SHELF_* · z 6"))
        add(GalleryEntry(catalog.decoration("garden_statue"), "STATUE · GROUND_* · z 12"))
        add(GalleryEntry(catalog.wallCovering("wall_warm"), "WALL_COVERING · geometria fixa · z 3"))
    }
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack, modifier = Modifier.padding(12.dp)) { Text("Voltar") }
        Text("Asset Gallery", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 20.dp))
        Text("Chaves, bounds, baselines e compatibilidade", modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        LazyColumn(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(entries, key = { it.asset.semanticKey }) { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        entry.asset.drawableResId?.let { resId ->
                            Image(
                                painter = painterResource(resId),
                                contentDescription = entry.asset.semanticKey,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                        }
                        Text(entry.asset.semanticKey, style = MaterialTheme.typography.titleSmall)
                        Text(entry.metadata, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
