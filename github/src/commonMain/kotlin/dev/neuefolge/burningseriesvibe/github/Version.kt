package dev.neuefolge.burningseriesvibe.github

// "7.0.1" or "7.0.1" with leading "v" -> [7, 0, 1]
fun String.toVersionOrNull(): List<Int>? {
    return removePrefix("v").split('.').map { it.toIntOrNull() ?: return null }
}

fun compareVersions(a: List<Int>, b: List<Int>): Int {
    for (i in 0 until maxOf(a.size, b.size)) {
        val result = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
        if (result != 0) return result
    }
    return 0
}
