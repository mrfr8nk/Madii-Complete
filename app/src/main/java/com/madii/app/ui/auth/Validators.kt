package com.madii.app.ui.auth

import android.util.Patterns

object Validators {
    private val usernameRegex = Regex("^[a-z0-9_.]{3,20}$")

    fun email(v: String): String? =
        if (Patterns.EMAIL_ADDRESS.matcher(v.trim()).matches()) null else "Enter a valid email address."

    fun password(v: String): String? = if (v.length >= 8) null else "Use at least 8 characters."

    fun username(v: String): String? =
        if (usernameRegex.matches(v.trim().lowercase())) null else "3–20 characters: letters, numbers, . or _"

    fun displayName(v: String): String? = if (v.isBlank()) "Tell us your name." else null
}
