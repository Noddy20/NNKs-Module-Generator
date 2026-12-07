package com.nnk.plugins.modulegen.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBCheckBox
import com.intellij.util.ui.FormBuilder
import com.nnk.plugins.modulegen.MyBundle
import com.nnk.plugins.modulegen.generator.sanitizeSegment
import com.nnk.plugins.modulegen.model.ModuleGroup
import com.nnk.plugins.modulegen.model.ModuleType
import com.nnk.plugins.modulegen.model.Option

class FeatureModuleDialog(project: Project, defaults: Map<Option, String>) :
    BaseModuleDialog(
        project,
        defaults,
        MyBundle.message("dialog.feature.name"),
        MyBundle.message("dialog.feature.hint")
    ) {

    private class Layer(val name: String, apiType: ModuleType = ModuleType.JVM) {
        val enabled = JBCheckBox(name, true)
        val children = ChildrenPanel(apiType)

        init {
            enabled.addActionListener { children.isVisible = enabled.isSelected }
        }
    }

    private val layers = listOf(
        Layer("presentation", ModuleType.ANDROID_LIBRARY),
        Layer("domain"),
        Layer("data")
    )

    // for "features:home" the feature name is "home"
    private val featureName: String
        get() = moduleName.split(':', '/').lastOrNull { it.isNotEmpty() }.orEmpty()

    init {
        title = MyBundle.message("dialog.feature.title")
        init()
    }

    override fun packagePreview(basePackage: String): String {
        val prefix = listOf(basePackage, sanitizeSegment(featureName), "[layer_name]")
            .filter { it.isNotEmpty() }
            .joinToString(".")
        return MyBundle.message("dialog.package.preview", prefix)
    }

    override fun addModules(form: FormBuilder) {
        layers.forEach {
            form.addComponent(it.enabled)
            form.addComponent(it.children)
        }
    }

    override fun moduleGroups() = layers
        .filter { it.enabled.isSelected }
        .map { ModuleGroup("$moduleName/${it.name}", listOf(featureName, it.name), it.children.modules()) }

    override fun checkModules(): ValidationInfo? {
        val selected = layers.filter { it.enabled.isSelected }
        if (selected.isEmpty()) return ValidationInfo(MyBundle.message("error.no.layers"))
        return selected.firstNotNullOfOrNull { it.children.check() }
    }
}