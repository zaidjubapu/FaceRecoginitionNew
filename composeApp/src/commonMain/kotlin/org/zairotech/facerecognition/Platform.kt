package org.zairotech.facerecognition

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform