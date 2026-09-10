package com.conquistafoco.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.hasText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.conquistafoco.app.core.design.ConquistaFocoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConquistaFocoFlowTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var container: com.conquistafoco.app.core.data.AppContainer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        container = com.conquistafoco.app.core.data.AppContainer(context)
        runBlocking { container.preferencesRepository.setOnboardingComplete(true) }
        compose.setContent {
            ConquistaFocoTheme { ConquistaFocoApp(container) }
        }
    }

    @Test
    fun essentialFreeFlow_keepsAdsAwayFromHomeAndFocus() {
        compose.onNodeWithText("Configurar foco").assertIsDisplayed().performClick()
        compose.onAllNodesWithText("Anúncio de teste").assertCountEquals(0)

        compose.onNodeWithText("Mais opções ···").performScrollTo().performClick()
        compose.onNodeWithText("Progresso").performClick()
        compose.onNodeWithText("Seu progresso").assertIsDisplayed()
        compose.onNodeWithText("Foco concluído hoje").assertIsDisplayed()
        compose.onNodeWithText("Uso em apps monitorados hoje").assertIsDisplayed()
        compose.onNodeWithText("Histórico ampliado").assertIsDisplayed()

        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.onNodeWithText("Mais opções ···").performScrollTo().performClick()
        compose.onNodeWithText("Premium").performClick()
        compose.onNodeWithText("Conquista Foco Premium").assertIsDisplayed()
        compose.onNodeWithText("Uma compra. Seu para sempre.").assertIsDisplayed()
        compose.onNodeWithText("Voltar").performClick()
        compose.onNodeWithText("Mais opções ···").performScrollTo().performClick()
        compose.onNodeWithText("Galeria de assets").performClick()
        compose.onNodeWithText("Asset Gallery").assertIsDisplayed()
        compose.onNodeWithContentDescription("mascot.idle").assertIsDisplayed()
        compose.onNodeWithText("Voltar").performClick()
        compose.onNodeWithText("Personalizar").performScrollTo().performClick()
        compose.onNodeWithText("Outro tempo (min)").performScrollTo().performTextInput("1")
        compose.onNodeWithText("Começar foco").performClick()
        compose.onNodeWithText("Tempo de foco").assertIsDisplayed()
        compose.onNodeWithText("Sem anúncios durante o foco.").assertIsDisplayed()
        compose.onAllNodesWithText("Anúncio de teste").assertCountEquals(0)

        compose.onNodeWithText("Encerrar").performClick()
        compose.onAllNodesWithText("Encerrar").onLast().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasText("Tudo bem por aqui")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Tudo bem por aqui").assertIsDisplayed()
    }
}
