package com.wakem.skills

import com.wakem.core.Project
import com.wakem.core.Skill
import com.wakem.platform.getPlatform
import com.wakem.storage.getStorageService

class SkillLoaderImpl : SkillLoader {
    private val storage = getStorageService()
    private val wakemDir = getPlatform().wakemDir

    private fun resolvePath(path: String): String {
        return if (path.startsWith("/") || path.contains(":\\")) {
            path
        } else {
            if (wakemDir.endsWith("/") || wakemDir.endsWith("\\")) "$wakemDir$path" else "$wakemDir/$path"
        }
    }

    override fun listSkills(project: Project): List<Skill> {
        val skills = mutableListOf<Skill>()
        
        // 1. Load from explicit skillPath
        project.skillPath?.let { path ->
            skills.addAll(discoverSkillsInPath(path))
        }

        // 2. Load from internal sourcePath/.wakem/skills
        project.sourcePath?.let { sourcePath ->
            // Check .wakem/skills
            val internalPath = if (sourcePath.endsWith("/")) "${sourcePath}.wakem/skills" else "$sourcePath/.wakem/skills"
            skills.addAll(discoverSkillsInPath(internalPath))

            // Check sourcePath directly for .md files
            skills.addAll(discoverSkillsInPath(sourcePath))
        }

        // De-duplicate by name if necessary
        return skills.distinctBy { it.name }
    }

    override fun loadSkill(project: Project, name: String): Skill? {
        // Try internal path first (internally managed takes priority)
        project.sourcePath?.let { sourcePath ->
            val internalPath = if (sourcePath.endsWith("/")) "${sourcePath}.wakem/skills" else "$sourcePath/.wakem/skills"
            val skill = loadSkillFromPath(internalPath, name)
            if (skill != null) return skill
        }

        // Try explicit path
        project.skillPath?.let { path ->
            val skill = loadSkillFromPath(path, name)
            if (skill != null) return skill
        }

        return null
    }

    private fun discoverSkillsInPath(path: String): List<Skill> {
        val resolvedPath = resolvePath(path)
        if (!storage.exists(resolvedPath)) return emptyList()
        val files = storage.list(resolvedPath)
        return files.filter { it.endsWith(".md") }.map { filePath ->
            val name = filePath.replace("\\", "/").substringAfterLast("/").removeSuffix(".md")
            Skill(
                id = name,
                name = name,
                description = "",
                content = ""
            )
        }
    }

    private fun loadSkillFromPath(path: String, name: String): Skill? {
        val resolvedPath = resolvePath(path)
        val filePath = if (resolvedPath.endsWith("/") || resolvedPath.endsWith("\\")) "$resolvedPath$name.md" else "$resolvedPath/$name.md"
        val content = storage.load(filePath) ?: return null
        return Skill(
            id = name,
            name = name,
            description = "",
            content = content
        )
    }
}
