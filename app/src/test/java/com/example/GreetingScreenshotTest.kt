package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import com.example.core.model.TermCategory
import com.example.ui.keyboard.SuggestionBar
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        SuggestionBar(
          activeDetectedTerm = DetectedTerm(
            term = "cooked",
            originalMatchedText = "cooked",
            meaning = "Performed extremely well",
            fullForm = null,
            category = TermCategory.CONTEXTUAL_EXPRESSION,
            classification = ContextClassification.SLANG,
            confidence = 94
          ),
          clipboardPreview = null,
          onTermClick = {},
          onExplainClick = {},
          onExplainClipboardClick = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
