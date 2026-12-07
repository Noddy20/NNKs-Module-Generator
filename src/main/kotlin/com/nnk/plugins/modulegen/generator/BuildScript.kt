package com.nnk.plugins.modulegen.generator

import com.nnk.plugins.modulegen.model.ModuleType
import com.nnk.plugins.modulegen.model.Option

fun buildScript(
    type: ModuleType,
    namespace: String,
    options: Map<Option, String>,
    dependencies: List<String>
): String = buildString {
    fun value(option: Option) = options.getValue(option)

    val pluginId = value(
        when (type) {
            ModuleType.ANDROID_LIBRARY -> Option.LIBRARY_PLUGIN
            ModuleType.JVM -> Option.JVM_PLUGIN
        }
    )
    val java = value(Option.JAVA_VERSION)

    appendLine("plugins {")
    appendLine("    id(\"$pluginId\")")
    appendLine("}")
    appendLine()

    when (type) {
        ModuleType.JVM -> {
            appendLine("java {")
            appendLine("    sourceCompatibility = JavaVersion.VERSION_$java")
            appendLine("    targetCompatibility = JavaVersion.VERSION_$java")
            appendLine("}")
            appendLine()
            appendLine("kotlin {")
            appendLine("    compilerOptions {")
            appendLine("        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_$java")
            appendLine("    }")
            appendLine("}")
        }

        ModuleType.ANDROID_LIBRARY -> {
            appendLine("android {")
            appendLine("    namespace = \"$namespace\"")
            appendLine("    compileSdk = ${value(Option.COMPILE_SDK)}")
            appendLine()
            appendLine("    defaultConfig {")
            appendLine("        minSdk = ${value(Option.MIN_SDK)}")
            appendLine("    }")
            appendLine()
            appendLine("    compileOptions {")
            appendLine("        sourceCompatibility = JavaVersion.VERSION_$java")
            appendLine("        targetCompatibility = JavaVersion.VERSION_$java")
            appendLine("    }")
            appendLine("}")
        }
    }

    if (dependencies.isNotEmpty()) {
        appendLine()
        appendLine("dependencies {")
        dependencies.forEach { appendLine("    implementation(project(\"$it\"))") }
        appendLine("}")
    }
}