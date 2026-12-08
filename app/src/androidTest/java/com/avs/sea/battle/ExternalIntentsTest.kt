package com.avs.sea.battle

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExternalIntentsTest {

    @Test
    fun rateOpensThisAppInTheStore() {
        val intent = openMarket(showAppsList = false)
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals(Uri.parse("market://details?id=com.avs.sea.battle"), intent.data)
    }

    @Test
    fun moreAppsSearchesTheDeveloperInTheStore() {
        val intent = openMarket(showAppsList = true)
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("pub:Alina Stepanova", intent.data?.getQueryParameter("q"))
        assertEquals("market", intent.data?.scheme)
    }

    @Test
    fun writeToAuthorAddressesTheAuthorWithTheGivenSubject() {
        val intent = openGmail(RECIPIENTS, "Sea Battle")
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals(Uri.parse("mailto:"), intent.data)
        assertArrayEquals(arrayOf(RECIPIENTS), intent.getStringArrayExtra(Intent.EXTRA_EMAIL))
        assertEquals("Sea Battle", intent.getStringExtra(Intent.EXTRA_SUBJECT))
    }
}
