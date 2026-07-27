package com.warmly.project

import com.warmly.core.Project

interface ProjectManager {
    fun createProject(name: String, path: String): Project
    fun listProjects(): List<Project>
    fun deleteProject(id: String)
    fun useProject(id: String)
}
