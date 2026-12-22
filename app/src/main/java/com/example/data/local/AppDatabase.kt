package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.GameItem
import com.example.data.model.GameType

class Converters {
    @TypeConverter
    fun fromGameType(type: GameType?): String? = type?.name

    @TypeConverter
    fun toGameType(value: String?): GameType =
        value?.let { runCatching { GameType.valueOf(it) }.getOrNull() } ?: GameType.GEFORCE_NOW
}

@Database(entities = [GameItem::class], version = 10, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN isHidden INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN favoriteOrder INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN isCustomized INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN nsfwPosterUrl TEXT")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN nsfwLogoUrl TEXT")
                db.execSQL("ALTER TABLE games ADD COLUMN overlayNsfwLogo INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN logoUrl TEXT")
                db.execSQL("ALTER TABLE games ADD COLUMN overlayLogo INTEGER NOT NULL DEFAULT 0")
            }
        }

        internal val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE games ADD COLUMN folderId TEXT")
            }
        }

        // The separate NSFW poster slots are gone: each item keeps one poster and one logo.
        // An existing NSFW poster becomes the single poster when no regular poster was set.
        internal val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE games_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        type TEXT NOT NULL,
                        isGame INTEGER NOT NULL,
                        packageName TEXT,
                        activityName TEXT,
                        launchUrl TEXT,
                        gfnCmsId TEXT,
                        posterUrl TEXT,
                        logoUrl TEXT,
                        overlayLogo INTEGER NOT NULL,
                        heroBannerUrl TEXT,
                        iconUrl TEXT,
                        genre TEXT NOT NULL,
                        publisher TEXT NOT NULL,
                        description TEXT NOT NULL,
                        isFavorite INTEGER NOT NULL,
                        lastPlayedTimestamp INTEGER NOT NULL,
                        playCount INTEGER NOT NULL,
                        customArtworkSource TEXT,
                        tags TEXT NOT NULL,
                        isPinned INTEGER NOT NULL,
                        isHidden INTEGER NOT NULL,
                        isDeleted INTEGER NOT NULL,
                        isCustomized INTEGER NOT NULL,
                        favoriteOrder INTEGER NOT NULL,
                        folderId TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO games_new (
                        id, title, type, isGame, packageName, activityName, launchUrl, gfnCmsId,
                        posterUrl, logoUrl, overlayLogo, heroBannerUrl, iconUrl, genre, publisher,
                        description, isFavorite, lastPlayedTimestamp, playCount, customArtworkSource,
                        tags, isPinned, isHidden, isDeleted, isCustomized, favoriteOrder, folderId
                    )
                    SELECT
                        id, title, type, isGame, packageName, activityName, launchUrl, gfnCmsId,
                        COALESCE(NULLIF(posterUrl, ''), nsfwPosterUrl, posterUrl),
                        COALESCE(logoUrl, nsfwLogoUrl),
                        CASE WHEN overlayLogo != 0 OR overlayNsfwLogo != 0 THEN 1 ELSE 0 END,
                        heroBannerUrl, iconUrl, genre, publisher,
                        description, isFavorite, lastPlayedTimestamp, playCount, customArtworkSource,
                        tags, isPinned, isHidden, isDeleted, isCustomized, favoriteOrder, folderId
                    FROM games
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE games")
                db.execSQL("ALTER TABLE games_new RENAME TO games")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexus_launcher_db"
                ).addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
