package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserProfileEntity::class,
        EngagementEntity::class,
        AssessmentSessionEntity::class,
        SyncOutboxEntity::class,
        DeliverableEntity::class,
        StrategyCallBookingEntity::class,
        OutcomeSurveyEntity::class,
        PractitionerQueueEntity::class,
        SponsorCohortAggregateEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(ProClarityTypeConverters::class)
abstract class ProClarityDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun engagementDao(): EngagementDao
    abstract fun assessmentSessionDao(): AssessmentSessionDao
    abstract fun syncOutboxDao(): SyncOutboxDao
    abstract fun deliverableDao(): DeliverableDao
    abstract fun strategyCallBookingDao(): StrategyCallBookingDao
    abstract fun outcomeSurveyDao(): OutcomeSurveyDao
    abstract fun practitionerQueueDao(): PractitionerQueueDao
    abstract fun sponsorCohortAggregateDao(): SponsorCohortAggregateDao

    companion object {
        @Volatile
        private var INSTANCE: ProClarityDatabase? = null

        fun getInstance(context: Context): ProClarityDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProClarityDatabase::class.java,
                    "proclarity_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): ProClarityDatabase =
            Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                ProClarityDatabase::class.java
            )
                .allowMainThreadQueries()
                .build()
    }
}
