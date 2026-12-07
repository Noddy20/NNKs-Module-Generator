package com.nnk.plugins.modulegen.action

import com.intellij.openapi.project.Project
import com.nnk.plugins.modulegen.model.Option
import com.nnk.plugins.modulegen.ui.FeatureModuleDialog

class FeatureModuleAction : BaseModuleAction() {
    override fun createDialog(project: Project, defaults: Map<Option, String>) =
        FeatureModuleDialog(project, defaults)
}