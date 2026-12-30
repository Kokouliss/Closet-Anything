package com.kokouliss.closetanything

import androidx.navigation3.runtime.NavKey
import com.kokouliss.closetanything.feature.auth.SettingsKey
import com.kokouliss.closetanything.feature.household.HouseholdKey
import com.kokouliss.closetanything.feature.household.HouseholdsKey
import com.kokouliss.closetanything.feature.household.SpaceKey
import kotlin.test.assertEquals
import org.junit.Test

class BackStackTest {

    @Test
    fun aSecondTapOnBackNeitherEmptiesTheStackNorSkipsAPage() {
        val stack = mutableListOf<NavKey>(HouseholdsKey, HouseholdKey("h"), SpaceKey("h", "s"))
        repeat(2) { stack.close(SpaceKey("h", "s")) }
        assertEquals(listOf(HouseholdsKey, HouseholdKey("h")), stack)
        repeat(2) { stack.close(HouseholdKey("h")) }
        stack.close(HouseholdsKey)
        assertEquals(listOf<NavKey>(HouseholdsKey), stack)
    }

    @Test
    fun aSecondTapOnARowOpensOnePage() {
        val stack = mutableListOf<NavKey>(HouseholdsKey)
        repeat(2) { stack.open(SettingsKey) }
        assertEquals(listOf(HouseholdsKey, SettingsKey), stack)
    }
}
