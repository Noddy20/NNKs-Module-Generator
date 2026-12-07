package com.nnk.plugins.modulegen.action

import com.intellij.openapi.project.Project
import com.nnk.plugins.modulegen.model.Option
import com.nnk.plugins.modulegen.ui.OtherModuleDialog

class OtherModuleAction : BaseModuleAction() {
    override fun createDialog(project: Project, defaults: Map<Option, String>) =
        OtherModuleDialog(project, defaults)
}