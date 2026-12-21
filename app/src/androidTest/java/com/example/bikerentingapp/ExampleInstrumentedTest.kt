package com.example.bikerentingapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Rule


/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class BikeRentalUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Path 1: Home → DateInfo → Category → back to Home via Home button
    // Confirms that the Home button on Category screen navigates back to Home
    @Test
    fun navigation_fromCategoryScreen_homeButtonReturnsToHome() {
        // Start on HomeScreen, click Start
        composeTestRule.onNodeWithTag("startButton").performClick()

        // On DateInfoScreen, click Next
        composeTestRule.onNodeWithTag("dateInfoNextButton").performClick()

        // On CategoryScreen, click Home button
        composeTestRule.onNodeWithText("Home").performClick()

        // Verify we're back on HomeScreen
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("startButton").assertIsDisplayed()
    }

    // Path 2: Home → DateInfo (change days to 3) → Category → Detail → Summary
    // Confirms that number of days entered on DateInfo appears correctly in Summary
    @Test
    fun navigation_fullPathToSummary_numberOfDaysShownInSummary() {
        // Start on HomeScreen
        composeTestRule.onNodeWithTag("startButton").performClick()

        // On DateInfoScreen, set number of days to 3
        composeTestRule.onNodeWithTag("numOfDaysField")
            .performTextClearance()
        composeTestRule.onNodeWithTag("numOfDaysField")
            .performTextInput("3")

        // Click Next to Category
        composeTestRule.onNodeWithTag("dateInfoNextButton").performClick()

        // On CategoryScreen, click Next (default category is fine)
        composeTestRule.onNodeWithTag("categoryNextButton").performClick()

        // On DetailScreen, click Next
        composeTestRule.onNodeWithTag("detailNextButton").performClick()

        // On SummaryScreen, verify number of days shows 3
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }

    // Path 3: Home → DateInfo → Category (select Mountain) → Detail → Summary
    // Confirms that selecting Mountain category is reflected in the Detail screen header
    @Test
    fun navigation_selectMountainCategory_shownInDetailScreen() {
        // Start on HomeScreen
        composeTestRule.onNodeWithTag("startButton").performClick()

        // On DateInfoScreen, click Next
        composeTestRule.onNodeWithTag("dateInfoNextButton").performClick()

        // On CategoryScreen, select Mountain
        composeTestRule.onNodeWithText("Mountain").performClick()

        // Click Next to DetailScreen
        composeTestRule.onNodeWithTag("categoryNextButton").performClick()

        // On DetailScreen, verify Mountain is shown as the selected category header
        composeTestRule.onNodeWithText("Mountain").assertIsDisplayed()
    }
}