package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.CopilotServiceTrack
import com.example.domain.model.DeliverableType
import com.example.domain.model.EmploymentOutcomeStatus
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import com.example.domain.model.SyncStatus

class ProClarityTypeConverters {

    private val listSeparator = "\u001F"

    @TypeConverter
    fun fromStringList(list: List<String>): String =
        list.joinToString(separator = listSeparator)

    @TypeConverter
    fun toStringList(serialized: String): List<String> =
        if (serialized.isEmpty()) emptyList()
        else serialized.split(listSeparator).filter { it.isNotEmpty() }

    @TypeConverter
    fun fromAnswersMap(map: Map<String, Int>): String =
        map.entries.sortedBy { it.key }.joinToString(separator = ";") { "${it.key}=${it.value}" }

    @TypeConverter
    fun toAnswersMap(serialized: String): Map<String, Int> {
        if (serialized.isBlank()) return emptyMap()
        return serialized.split(";")
            .mapNotNull { entry ->
                val idx = entry.indexOf('=')
                if (idx <= 0) null
                else {
                    val key = entry.substring(0, idx)
                    val value = entry.substring(idx + 1).toIntOrNull()
                    if (value != null) key to value else null
                }
            }
            .toMap()
    }

    @TypeConverter
    fun fromEngagementStage(stage: EngagementStage): String = stage.name

    @TypeConverter
    fun toEngagementStage(value: String): EngagementStage =
        EngagementStage.entries.firstOrNull { it.name == value } ?: EngagementStage.ONBOARD

    @TypeConverter
    fun fromQuestionnaireType(type: QuestionnaireType): String = type.name

    @TypeConverter
    fun toQuestionnaireType(value: String): QuestionnaireType =
        QuestionnaireType.entries.firstOrNull { it.name == value } ?: QuestionnaireType.DISC_BRIEF

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        SyncStatus.entries.firstOrNull { it.name == value } ?: SyncStatus.PENDING

    @TypeConverter
    fun fromDeliverableType(type: DeliverableType): String = type.name

    @TypeConverter
    fun toDeliverableType(value: String): DeliverableType =
        DeliverableType.entries.firstOrNull { it.name == value } ?: DeliverableType.PDF_REPORT

    @TypeConverter
    fun fromEmploymentOutcomeStatus(status: EmploymentOutcomeStatus): String = status.name

    @TypeConverter
    fun toEmploymentOutcomeStatus(value: String): EmploymentOutcomeStatus =
        EmploymentOutcomeStatus.entries.firstOrNull { it.name == value }
            ?: EmploymentOutcomeStatus.ACTIVELY_INTERVIEWING

    @TypeConverter
    fun fromCopilotServiceTrack(track: CopilotServiceTrack): String = track.name

    @TypeConverter
    fun toCopilotServiceTrack(value: String): CopilotServiceTrack =
        CopilotServiceTrack.entries.firstOrNull { it.name == value }
            ?: CopilotServiceTrack.PRO
}
