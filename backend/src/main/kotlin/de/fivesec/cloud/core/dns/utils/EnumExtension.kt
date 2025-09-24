package de.fivesec.cloud.core.dns.utils

inline fun <reified T : Enum<T>> String.asEnum(): T =
    enumValueOf<T>(this)