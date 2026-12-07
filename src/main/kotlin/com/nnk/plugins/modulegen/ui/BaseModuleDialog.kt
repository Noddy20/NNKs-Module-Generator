package com.nnk.plugins.modulegen.ui

import com.intellij.icons.AllIcons
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.DocumentAdapter
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import com.nnk.plugins.modulegen.MyBundle
import com.nnk.plugins.modulegen.model.ModuleGroup
import com.nnk.plugins.modulegen.model.ModuleRequest
import com.nnk.plugins.modulegen.model.Option
import javax.swing.JComponent
import javax.swing.SwingConstants
import javax.swing.event.DocumentEvent

// accepts home, home/data, feature:userprofile and :feature:userprofile
private val MODULE_PATH = Regex(":?[a-zA-Z][a-zA-Z0-9_-]*([:/][a-zA-Z][a-zA-Z0-9_-]*)*")

abstract class BaseModuleDialog(
    project: Project,
    defaults: Map<Option, String>,
    private val nameLabel: String,
    private val nameHint: String? = null
) : DialogWrapper(project) {

    private val nameField = JBTextField(30)
    private val optionFields = Option.entries.associateWith { JBTextField(defaults.getValue(it), 30) }

    protected abstract fun addModules(form: FormBuilder)
    protected abstract fun moduleGroups(): List<ModuleGroup>
    protected abstract fun checkModules(): ValidationInfo?

    /** Return text to show under Base package, or null for no preview. */
    protected open fun packagePreview(basePackage: String): String? = null

    val request: ModuleRequest
        get() = ModuleRequest(optionFields.mapValues { it.value.text.trim() }, moduleGroups())

    protected val moduleName: String
        get() = nameField.text.trim()

    override fun createCenterPanel(): JComponent {
        val label = JBLabel(nameLabel).apply {
            labelFor = nameField
            if (nameHint != null) {
                icon = AllIcons.General.ContextHelp
                horizontalTextPosition = SwingConstants.LEFT // icon after the text
                toolTipText = nameHint
            }
        }
        val form = FormBuilder.createFormBuilder().addLabeledComponent(label, nameField)

        optionFields.forEach { (option, field) ->
            form.addLabeledComponent(MyBundle.message("option.${option.name}"), field)
            if (option == Option.BASE_PACKAGE) addPackagePreview(form, field)
        }
        form.addSeparator()
        addModules(form)
        return JBScrollPane(form.panel).apply { preferredSize = JBUI.size(650, 600) }
    }

    private fun addPackagePreview(form: FormBuilder, packageField: JBTextField) {
        fun currentText() = packagePreview(packageField.text.trim())

        val initial = currentText() ?: return
        val preview = JBLabel(initial).apply { foreground = UIUtil.getContextHelpForeground() }
        form.addComponentToRightColumn(preview)

        val listener = object : DocumentAdapter() {
            override fun textChanged(e: DocumentEvent) {
                preview.text = currentText().orEmpty()
            }
        }
        nameField.document.addDocumentListener(listener)
        packageField.document.addDocumentListener(listener)
    }

    override fun getPreferredFocusedComponent(): JComponent = nameField

    override fun doValidate(): ValidationInfo? {
        if (!MODULE_PATH.matches(moduleName)) {
            return ValidationInfo(MyBundle.message("error.invalid.parent"), nameField)
        }
        for ((option, field) in optionFields) {
            if (!option.regex.matches(field.text.trim())) {
                return ValidationInfo(MyBundle.message("error.invalid.option"), field)
            }
        }
        return checkModules()
    }
}