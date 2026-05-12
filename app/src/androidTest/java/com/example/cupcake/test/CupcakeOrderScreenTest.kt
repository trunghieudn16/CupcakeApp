package com.example.cupcake.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.cupcake.R
import com.example.cupcake.data.DataSource
import com.example.cupcake.data.OrderUiState
import com.example.cupcake.ui.OrderSummaryScreen
import com.example.cupcake.ui.SelectOptionScreen
import com.example.cupcake.ui.StartOrderScreen
import org.junit.Rule
import org.junit.Test

/**
 * UI Test class for verifying the content of individual screens in the Cupcake app.
 *
 * Unlike [CupcakeScreenNavigationTest], these tests load composables directly
 * via setContent() instead of navigating through the app, allowing focused testing
 * of each screen's content in isolation.
 */
class CupcakeOrderScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // ─── Start Screen Tests ───────────────────────────────────────────────────

    /**
     * Verify that the Start screen shows all three order quantity buttons.
     */
    @Test
    fun startScreen_verifyContent() {
        composeTestRule.setContent {
            StartOrderScreen(
                quantityOptions = DataSource.quantityOptions,
                onNextButtonClicked = {}
            )
        }

        // All quantity buttons should be displayed
        composeTestRule.onNodeWithStringId(R.string.one_cupcake).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(R.string.six_cupcakes).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(R.string.twelve_cupcakes).assertIsDisplayed()
    }

    // ─── Select Option Screen (Flavor/Pickup) Tests ───────────────────────────

    /**
     * Verify all flavor options are displayed and Next button is disabled
     * when no flavor has been selected.
     */
    @Test
    fun selectOptionScreen_verifyContent() {
        // Given list of options
        val flavors = listOf("Vanilla", "Chocolate", "Hazelnut", "Cookie", "Mango")
        // And subtotal
        val subtotal = "$100"

        // When SelectOptionScreen is loaded
        composeTestRule.setContent {
            SelectOptionScreen(subtotal = subtotal, options = flavors)
        }

        // Then all the options are displayed on the screen
        flavors.forEach { flavor ->
            composeTestRule.onNodeWithText(flavor).assertIsDisplayed()
        }

        // And the subtotal is displayed correctly
        composeTestRule.onNodeWithText(
            composeTestRule.activity.getString(R.string.subtotal_price, subtotal)
        ).assertIsDisplayed()

        // And the Next button is disabled (no selection made)
        composeTestRule.onNodeWithStringId(R.string.next).assertIsNotEnabled()
    }

    /**
     * Verify that the Next button becomes ENABLED after selecting an option.
     */
    @Test
    fun selectOptionScreen_optionSelected_nextButtonEnabled() {
        val flavors = listOf("Vanilla", "Chocolate", "Red Velvet")
        val subtotal = "$12.00"

        composeTestRule.setContent {
            SelectOptionScreen(subtotal = subtotal, options = flavors)
        }

        // Select "Vanilla"
        composeTestRule.onNodeWithText("Vanilla").performClick()

        // Next button should now be enabled
        composeTestRule.onNodeWithStringId(R.string.next).assertIsEnabled()
    }

    // ─── Order Summary Screen Tests ───────────────────────────────────────────

    /**
     * Verify the Summary screen displays all order details correctly.
     */
    @Test
    fun summaryScreen_verifyContent() {
        val uiState = OrderUiState(
            quantity = 6,
            flavor = "Chocolate",
            date = "Mon Jan 1",
            price = "$12.00",
            pickupOptions = listOf()
        )

        composeTestRule.setContent {
            OrderSummaryScreen(
                orderUiState = uiState,
                onCancelButtonClicked = {},
                onSendButtonClicked = { _, _ -> }
            )
        }

        // Verify flavor is displayed
        composeTestRule.onNodeWithText(uiState.flavor).assertIsDisplayed()
        // Verify pickup date is displayed
        composeTestRule.onNodeWithText(uiState.date).assertIsDisplayed()
        // Verify total price is displayed
        composeTestRule.onNodeWithText(
            composeTestRule.activity.getString(R.string.total_price, uiState.price)
        ).assertIsDisplayed()
        // Verify action buttons are displayed
        composeTestRule.onNodeWithStringId(R.string.send).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(R.string.cancel).assertIsDisplayed()
    }
}
