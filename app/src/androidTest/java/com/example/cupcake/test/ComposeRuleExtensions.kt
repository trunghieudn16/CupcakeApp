package com.example.cupcake.test

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.rules.ActivityScenarioRule

/**
 * Extension function to find a node by its string resource ID instead of its text value.
 * Reduces boilerplate when finding UI elements by string resources.
 *
 * Usage:
 *   composeTestRule.onNodeWithStringId(R.string.next)
 * Instead of:
 *   composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.next))
 */
fun <A : ComponentActivity> AndroidComposeTestRule<ActivityScenarioRule<A>, A>.onNodeWithStringId(
    @StringRes id: Int
): SemanticsNodeInteraction = onNodeWithText(activity.getString(id))
