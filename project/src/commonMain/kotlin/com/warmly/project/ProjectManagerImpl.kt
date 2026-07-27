package com.warmly.project

import com.warmly.core.Project
import com.warmly.platform.getPlatform
import com.warmly.storage.getStorageService
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ProjectManagerImpl : ProjectManager {
    private val platform = getPlatform()
    private val storage = getStorageService()
    private val json = Json { 
        prettyPrint = true 
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val projectsDir = "${platform.warmlyDir}/projects"

    override fun createProject(name: String, description: String, sourcePath: String?, skillPath: String?): Project {
        val project = Project(id = name, name = name, description = description, sourcePath = sourcePath, skillPath = skillPath)
        val projectPath = "$projectsDir/$name/project.json"
        storage.save(projectPath, json.encodeToString(project))
        return project
    }

    override fun listProjects(): List<Project> {
        val projectDirs = storage.list(projectsDir)
        return projectDirs.mapNotNull { dir ->
            val name = dir.substringAfterLast("/")
            getProject(name)
        }
    }

    override fun deleteProject(name: String) {
        val projectDir = "$projectsDir/$name"
        storage.deleteDirectory(projectDir)
    }

    override fun getProject(name: String): Project? {
        val projectPath = "$projectsDir/$name/project.json"
        val content = storage.load(projectPath) ?: return null
        return try {
            json.decodeFromString<Project>(content)
        } catch (e: Exception) {
            null
        }
    }

    override fun updateProject(project: Project) {
        val projectPath = "$projectsDir/${project.name}/project.json"
        storage.save(projectPath, json.encodeToString(project))
    }
}
