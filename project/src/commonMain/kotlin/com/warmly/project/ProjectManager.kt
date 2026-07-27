package com.warmly.project

import com.warmly.core.Project

interface ProjectManager {
    fun createProject(name: String, description: String = ""): Project
    fun listProjects(): List<Project>
    fun deleteProject(name: String)
    fun getProject(name: String): Project?
}
