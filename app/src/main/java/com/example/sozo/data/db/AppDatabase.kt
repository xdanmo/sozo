package com.example.sozo.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [PostEntity::class, IdeaEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun postDao(): PostDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ideas ADD COLUMN parentId TEXT DEFAULT NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ideas_parentId ON ideas(parentId)")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sozo.db",
            )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(SeedCallback())
                .build()
    }
}

/**
 * Seeds the database with 10 sample posts so the Library has content on first launch.
 */
private class SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        CoroutineScope(Dispatchers.IO).launch {
            val now = System.currentTimeMillis()
            val seeds = listOf(
                Triple("Morning routines", "What if I wake up at 5am for a month?", listOf("Cold shower first", "No phone for 30 min", "Journaling before coffee")),
                Triple("App ideas", "Random app concepts that hit me at 2am", listOf("A timer that roasts you", "Grocery list with AI suggestions")),
                Triple("Travel bucket list", "Places I need to visit before I settle down", listOf("Tokyo in cherry blossom season", "Iceland northern lights", "Patagonia trek")),
                Triple("Book notes", "Key takeaways from things I've read", listOf("Atomic Habits: systems > goals")),
                Triple("Startup concepts", "Business models worth exploring", emptyList()),
                Triple("Cooking experiments", "Recipes to try and modify", listOf("Sourdough from scratch", "Thai basil chicken but spicier")),
                Triple("Fitness plan", "Getting back in shape, one step at a time", listOf("Run 5K by December", "Bodyweight routine 3x/week")),
                Triple("Gift ideas", "For birthdays and holidays", emptyList()),
                Triple("Design inspiration", "UI patterns and color palettes I love", listOf("Glassmorphism cards", "Squircle everything")),
                Triple("Life questions", "Big things I keep thinking about", listOf("Should I switch careers?", "Where to live next year?")),
            )

            seeds.forEachIndexed { index, (title, desc, ideas) ->
                val postId = UUID.randomUUID().toString()
                val timestamp = now - (index * 3600_000L) // stagger by 1 hour
                db.execSQL(
                    "INSERT INTO posts (id, title, description, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?)",
                    arrayOf<Any>(postId, title, desc, timestamp, timestamp),
                )
                ideas.forEachIndexed { pos, content ->
                    val ideaId = UUID.randomUUID().toString()
                    db.execSQL(
                        "INSERT INTO ideas (id, postId, content, createdAt, position) VALUES (?, ?, ?, ?, ?)",
                        arrayOf<Any>(ideaId, postId, content, timestamp, pos),
                    )
                }
            }
        }
    }
}
