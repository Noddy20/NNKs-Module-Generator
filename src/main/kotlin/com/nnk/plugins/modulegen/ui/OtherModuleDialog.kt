package com.nnk.plugins.modulegen.ui

import com.intellij.openapi.project.Project
import com.intellij.util.ui.FormBuilder
import com.nnk.plugins.modulegen.MyBundle
import com.nnk.plugins.modulegen.generator.sanitizeSegment
import com.nnk.plugins.modulegen.model.ModuleGroup
import com.nnk.plugins.modulegen.model.Option

class OtherModuleDialog(project: Project, defaults: Map<Option, String>) :
    BaseModuleDialog(
        project,
        defaults,
        MyBundle.message("dialog.parent"),
        MyBundle.message("dialog.feature.hint")
    ) {

    private val children = ChildrenPanel()

    private val otherModuleName: String
        get() = moduleName.split(':', '/').lastOrNull { it.isNotEmpty() }.orEmpty()

    init {
        title = MyBundle.message("dialog.other.title")
        init()
    }

    override fun addModules(form: FormBuilder) {
        form.addComponent(children)
    }

    override fun moduleGroups(): List<ModuleGroup> {
        val segments = moduleName.split(':', '/').filter { it.isNotEmpty() }
        return listOf(ModuleGroup(moduleName, segments, children.modules()))
    }

    override fun checkModules() = children.check()

    override fun packagePreview(basePackage: String): String {
        val prefix = listOf(basePackage, sanitizeSegment(otherModuleName), "[layer_name]")
            .filter { it.isNotEmpty() }
            .joinToString(".")
        return MyBundle.message("dialog.package.preview", prefix)
    }
}