package com.melisse.smop.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.melisse.smop.domain.model.CycleEntry
import com.melisse.smop.domain.model.DailyCheckIn
import com.melisse.smop.domain.model.DailyFlowEntry
import com.melisse.smop.domain.model.FlowIntensity
import com.melisse.smop.domain.model.MealType
import com.melisse.smop.domain.model.ReasonImpact
import com.melisse.smop.domain.model.RecipeItem
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.domain.model.ScoreReason
import com.melisse.smop.domain.model.SmopVerdict
import com.melisse.smop.domain.model.SymptomCategory
import com.melisse.smop.domain.model.SymptomDefinition
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
private data class StoredReason(
  val label: String,
  val detail: String,
  val impact: String
)

class MelisseDatabaseHelper(context: Context) : SQLiteOpenHelper(
  context,
  DATABASE_NAME,
  null,
  DATABASE_VERSION
) {
  private val json = Json { ignoreUnknownKeys = true }

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE cycles (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        start_date TEXT NOT NULL,
        end_date TEXT,
        flow TEXT NOT NULL,
        note TEXT NOT NULL,
        exclude_from_stats INTEGER NOT NULL DEFAULT 0
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE daily_checkins (
        date TEXT PRIMARY KEY,
        stress INTEGER NOT NULL,
        mood INTEGER NOT NULL,
        energy INTEGER NOT NULL,
        sleep INTEGER NOT NULL,
        symptoms_json TEXT NOT NULL,
        note TEXT NOT NULL
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE scan_history (
        barcode TEXT PRIMARY KEY,
        name TEXT NOT NULL,
        brand TEXT NOT NULL,
        image_url TEXT,
        nutriscore_grade TEXT,
        nova_group INTEGER,
        kcal REAL,
        carbs REAL,
        sugars REAL,
        fiber REAL,
        protein REAL,
        fat REAL,
        saturated_fat REAL,
        salt REAL,
        ingredients_text TEXT,
        additives_json TEXT NOT NULL,
        flagged_json TEXT NOT NULL,
        smop_score INTEGER NOT NULL,
        verdict TEXT NOT NULL,
        glycemic_estimate TEXT NOT NULL,
        reasons_json TEXT NOT NULL,
        pairing_advice TEXT NOT NULL,
        scanned_at INTEGER NOT NULL
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE recipe_favorites (
        recipe_id TEXT PRIMARY KEY
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE custom_symptoms (
        name TEXT PRIMARY KEY,
        category TEXT NOT NULL
      )
      """.trimIndent()
    )

    createCustomRecipesTable(db)
    createDailyFlowTables(db)
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    if (oldVersion < 2) {
      createCustomRecipesTable(db)
    }
    if (oldVersion < 3) {
      db.execSQL("ALTER TABLE cycles ADD COLUMN exclude_from_stats INTEGER NOT NULL DEFAULT 0")
    }
    if (oldVersion < 4) {
      createDailyFlowTables(db)
      migrateLegacyCyclesToDailyFlows(db)
    }
  }

  private fun createDailyFlowTables(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS daily_flows (
        date TEXT PRIMARY KEY,
        flow TEXT NOT NULL,
        note TEXT NOT NULL DEFAULT ''
      )
      """.trimIndent()
    )
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS cycle_exclusions (
        start_date TEXT PRIMARY KEY
      )
      """.trimIndent()
    )
  }

  private fun migrateLegacyCyclesToDailyFlows(db: SQLiteDatabase) {
    data class LegacyCycleRow(
      val start: LocalDate,
      val end: LocalDate?,
      val flow: FlowIntensity,
      val note: String,
      val excludeFromStats: Boolean
    )

    val rows = mutableListOf<LegacyCycleRow>()
    runCatching {
      db.rawQuery(
        "SELECT start_date, end_date, flow, note, exclude_from_stats FROM cycles ORDER BY start_date ASC",
        null
      ).use { cursor ->
        while (cursor.moveToNext()) {
          val start = runCatching { LocalDate.parse(cursor.getString(0)) }.getOrNull() ?: continue
          val end = cursor.getString(1)?.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
          }
          val flow = FlowIntensity.fromStorage(cursor.getString(2)) ?: FlowIntensity.NORMAL
          val note = cursor.getString(3) ?: ""
          val exclude = cursor.getInt(4) != 0
          rows += LegacyCycleRow(start, end, flow, note, exclude)
        }
      }
    }

    val today = LocalDate.now()
    rows.forEachIndexed { index, row ->
      val nextStart = rows.getOrNull(index + 1)?.start
      val rawEnd = row.end ?: minOf(today, row.start.plusDays(3))
      val cappedEnd = if (nextStart != null) {
        minOf(rawEnd, nextStart.minusDays(2))
      } else {
        rawEnd
      }
      val finalEnd = if (cappedEnd.isBefore(row.start)) row.start else cappedEnd

      var cur = row.start
      var guard = 0
      while (!cur.isAfter(finalEnd) && guard < 20) {
        val values = ContentValues().apply {
          put("date", cur.toString())
          put("flow", row.flow.name)
          put("note", if (cur == row.start) row.note else "")
        }
        db.insertWithOnConflict("daily_flows", null, values, SQLiteDatabase.CONFLICT_IGNORE)
        cur = cur.plusDays(1)
        guard++
      }

      if (row.excludeFromStats) {
        val exclValues = ContentValues().apply {
          put("start_date", row.start.toString())
        }
        db.insertWithOnConflict("cycle_exclusions", null, exclValues, SQLiteDatabase.CONFLICT_IGNORE)
      }
    }
  }

  private fun createCustomRecipesTable(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS custom_recipes (
        id TEXT PRIMARY KEY,
        title TEXT NOT NULL,
        meal_type TEXT NOT NULL,
        prep_minutes INTEGER NOT NULL,
        kcal_approx INTEGER NOT NULL,
        protein_g INTEGER NOT NULL,
        fiber_g INTEGER NOT NULL,
        carbs_g INTEGER NOT NULL,
        glycemic_label TEXT NOT NULL,
        smop_score INTEGER NOT NULL,
        tags_json TEXT NOT NULL,
        why_smop TEXT NOT NULL,
        plate_order_tip TEXT NOT NULL,
        ingredients_json TEXT NOT NULL,
        steps_json TEXT NOT NULL
      )
      """.trimIndent()
    )
  }

  fun getAllCycles(): List<CycleEntry> {
    val result = mutableListOf<CycleEntry>()
    readableDatabase.rawQuery(
      "SELECT id, start_date, end_date, flow, note, exclude_from_stats FROM cycles ORDER BY start_date DESC",
      null
    ).use { cursor ->
      while (cursor.moveToNext()) {
        val id = cursor.getLong(0)
        val start = LocalDate.parse(cursor.getString(1))
        val end = cursor.getString(2)?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
        val flow = FlowIntensity.fromStorage(cursor.getString(3)) ?: FlowIntensity.NORMAL
        val note = cursor.getString(4) ?: ""
        val exclude = cursor.getInt(5) != 0
        result += CycleEntry(
          id = id,
          startDate = start,
          endDate = end,
          flow = flow,
          note = note,
          excludeFromStats = exclude
        )
      }
    }
    return result
  }

  fun getAllDailyFlows(): List<DailyFlowEntry> {
    val result = mutableListOf<DailyFlowEntry>()
    readableDatabase.rawQuery(
      "SELECT date, flow, note FROM daily_flows ORDER BY date DESC",
      null
    ).use { cursor ->
      while (cursor.moveToNext()) {
        val date = runCatching { LocalDate.parse(cursor.getString(0)) }.getOrNull() ?: continue
        val flow = FlowIntensity.fromStorage(cursor.getString(1)) ?: continue
        val note = cursor.getString(2) ?: ""
        result += DailyFlowEntry(date = date, flow = flow, note = note)
      }
    }
    return result
  }

  fun upsertDailyFlow(entry: DailyFlowEntry) {
    val values = ContentValues().apply {
      put("date", entry.date.toString())
      put("flow", entry.flow.name)
      put("note", entry.note)
    }
    writableDatabase.insertWithOnConflict("daily_flows", null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun deleteDailyFlow(date: LocalDate) {
    writableDatabase.delete("daily_flows", "date = ?", arrayOf(date.toString()))
  }

  fun deleteDailyFlowsInRange(startDate: LocalDate, endDate: LocalDate) {
    writableDatabase.delete(
      "daily_flows",
      "date >= ? AND date <= ?",
      arrayOf(startDate.toString(), endDate.toString())
    )
  }

  fun getExcludedCycleStartDates(): Set<LocalDate> {
    val result = mutableSetOf<LocalDate>()
    readableDatabase.rawQuery("SELECT start_date FROM cycle_exclusions", null).use { cursor ->
      while (cursor.moveToNext()) {
        runCatching { LocalDate.parse(cursor.getString(0)) }.getOrNull()?.let { result += it }
      }
    }
    return result
  }

  fun setCycleExcluded(startDate: LocalDate, excluded: Boolean) {
    if (excluded) {
      val values = ContentValues().apply { put("start_date", startDate.toString()) }
      writableDatabase.insertWithOnConflict("cycle_exclusions", null, values, SQLiteDatabase.CONFLICT_IGNORE)
    } else {
      writableDatabase.delete("cycle_exclusions", "start_date = ?", arrayOf(startDate.toString()))
    }
  }

  fun hasAnyLogForDate(date: LocalDate): Boolean {
    val dateKey = date.toString()
    readableDatabase.rawQuery(
      "SELECT 1 FROM daily_checkins WHERE date = ? LIMIT 1",
      arrayOf(dateKey)
    ).use { c ->
      if (c.moveToFirst()) return true
    }
    readableDatabase.rawQuery(
      "SELECT 1 FROM daily_flows WHERE date = ? LIMIT 1",
      arrayOf(dateKey)
    ).use { c ->
      if (c.moveToFirst()) return true
    }
    return false
  }

  fun upsertCycle(entry: CycleEntry): Long {
    val values = ContentValues().apply {
      put("start_date", entry.startDate.toString())
      put("end_date", entry.endDate?.toString())
      put("flow", entry.flow.name)
      put("note", entry.note)
      put("exclude_from_stats", if (entry.excludeFromStats) 1 else 0)
    }
    return if (entry.id > 0L) {
      writableDatabase.update("cycles", values, "id = ?", arrayOf(entry.id.toString()))
      entry.id
    } else {
      writableDatabase.insert("cycles", null, values)
    }
  }

  fun deleteCycle(id: Long) {
    writableDatabase.delete("cycles", "id = ?", arrayOf(id.toString()))
  }

  fun getAllCheckIns(): List<DailyCheckIn> {
    val result = mutableListOf<DailyCheckIn>()
    readableDatabase.rawQuery(
      "SELECT date, stress, mood, energy, sleep, symptoms_json, note FROM daily_checkins ORDER BY date DESC",
      null
    ).use { cursor ->
      while (cursor.moveToNext()) {
        val date = LocalDate.parse(cursor.getString(0))
        val stress = cursor.getInt(1)
        val mood = cursor.getInt(2)
        val energy = cursor.getInt(3)
        val sleep = cursor.getInt(4)
        val symptomsJson = cursor.getString(5) ?: "{}"
        val symptoms = runCatching {
          json.decodeFromString<Map<String, Int>>(symptomsJson)
        }.getOrDefault(emptyMap())
        val note = cursor.getString(6) ?: ""
        result += DailyCheckIn(
          date = date,
          stress = stress,
          mood = mood,
          energy = energy,
          sleep = sleep,
          symptoms = symptoms,
          note = note
        )
      }
    }
    return result
  }

  fun upsertCheckIn(checkIn: DailyCheckIn) {
    val values = ContentValues().apply {
      put("date", checkIn.date.toString())
      put("stress", checkIn.stress)
      put("mood", checkIn.mood)
      put("energy", checkIn.energy)
      put("sleep", checkIn.sleep)
      put("symptoms_json", json.encodeToString(checkIn.symptoms))
      put("note", checkIn.note)
    }
    writableDatabase.insertWithOnConflict("daily_checkins", null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun getCustomSymptoms(): List<SymptomDefinition> {
    val result = mutableListOf<SymptomDefinition>()
    readableDatabase.rawQuery("SELECT name, category FROM custom_symptoms ORDER BY name ASC", null).use { cursor ->
      while (cursor.moveToNext()) {
        val name = cursor.getString(0)
        val category = runCatching { SymptomCategory.valueOf(cursor.getString(1)) }
          .getOrDefault(SymptomCategory.PEAU_HORMONAL)
        result += SymptomDefinition(name = name, category = category)
      }
    }
    return result
  }

  fun addCustomSymptom(definition: SymptomDefinition) {
    val values = ContentValues().apply {
      put("name", definition.name)
      put("category", definition.category.name)
    }
    writableDatabase.insertWithOnConflict("custom_symptoms", null, values, SQLiteDatabase.CONFLICT_IGNORE)
  }

  fun getScanHistory(): List<ScannedProduct> {
    val result = mutableListOf<ScannedProduct>()
    readableDatabase.rawQuery(
      """
      SELECT barcode, name, brand, image_url, nutriscore_grade, nova_group,
             kcal, carbs, sugars, fiber, protein, fat, saturated_fat, salt,
             ingredients_text, additives_json, flagged_json, smop_score, verdict,
             glycemic_estimate, reasons_json, pairing_advice, scanned_at
      FROM scan_history ORDER BY scanned_at DESC LIMIT 40
      """.trimIndent(),
      null
    ).use { c ->
      while (c.moveToNext()) {
        val additives = runCatching { json.decodeFromString<List<String>>(c.getString(15)) }.getOrDefault(emptyList())
        val flagged = runCatching { json.decodeFromString<List<String>>(c.getString(16)) }.getOrDefault(emptyList())
        val reasons = runCatching {
          json.decodeFromString<List<StoredReason>>(c.getString(20)).map {
            ScoreReason(
              label = it.label,
              detail = it.detail,
              impact = runCatching { ReasonImpact.valueOf(it.impact) }.getOrDefault(ReasonImpact.NEUTRE)
            )
          }
        }.getOrDefault(emptyList())
        result += ScannedProduct(
          barcode = c.getString(0),
          name = c.getString(1),
          brand = c.getString(2),
          imageUrl = c.getString(3),
          nutriscoreGrade = c.getString(4),
          novaGroup = if (c.isNull(5)) null else c.getInt(5),
          kcal = if (c.isNull(6)) null else c.getDouble(6),
          carbs = if (c.isNull(7)) null else c.getDouble(7),
          sugars = if (c.isNull(8)) null else c.getDouble(8),
          fiber = if (c.isNull(9)) null else c.getDouble(9),
          protein = if (c.isNull(10)) null else c.getDouble(10),
          fat = if (c.isNull(11)) null else c.getDouble(11),
          saturatedFat = if (c.isNull(12)) null else c.getDouble(12),
          salt = if (c.isNull(13)) null else c.getDouble(13),
          ingredientsText = c.getString(14),
          additives = additives,
          flaggedIngredients = flagged,
          smopScore = c.getInt(17),
          verdict = runCatching { SmopVerdict.valueOf(c.getString(18)) }.getOrDefault(SmopVerdict.A_EQUILIBRER),
          glycemicEstimate = c.getString(19),
          reasons = reasons,
          pairingAdvice = c.getString(21),
          scannedAtEpochMs = c.getLong(22)
        )
      }
    }
    return result
  }

  fun upsertScannedProduct(product: ScannedProduct) {
    val storedReasons = product.reasons.map { StoredReason(it.label, it.detail, it.impact.name) }
    val values = ContentValues().apply {
      put("barcode", product.barcode)
      put("name", product.name)
      put("brand", product.brand)
      put("image_url", product.imageUrl)
      put("nutriscore_grade", product.nutriscoreGrade)
      if (product.novaGroup != null) put("nova_group", product.novaGroup) else putNull("nova_group")
      putNullableDouble("kcal", product.kcal)
      putNullableDouble("carbs", product.carbs)
      putNullableDouble("sugars", product.sugars)
      putNullableDouble("fiber", product.fiber)
      putNullableDouble("protein", product.protein)
      putNullableDouble("fat", product.fat)
      putNullableDouble("saturated_fat", product.saturatedFat)
      putNullableDouble("salt", product.salt)
      put("ingredients_text", product.ingredientsText)
      put("additives_json", json.encodeToString(product.additives))
      put("flagged_json", json.encodeToString(product.flaggedIngredients))
      put("smop_score", product.smopScore)
      put("verdict", product.verdict.name)
      put("glycemic_estimate", product.glycemicEstimate)
      put("reasons_json", json.encodeToString(storedReasons))
      put("pairing_advice", product.pairingAdvice)
      put("scanned_at", product.scannedAtEpochMs)
    }
    writableDatabase.insertWithOnConflict("scan_history", null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun deleteScanHistoryItem(barcode: String) {
    writableDatabase.delete("scan_history", "barcode = ?", arrayOf(barcode))
  }

  fun getFavoriteRecipeIds(): Set<String> {
    val ids = mutableSetOf<String>()
    readableDatabase.rawQuery("SELECT recipe_id FROM recipe_favorites", null).use { cursor ->
      while (cursor.moveToNext()) {
        ids += cursor.getString(0)
      }
    }
    return ids
  }

  fun setRecipeFavorite(recipeId: String, isFavorite: Boolean) {
    if (isFavorite) {
      val values = ContentValues().apply { put("recipe_id", recipeId) }
      writableDatabase.insertWithOnConflict("recipe_favorites", null, values, SQLiteDatabase.CONFLICT_IGNORE)
    } else {
      writableDatabase.delete("recipe_favorites", "recipe_id = ?", arrayOf(recipeId))
    }
  }

  fun getCustomRecipes(): List<RecipeItem> {
    val list = mutableListOf<RecipeItem>()
    readableDatabase.rawQuery(
      """
      SELECT id, title, meal_type, prep_minutes, kcal_approx, protein_g, fiber_g, carbs_g,
             glycemic_label, smop_score, tags_json, why_smop, plate_order_tip, ingredients_json, steps_json
      FROM custom_recipes ORDER BY rowid DESC
      """.trimIndent(),
      null
    ).use { c ->
      while (c.moveToNext()) {
        val mealType = runCatching { MealType.valueOf(c.getString(2)) }.getOrDefault(MealType.DEJEUNER)
        val tags = runCatching { json.decodeFromString<List<String>>(c.getString(10)) }.getOrDefault(emptyList())
        val ingredients = runCatching { json.decodeFromString<List<String>>(c.getString(13)) }.getOrDefault(emptyList())
        val steps = runCatching { json.decodeFromString<List<String>>(c.getString(14)) }.getOrDefault(emptyList())
        list += RecipeItem(
          id = c.getString(0),
          title = c.getString(1),
          mealType = mealType,
          prepMinutes = c.getInt(3),
          kcalApprox = c.getInt(4),
          proteinG = c.getInt(5),
          fiberG = c.getInt(6),
          carbsG = c.getInt(7),
          glycemicLabel = c.getString(8),
          smopScore = c.getInt(9),
          tags = tags,
          whySmop = c.getString(11),
          plateOrderTip = c.getString(12),
          ingredients = ingredients,
          steps = steps,
          isCustom = true
        )
      }
    }
    return list
  }

  fun upsertCustomRecipe(recipe: RecipeItem) {
    val values = ContentValues().apply {
      put("id", recipe.id)
      put("title", recipe.title)
      put("meal_type", recipe.mealType.name)
      put("prep_minutes", recipe.prepMinutes)
      put("kcal_approx", recipe.kcalApprox)
      put("protein_g", recipe.proteinG)
      put("fiber_g", recipe.fiberG)
      put("carbs_g", recipe.carbsG)
      put("glycemic_label", recipe.glycemicLabel)
      put("smop_score", recipe.smopScore)
      put("tags_json", json.encodeToString(recipe.tags))
      put("why_smop", recipe.whySmop)
      put("plate_order_tip", recipe.plateOrderTip)
      put("ingredients_json", json.encodeToString(recipe.ingredients))
      put("steps_json", json.encodeToString(recipe.steps))
    }
    writableDatabase.insertWithOnConflict("custom_recipes", null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun deleteCustomRecipe(recipeId: String) {
    writableDatabase.delete("custom_recipes", "id = ?", arrayOf(recipeId))
    writableDatabase.delete("recipe_favorites", "recipe_id = ?", arrayOf(recipeId))
  }

  private fun ContentValues.putNullableDouble(key: String, value: Double?) {
    if (value != null) put(key, value) else putNull(key)
  }

  companion object {
    private const val DATABASE_NAME = "melisse_smop.db"
    private const val DATABASE_VERSION = 4
  }
}
