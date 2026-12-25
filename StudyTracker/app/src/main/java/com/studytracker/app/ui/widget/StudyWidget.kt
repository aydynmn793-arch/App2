package com.studytracker.app.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.studytracker.app.StudyTrackerApp
import com.studytracker.app.utils.Course
import com.studytracker.app.utils.CourseProgress
import com.studytracker.app.utils.DayProgress
import com.studytracker.app.utils.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class StudyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as StudyTrackerApp).repository
        val today = repository.today()
        val progress = withContext(Dispatchers.IO) {
            repository.getDayProgress(today)
        }

        provideContent {
            GlanceTheme {
                WidgetContent(progress)
            }
        }
    }
}

@Composable
private fun WidgetContent(progress: DayProgress) {
    val dateFormatted = try {
        val date = LocalDate.parse(progress.date)
        val formatter = DateTimeFormatter.ofPattern("EEEE  d MMMM", Locale("fa"))
        date.format(formatter)
    } catch (e: Exception) {
        progress.date
    }

    val bgDay = Color(0xFFF7F9FC)
    val bgNight = Color(0xFF0D1B2A)
    val textDay = Color(0xFF1A1C1E)
    val textNight = Color(0xFFE0E6ED)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(day = bgDay, night = bgNight))
            .padding(12.dp)
            .cornerRadius(16.dp)
    ) {
        // Header
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Study Tracker",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ColorProvider(day = textDay, night = textNight)
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "${progress.overallPercent}%",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ColorProvider(day = Color(0xFF4A6FA5), night = Color(0xFF8AB4F8))
                )
            )
        }

        Text(
            text = dateFormatted,
            style = TextStyle(
                fontSize = 11.sp,
                color = ColorProvider(day = Color(0xFF666666), night = Color(0xFFAAAAAA))
            ),
            modifier = GlanceModifier.padding(top = 2.dp, bottom = 6.dp)
        )

        // Overall bar (simple)
        val barColor = when {
            progress.overallPercent >= 80 -> Color(0xFF4CAF50)
            progress.overallPercent >= 40 -> Color(0xFFFF9800)
            else -> Color(0xFFE57373)
        }
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(6.dp)
                .background(ColorProvider(day = Color(0xFFE0E0E0), night = Color(0xFF333333)))
                .cornerRadius(3.dp)
        ) {
            if (progress.overallPercent > 0) {
                val fillWidth = (2.4 * progress.overallPercent).toInt().coerceAtLeast(4)
                Spacer(
                    modifier = GlanceModifier
                        .width(fillWidth.dp)
                        .height(6.dp)
                        .background(ColorProvider(barColor))
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        progress.courses.forEach { courseProgress ->
            CourseSection(courseProgress)
            Spacer(modifier = GlanceModifier.height(6.dp))
        }
    }
}

@Composable
private fun CourseSection(courseProgress: CourseProgress) {
    val course = courseProgress.course
    val bgColor = when (course) {
        Course.THERMO -> ColorProvider(day = Color(0xFFE3F2FD), night = Color(0xFF1A237E))
        Course.BALANCE -> ColorProvider(day = Color(0xFFE8F5E9), night = Color(0xFF1B5E20))
        Course.CHEM -> ColorProvider(day = Color(0xFFFFF3E0), night = Color(0xFF4E342E))
    }
    val textColor = ColorProvider(day = Color(0xFF1A1C1E), night = Color(0xFFFFFFFF))

    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(bgColor)
            .cornerRadius(10.dp)
            .padding(8.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = course.displayNameFa,
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = textColor
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = "${courseProgress.progressPercent}%",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(day = Color(0xFF4A6FA5), night = Color(0xFF8AB4F8))
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        course.stages.forEach { stage ->
            StageRow(
                courseId = course.id,
                stage = stage,
                isChecked = courseProgress.isStageCompleted(stage)
            )
        }
    }
}

@Composable
private fun StageRow(courseId: String, stage: Stage, isChecked: Boolean) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
            .clickable(
                actionRunCallback<ToggleStageAction>(
                    actionParametersOf(
                        courseKey to courseId,
                        stageKey to stage.id
                    )
                )
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckBox(
            checked = isChecked,
            onCheckedChange = actionRunCallback<ToggleStageAction>(
                actionParametersOf(
                    courseKey to courseId,
                    stageKey to stage.id
                )
            )
        )
        Spacer(modifier = GlanceModifier.width(4.dp))
        Text(
            text = stage.displayName,
            style = TextStyle(
                fontSize = 11.sp,
                color = ColorProvider(day = Color(0xFF333333), night = Color(0xFFE0E0E0))
            )
        )
    }
}

val courseKey = ActionParameters.Key<String>("course")
val stageKey = ActionParameters.Key<String>("stage")

class ToggleStageAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val courseId = parameters[courseKey] ?: return
        val stageId = parameters[stageKey] ?: return

        val repository = (context.applicationContext as StudyTrackerApp).repository
        val today = repository.today()

        withContext(Dispatchers.IO) {
            repository.toggleStage(today, courseId, stageId)
        }

        // Update the widget immediately
        StudyWidget().update(context, glanceId)
    }
}

class StudyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudyWidget()
}
