package com.nnk.plugins.modulegen.settings

import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.project.Project
import com.nnk.plugins.modulegen.model.Option

/** Project values win, then the last values used in any project, then the defaults. */
object OptionStore {

    fun load(project: Project): Map<Option, String> {
        val local = PropertiesComponent.getInstance(project)
        val global = PropertiesComponent.getInstance()
        return Option.entries.associateWith {
            local.getValue(key(it)) ?: global.getValue(key(it)) ?: it.default
        }
    }

    fun save(project: Project, values: Map<Option, String>) {
        val local = PropertiesComponent.getInstance(project)
        val global = PropertiesComponent.getInstance()
        values.forEach { (option, value) ->
            local.setValue(key(option), value)
            global.setValue(key(option), value)
        }
    }

    private fun key(option: Option) = "modulegen.${option.name}"
}