package com.warmly.skills

import com.warmly.core.Skill

interface SkillLoader {
    fun loadSkill(path: String): Skill
    fun listSkills(): List<Skill>
}
