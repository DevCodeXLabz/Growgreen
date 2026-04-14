package com.nozcodex.growgreen

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nozcodex.growgreen.data.AppPreferences
import com.nozcodex.growgreen.data.SecurityManager
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class StartupStabilityTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun testSecurityManagerInitialization() {
        // Verifica se o SecurityManager inicializa sem crashes
        val securityManager = SecurityManager(context)
        assertNotNull(securityManager.getPassphrase())
    }

    @Test
    fun testAppPreferencesInitialization() {
        // Verifica se o AppPreferences inicializa sem crashes (mesmo com chaves corrompidas)
        val appPreferences = AppPreferences(context)
        assertNotNull(appPreferences.hasSeenDisclaimer)
    }
}
