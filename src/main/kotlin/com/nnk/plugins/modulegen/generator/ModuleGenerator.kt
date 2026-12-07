package com.nnk.plugins.modulegen.generator

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.externalSystem.importing.ImportSpecBuilder
import com.intellij.openapi.externalSystem.util.ExternalSystemUtil
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.nnk.plugins.modulegen.MyBundle
import com.nnk.plugins.modulegen.model.ModuleRequest
import com.nnk.plugins.modulegen.model.Option
import com.nnk.plugins.modulegen.model.Role
import com.nnk.plugins.modulegen.model.canDependOn
import org.jetbrains.plugins.gradle.util.GradleConstants

object ModuleGenerator {

    fun generate(project: Project, folder: VirtualFile, request: ModuleRequest) {
        val basePath = project.basePath ?: return
        val root = LocalFileSystem.getInstance().refreshAndFindFileByPath(basePath) ?: return
        val clicked = VfsUtil.getRelativePath(folder, root)
            ?: return showMessage(project, MyBundle.message("error.outside.project"))
        val document = root.findChild("settings.gradle.kts")
            ?.let { FileDocumentManager.getInstance().getDocument(it) }
            ?: return showMessage(project, MyBundle.message("error.no.settings"))

        val basePackage = request.options.getValue(Option.BASE_PACKAGE)
        val skipped = mutableListOf<String>()
        val unlinked = mutableListOf<String>()

        WriteCommandAction.runWriteCommandAction(project, MyBundle.message("dialog.title"), null, {
            for (group in request.groups) {
                val parent = resolve(clicked, group.path)
                val api = group.children.firstOrNull { it.role == Role.API }

                for (child in group.children) {
                    val path = "$parent/${child.name}"
                    val module = VfsUtil.createDirectoryIfMissing(root, path) ?: continue
                    if (module.findChild("build.gradle.kts") != null || module.findChild("build.gradle") != null) {
                        skipped += path // never overwrite an existing module
                        continue
                    }

                    val pkg = packageName(basePackage, group.packageSegments, child)

                    val dependencies = mutableListOf<String>()
                    if (child.role == Role.IMPLEMENTATION && api != null) {
                        if (canDependOn(child.type, api.type)) {
                            dependencies += gradlePath("$parent/${api.name}")
                        } else {
                            unlinked += "$path -> ${api.name}"
                        }
                    }

                    val buildFile = module.createChildData(this, "build.gradle.kts")
                    VfsUtil.saveText(buildFile, buildScript(child.type, pkg, request.options, dependencies))
                    if (module.findChild(".gitignore") == null) {
                        val gitignore = module.createChildData(this, ".gitignore")
                        VfsUtil.saveText(gitignore, "/build\n")
                    }
                    VfsUtil.createDirectoryIfMissing(module, "src/main/kotlin/" + pkg.replace('.', '/'))

                    val include = "include(\"${gradlePath(path)}\")"
                    if (include !in document.text) {
                        val newLine = if (document.text.endsWith("\n")) "" else "\n"
                        document.insertString(document.textLength, "$newLine$include\n")
                    }
                }
            }
            FileDocumentManager.getInstance().saveDocument(document)
        })

        val notes = buildList {
            if (skipped.isNotEmpty()) add(MyBundle.message("info.skipped", skipped.joinToString()))
            if (unlinked.isNotEmpty()) add(MyBundle.message("info.unlinked", unlinked.joinToString()))
        }
        if (notes.isNotEmpty()) showMessage(project, notes.joinToString("\n"))
        ExternalSystemUtil.refreshProject(basePath, ImportSpecBuilder(project, GradleConstants.SYSTEM_ID))
    }

    /** A leading ':' means "from the project root"; otherwise relative to the clicked folder. */
    private fun resolve(clicked: String, input: String): String {
        val path = input.replace(':', '/')
        return if (path.startsWith("/")) {
            path.removePrefix("/")
        } else {
            listOf(clicked, path).filter { it.isNotEmpty() }.joinToString("/")
        }
    }

    private fun gradlePath(path: String) = ":" + path.replace('/', ':')

    private fun showMessage(project: Project, message: String) {
        Messages.showInfoMessage(project, message, MyBundle.message("dialog.title"))
    }
}