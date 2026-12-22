package com.music.bitchord

import android.content.Context

enum class AppIcon(val alias: String, val iconRes: Int, val labelRes: Int, val previewRes: Int? = null) {
    Default("LauncherDefault", R.mipmap.ic_launcher, R.string.app_icon_default);

    companion object {
        fun current(context: Context): AppIcon = Default
        fun apply(context: Context, icon: AppIcon) { /* single BitHz icon */ }
    }
}
