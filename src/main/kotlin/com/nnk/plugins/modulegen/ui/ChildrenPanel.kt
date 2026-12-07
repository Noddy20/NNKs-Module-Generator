package com.nnk.plugins.modulegen.ui

import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBRadioButton
import com.intellij.ui.components.JBTextField
import com.nnk.plugins.modulegen.MyBundle
import com.nnk.plugins.modulegen.model.ChildModule
import com.nnk.plugins.modulegen.model.ModuleType
import com.nnk.plugins.modulegen.model.Role
import java.awt.FlowLayout
import javax.swing.BoxLayout
import javax.swing.ButtonGroup
import javax.swing.JButton
import javax.swing.JPanel

private val NAME = Regex("[a-zA-Z][a-zA-Z0-9_-]*")

/** The editable api/implementation list, shared by both dialogs. */
class ChildrenPanel(apiType: ModuleType = ModuleType.JVM) : JPanel() {

    private val rows = mutableListOf<Row>()
    private val rowsPanel = JPanel()

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        rowsPanel.layout = BoxLayout(rowsPanel, BoxLayout.Y_AXIS)
        add(rowsPanel)
        add(JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(JButton(MyBundle.message("dialog.add")).apply {
                addActionListener { addRow("", ModuleType.ANDROID_LIBRARY, Role.OTHER) }
            })
        })
        addRow("api", apiType, Role.API)
        addRow("implementation", ModuleType.ANDROID_LIBRARY, Role.IMPLEMENTATION)
    }

    fun modules() = rows.map { ChildModule(it.nameField.text.trim(), it.type, it.role) }

    fun check(): ValidationInfo? {
        if (rows.isEmpty()) return ValidationInfo(MyBundle.message("error.no.children"))
        val seen = mutableSetOf<String>()
        for (row in rows) {
            val name = row.nameField.text.trim()
            if (!NAME.matches(name)) return ValidationInfo(MyBundle.message("error.invalid.module"), row.nameField)
            if (!seen.add(name.lowercase())) return ValidationInfo(MyBundle.message("error.duplicate"), row.nameField)
        }
        return null
    }

    private fun addRow(name: String, type: ModuleType, role: Role) {
        val row = Row(name, type, role)
        rows += row
        rowsPanel.add(row.panel)
        refresh()
    }

    private fun removeRow(row: Row) {
        rows -= row
        rowsPanel.remove(row.panel)
        refresh()
    }

    private fun refresh() {
        revalidate()
        repaint()
    }

    private inner class Row(name: String, defaultType: ModuleType, val role: Role) {
        val nameField = JBTextField(name, 14)

        private val buttons = ModuleType.entries.associateWith { type ->
            JBRadioButton(MyBundle.message("type.${type.name}"), type == defaultType)
        }

        val type: ModuleType
            get() = buttons.entries.first { it.value.isSelected }.key

        val panel: JPanel = JPanel(FlowLayout(FlowLayout.LEFT)).also { panel ->
            panel.add(nameField)
            val group = ButtonGroup()
            buttons.values.forEach {
                group.add(it)
                panel.add(it)
            }
            panel.add(JButton(MyBundle.message("dialog.remove")).apply {
                addActionListener { removeRow(this@Row) }
            })
        }
    }
}