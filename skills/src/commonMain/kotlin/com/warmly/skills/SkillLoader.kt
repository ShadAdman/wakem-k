package com.warmly.skills

import com.warmly.core.Project
import com.warmly.core.Skill

interface SkillLoader {
    fun listSkills(project: Project): List<Skill>
    fun loadSkill(project: Project, name: String): Skill?
}
