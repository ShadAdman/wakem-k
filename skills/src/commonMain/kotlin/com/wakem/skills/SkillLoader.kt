package com.wakem.skills

import com.wakem.core.Project
import com.wakem.core.Skill

interface SkillLoader {
    fun listSkills(project: Project): List<Skill>
    fun loadSkill(project: Project, name: String): Skill?
}
