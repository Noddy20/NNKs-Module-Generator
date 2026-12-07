package com.nnk.plugins.modulegen.model

private const val NUMBER = "[1-9][0-9]*"
private const val PLUGIN_ID = "[A-Za-z0-9_.-]+"

/** Every build setting the dialogs ask for and remember. */
enum class Option(val default: String, pattern: String) {
    BASE_PACKAGE("com.example.app", "[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)*"),
    COMPILE_SDK("36", NUMBER),
    MIN_SDK("24", NUMBER),
    JAVA_VERSION("11", "11|17|21"),
    LIBRARY_PLUGIN("com.android.library", PLUGIN_ID),
    JVM_PLUGIN("org.jetbrains.kotlin.jvm", PLUGIN_ID);

    val regex = Regex(pattern)
}