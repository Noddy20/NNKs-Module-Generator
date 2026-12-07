package com.nnk.plugins.modulegen.generator

import com.nnk.plugins.modulegen.model.ChildModule
import com.nnk.plugins.modulegen.model.ModuleType
import com.nnk.plugins.modulegen.model.Role

fun sanitizeSegment(segment: String) = segment.replace("-", "").lowercase()

/**
 * base package + feature + layer, plus "api" only for an Android api module.
 * Other Android modules get their own name, so namespaces don't clash.
 */
fun packageName(basePackage: String, segments: List<String>, child: ChildModule): String {
    val suffix = when {
        child.type != ModuleType.ANDROID_LIBRARY -> null
        child.role == Role.API -> "api"
        child.role == Role.IMPLEMENTATION -> null
        else -> child.name
    }
    val parts = (segments + listOfNotNull(suffix)).map(::sanitizeSegment)
    return (listOf(basePackage) + parts).joinToString(".")
}