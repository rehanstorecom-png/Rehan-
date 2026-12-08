package com.example

import com.example.data.local.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `data models and theme presets are properly configured`() {
    val task = PlannerTask(title = "Read 20 pages", dateIso = "2026-12-08", priority = "HIGH")
    assertEquals("personal", task.spaceId)
    assertEquals("HIGH", task.priority)
    assertTrue(AppThemePreset.NAVY_DARK.isDark)
    assertEquals(4, AppLanguage.entries.size)
  }
}
