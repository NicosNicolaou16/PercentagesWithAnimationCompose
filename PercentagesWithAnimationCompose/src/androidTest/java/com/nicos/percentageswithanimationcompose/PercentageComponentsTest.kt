package com.nicos.percentageswithanimationcompose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextStyle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicos.percentageswithanimationcompose.enums.LeftAndRightText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PercentageComponentsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun circlePercentage_showsFinalValue() {
        composeTestRule.setContent {
            CirclePercentage(currentPercentage = 50f, maxPercentage = 100f, centerTextStyle = TextStyle())
        }
        // The test clock runs the animation to the end before checking
        composeTestRule.onNodeWithText("50").assertExists()
    }

    @Test
    fun circularPercentage_withSymbol_showsPercentageOfMax() {
        composeTestRule.setContent {
            CircularPercentage(
                currentPercentage = 100f,
                maxPercentage = 200f,
                centerTextStyle = TextStyle(),
                showPercentageSymbol = true,
            )
        }
        composeTestRule.onNodeWithText("50%").assertExists()
    }

    @Test
    fun gradientCirclePercentage_showsFinalValue() {
        composeTestRule.setContent {
            GradientCirclePercentage(
                currentPercentage = 75f,
                maxPercentage = 100f,
                listOfColors = listOf(Color.Green, Color.White),
                centerTextStyle = TextStyle(),
            )
        }
        composeTestRule.onNodeWithText("75").assertExists()
    }

    @Test
    fun linearPercentage_showsLeftAndRightTexts() {
        composeTestRule.setContent {
            LinearPercentage(
                currentPercentage = 30f,
                maxPercentage = 120f,
                heightPercentageBackground = 20,
                heightPercentage = 20,
                colorPercentageBackground = Color.LightGray,
                colorPercentage = Color.Blue,
                leftAndRightText = LeftAndRightText.BOTH,
            )
        }
        composeTestRule.onNodeWithText("30").assertExists()   // left: the current value
        composeTestRule.onNodeWithText("120").assertExists()  // right: the max
    }

    @Test
    fun linearPercentage_innerLabel_showsOnceBarIsFullEnough() {
        composeTestRule.setContent {
            LinearPercentage(
                currentPercentage = 50f,
                maxPercentage = 100f,
                heightPercentageBackground = 20,
                heightPercentage = 20,
                colorPercentageBackground = Color.LightGray,
                colorPercentage = Color.Blue,
                showPercentageOnLinearPercentage = true,
            )
        }
        // 50% is above the 15% threshold, so the label inside the bar is shown
        composeTestRule.onNodeWithText("50/100").assertExists()
    }
}