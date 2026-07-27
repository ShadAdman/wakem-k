package com.warmly.skills

import com.warmly.core.Project
import com.warmly.core.Skill
import com.warmly.storage.getStorageService

class SkillLoaderImpl : SkillLoader {
    private val storage = getStorageService()

    override fun listSkills(project: Project): List<Skill> {
        val skills = mutableListOf<Skill>()
        
        // 1. Load from explicit skillPath
        project.skillPath?.let { path ->
            skills.addAll(discoverSkillsInPath(path))
        }

        // 2. Load from internal sourcePath/.warmly/skills
        project.sourcePath?.let { sourcePath ->
            val internalPath = if (sourcePath.endsWith("/")) "${sourcePath}.warmly/skills" else "$sourcePath/.warmly/skills"
            skills.addAll(discoverSkillsInPath(internalPath))
        }

        // De-duplicate by name if necessary
        return skills.distinctBy { it.name }
    }

    override fun loadSkill(project: Project, name: String): Skill? {
        // Try internal path first (internally managed takes priority)
        project.sourcePath?.let { sourcePath ->
            val internalPath = if (sourcePath.endsWith("/")) "${sourcePath}.warmly/skills" else "$sourcePath/.warmly/skills"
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
        if (!storage.exists(path)) return emptyList()
        val files = storage.list(path)
        return files.filter { it.endsWith(".md") }.map { filePath ->
            val name = filePath.substringAfterLast("/").removeSuffix(".md")
            Skill(
                id = name,
                name = name,
                description = "",
                content = ""
            )
        }
    }

    private fun loadSkillFromPath(path: String, name: String): Skill? {
        val filePath = if (path.endsWith("/")) "$path$name.md" else "$path/$name.md"
        val content = storage.load(filePath) ?: return null
        return Skill(
            id = name,
            name = name,
            description = "",
            content = content
        )
    }
}
