package com.nnk.plugins.modulegen.model

enum class ModuleType { ANDROID_LIBRARY, JVM }

/** Kept separately from the name, so renamed api or implementation modules are still wired correctly. */
enum class Role { API, IMPLEMENTATION, OTHER }

data class ChildModule(val name: String, val type: ModuleType, val role: Role)

/** A container folder and its modules. packageSegments are appended to the base package. */
data class ModuleGroup(
    val path: String,
    val packageSegments: List<String>,
    val children: List<ChildModule>
)

data class ModuleRequest(val options: Map<Option, String>, val groups: List<ModuleGroup>)

/** A pure JVM module can't depend on an Android library. */
fun canDependOn(implementation: ModuleType, api: ModuleType): Boolean =
    !(implementation == ModuleType.JVM && api == ModuleType.ANDROID_LIBRARY)