package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.FreeFireEdition
import com.example.data.shizuku.AdbCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("FF Booster", appName)
  }

  @Test
  fun `verify optimization items for Free Fire MAX`() {
    val tweaks = AdbCommands.getDefaultOptimizations(FreeFireEdition.MAX)
    assertTrue(tweaks.isNotEmpty())
    assertTrue(tweaks.any { it.id == "game_mode" })
    assertTrue(tweaks.any { it.id == "disable_hw_overlays" })
    assertTrue(tweaks.any { it.id == "peak_refresh_rate" })
  }
}

