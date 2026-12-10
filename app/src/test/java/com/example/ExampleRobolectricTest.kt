package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.GridCatalog
import com.example.data.model.LockScreenCatalog
import com.example.data.model.ThemeCatalog
import com.example.ui.common.BiometricAuthHelper
import com.example.ui.common.findFragmentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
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

    @Test
    fun `liquid glass assets and biometric helpers work safely`() {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        assertNotEquals(0, R.drawable.img_hero_liquid_launcher_1796893341322)
        assertNotEquals(0, R.drawable.img_vnutryanka_stamp_alpha)
        assertNull(appContext.findFragmentActivity())
        assertTrue(BiometricAuthHelper.availabilityHint(appContext).isNotBlank())

        val controller = Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.get()
        assertEquals(activity, activity.findFragmentActivity())
    }
}
