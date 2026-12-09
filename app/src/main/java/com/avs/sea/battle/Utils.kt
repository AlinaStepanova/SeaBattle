package com.avs.sea.battle

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun openGmail(email: String, subject: String?): Intent {
    val intent = Intent(Intent.ACTION_SENDTO)
    intent.setData("mailto:".toUri())
    intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
    intent.putExtra(Intent.EXTRA_SUBJECT, subject)
    return intent
}

fun getShareIntent(context: Context): Intent {
    val sharingIntent = Intent(Intent.ACTION_SEND)
    sharingIntent.type = SHARE_INTENT_TYPE
    val shareBody: String = (context.resources.getString(R.string.share_body_text)
            + "\n\n" + PLAY_MARKET_URL)
    sharingIntent.putExtra(Intent.EXTRA_SUBJECT, context.resources.getString(R.string.app_name))
    sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody)
    return sharingIntent
}

fun openMarket(showAppsList: Boolean): Intent {
    val uri = if (showAppsList) {
        "market://search?q=pub:$DEV_NAME".toUri()
    } else {
        "market://details?id=$NAMESPACE".toUri()
    }
    return Intent(Intent.ACTION_VIEW, uri)
}
