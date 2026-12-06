package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.GridCatalog
import com.example.data.model.LockScreenCatalog
import com.example.data.model.ThemeCatalog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `app name and core catalogs match specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("V.nutryanka.oS", appName)
        assertEquals(30, ThemeCatalog.themes.size)
        assertEquals(5, GridCatalog.grids.size)
        assertEquals(5, LockScreenCatalog.styles.size)
    }
}
