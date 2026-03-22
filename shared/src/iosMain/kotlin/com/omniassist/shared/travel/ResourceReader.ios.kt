package com.omniassist.shared.travel

import platform.Foundation.NSBundle
import platform.Foundation.NSString
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.NSUTF8StringEncoding

actual fun readResource(path: String): String {
    val parts = path.split(".")
    val name = parts.first()
    val ext = parts.getOrNull(1)
    val bundle = NSBundle.mainBundle
    val filePath = bundle.pathForResource(name, ext) ?: error("Resource not found: $path")
    return NSString.stringWithContentsOfFile(filePath, NSUTF8StringEncoding, null) as String
}
