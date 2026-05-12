package com.example.cupcake.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.cupcake.CupcakeApp
import com.example.cupcake.CupcakeScreen
import com.example.cupcake.R
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * UI Test class for verifying navigation behavior in the Cupcake app.
 *
 * Tests cover:
 * - Verifying start destination
 * - Verifying no Up button on Start screen
 * - Navigation to each screen via button clicks
 * - Up button navigation between screens
 * - Cancel button navigation back to Start screen
 */
class CupcakeScreenNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    /**
     * Sets up the CupcakeApp composable with a TestNavHostController.
     * Runs automatically before every @Test method.
     */
    @Before
    fun setupCupcakeNavHost() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            CupcakeApp(navController = navController)
        }
    }

    // ─── Start Screen Tests ───────────────────────────────────────────────────

    /**
     * Verify the start destination is the Start screen when app launches.
     */
    @Test
    fun cupcakeNavHost_verifyStartDestination() {
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    /**
     * Verify the Start screen does NOT show the Up (back) button.
     * Start is the root destination, so there's nothing to navigate back to.
     */
    @Test
    fun cupcakeNavHost_verifyBackNavigationNotShownOnStartOrderScreen() {
        val backText = composeTestRule.activity.getString(R.string.back_button)
        composeTestRule.onNodeWithContentDescription(backText).assertDoesNotExist()
    }

    // ─── Flavor Screen Navigation ─────────────────────────────────────────────

    /**
     * Verify that clicking "One Cupcake" navigates to the Flavor screen.
     */
    @Test
    fun cupcakeNavHost_clickOneCupcake_navigatesToSelectFlavorScreen() {
        composeTestRule.onNodeWithStringId(R.string.one_cupcake)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Flavor.name)
    }

    /**
     * Verify the Up button on Flavor screen navigates back to Start screen.
     */
    @Test
    fun cupcakeNavHost_clickBackOnFlavorScreen_navigatesToStartOrderScreen() {
        navigateToFlavorScreen()
        performNavigateUp()
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    /**
     * Verify the Cancel button on Flavor screen navigates back to Start screen.
     */
    @Test
    fun cupcakeNavHost_clickCancelOnFlavorScreen_navigatesToStartOrderScreen() {
        navigateToFlavorScreen()
        composeTestRule.onNodeWithStringId(R.string.cancel)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    /**
     * Verify clicking Next on Flavor screen (after selecting a flavor) navigates to Pickup screen.
     */
    @Test
    fun cupcakeNavHost_clickNextOnFlavorScreen_navigatesToPickupScreen() {
        navigateToFlavorScreen()
        composeTestRule.onNodeWithStringId(R.string.next)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Pickup.name)
    }

    // ─── Pickup Screen Navigation ─────────────────────────────────────────────

    /**
     * Verify navigating to the Pickup screen succeeds.
     */
    @Test
    fun cupcakeNavHost_navigatesToPickupScreen() {
        navigateToPickupScreen()
        navController.assertCurrentRouteName(CupcakeScreen.Pickup.name)
    }

    /**
     * Verify the Up button on Pickup screen navigates back to Flavor screen.
     */
    @Test
    fun cupcakeNavHost_clickBackOnPickupScreen_navigatesToFlavorScreen() {
        navigateToPickupScreen()
        performNavigateUp()
        navController.assertCurrentRouteName(CupcakeScreen.Flavor.name)
    }

    /**
     * Verify the Cancel button on Pickup screen navigates back to Start screen.
     */
    @Test
    fun cupcakeNavHost_clickCancelOnPickupScreen_navigatesToStartOrderScreen() {
        navigateToPickupScreen()
        composeTestRule.onNodeWithStringId(R.string.cancel)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    /**
     * Verify clicking Next on Pickup screen (after selecting a date) navigates to Summary screen.
     */
    @Test
    fun cupcakeNavHost_clickNextOnPickupScreen_navigatesToSummaryScreen() {
        navigateToPickupScreen()
        composeTestRule.onNodeWithText(getFormattedDate())
            .performClick()
        composeTestRule.onNodeWithStringId(R.string.next)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Summary.name)
    }

    // ─── Summary Screen Navigation ────────────────────────────────────────────

    /**
     * Verify navigating to the Summary screen succeeds.
     */
    @Test
    fun cupcakeNavHost_navigatesToSummaryScreen() {
        navigateToSummaryScreen()
        navController.assertCurrentRouteName(CupcakeScreen.Summary.name)
    }

    /**
     * Verify the Cancel button on Summary screen navigates back to Start screen.
     */
    @Test
    fun cupcakeNavHost_clickCancelOnSummaryScreen_navigatesToStartOrderScreen() {
        navigateToSummaryScreen()
        composeTestRule.onNodeWithStringId(R.string.cancel)
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    /**
     * Navigate to the Flavor screen by clicking "One Cupcake" and selecting Chocolate.
     * After this call, the Next button is enabled (a flavor is selected).
     */
    private fun navigateToFlavorScreen() {
        composeTestRule.onNodeWithStringId(R.string.one_cupcake)
            .performClick()
        composeTestRule.onNodeWithStringId(R.string.chocolate)
            .performClick()
    }

    /**
     * Navigate to the Pickup screen.
     */
    private fun navigateToPickupScreen() {
        navigateToFlavorScreen()
        composeTestRule.onNodeWithStringId(R.string.next)
            .performClick()
    }

    /**
     * Navigate to the Summary screen by going through Flavor and Pickup screens.
     */
    private fun navigateToSummaryScreen() {
        navigateToPickupScreen()
        composeTestRule.onNodeWithText(getFormattedDate())
            .performClick()
        composeTestRule.onNodeWithStringId(R.string.next)
            .performClick()
    }

    /**
     * Click the Up (back arrow) button in the TopAppBar.
     */
    private fun performNavigateUp() {
        val backText = composeTestRule.activity.getString(R.string.back_button)
        composeTestRule.onNodeWithContentDescription(backText).performClick()
    }

    /**
     * Returns tomorrow's date in "E MMM d" format (e.g. "Tue Jan 2").
     * Used to select a pickup date on the Pickup screen.
     */
    private fun getFormattedDate(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DATE, 1)
        val formatter = SimpleDateFormat("E MMM d", Locale.getDefault())
        return formatter.format(calendar.time)
    }
}
