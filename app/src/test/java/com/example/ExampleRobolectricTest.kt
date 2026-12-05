package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.OmniTvDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("OmniTV", appName)
    }

    @Test
    fun `normalize url handles omitted scheme and invalid hosts`() {
        assertEquals("https://omnitv.ai.studio/", OmniTvDefaults.normalizeUrl("omnitv.ai.studio/"))
        assertEquals("https://omnitv.ai.studio/", OmniTvDefaults.normalizeUrl("https://omnitv.ai.studio/"))
        assertNull(OmniTvDefaults.normalizeUrl("not a host"))
        assertNull(OmniTvDefaults.normalizeUrl(""))
    }
}
