package com.omniassist.shared.travel

actual fun readResource(path: String): String {
    val loader = object {}.javaClass.classLoader ?: error("ClassLoader missing")
    val stream = loader.getResourceAsStream(path)
        ?: error("Resource not found: $path")
    return stream.bufferedReader().use { it.readText() }
}
