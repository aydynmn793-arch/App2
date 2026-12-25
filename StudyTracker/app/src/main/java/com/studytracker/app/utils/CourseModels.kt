package com.studytracker.app.utils

enum class Course(
    val id: String,
    val displayNameFa: String,
    val stages: List<Stage>
) {
    THERMO(
        id = "thermo",
        displayNameFa = "ترمودینامیک ۱",
        stages = listOf(Stage.TRAILER, Stage.MAIN, Stage.RECAP)
    ),
    BALANCE(
        id = "balance",
        displayNameFa = "موازنه مواد و انرژی",
        stages = listOf(Stage.TRAILER, Stage.MAIN, Stage.RECAP, Stage.SHORT_STORY)
    ),
    CHEM(
        id = "chem",
        displayNameFa = "شیمی تجزیه",
        stages = listOf(Stage.TRAILER, Stage.MAIN, Stage.RECAP)
    );

    companion object {
        fun fromId(id: String): Course? = entries.find { it.id == id }
        val all = entries.toList()
    }
}

enum class Stage(
    val id: String,
    val displayName: String,
    val descriptionFa: String
) {
    TRAILER(
        id = "trailer",
        displayName = "Trailer",
        descriptionFa = "مرور فشرده و جامع کل درس"
    ),
    MAIN(
        id = "main",
        displayName = "Main Line",
        descriptionFa = "مطالعه عمیق جزوات، ویدئو و تمرین"
    ),
    RECAP(
        id = "recap",
        displayName = "Recap",
        descriptionFa = "حل مجدد سؤالات و مرور نهایی"
    ),
    SHORT_STORY(
        id = "shortstory",
        displayName = "Short Story",
        descriptionFa = "ثبت فرمول‌ها و ارتباط بین دروس"
    );

    companion object {
        fun fromId(id: String): Stage? = entries.find { it.id == id }
    }
}

data class CourseProgress(
    val course: Course,
    val completedStages: Set<String>,
    val totalStages: Int
) {
    val progressPercent: Int
        get() = if (totalStages == 0) 0 else (completedStages.size * 100) / totalStages

    fun isStageCompleted(stage: Stage): Boolean = stage.id in completedStages
}

data class DayProgress(
    val date: String,
    val courses: List<CourseProgress>
) {
    val overallPercent: Int
        get() {
            val total = courses.sumOf { it.totalStages }
            val done = courses.sumOf { it.completedStages.size }
            return if (total == 0) 0 else (done * 100) / total
        }
}
