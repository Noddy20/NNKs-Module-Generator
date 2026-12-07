package com.nnk.plugins.modulegen.action

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import com.nnk.plugins.modulegen.generator.ModuleGenerator
import com.nnk.plugins.modulegen.model.Option
import com.nnk.plugins.modulegen.settings.OptionStore
import com.nnk.plugins.modulegen.ui.BaseModuleDialog

abstract class BaseModuleAction : AnAction() {

    protected abstract fun createDialog(project: Project, defaults: Map<Option, String>): BaseModuleDialog

    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible =
            e.project != null && e.getData(CommonDataKeys.VIRTUAL_FILE)?.isDirectory == true
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val folder = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        val dialog = createDialog(project, OptionStore.load(project))
        if (!dialog.showAndGet()) return

        val request = dialog.request
        OptionStore.save(project, request.options)
        ModuleGenerator.generate(project, folder, request)
    }
}