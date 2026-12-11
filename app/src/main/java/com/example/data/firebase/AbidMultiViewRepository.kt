package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.GrowthContentType
import com.example.data.model.GrowthMetric
import com.example.data.model.HistoryEntry
import com.example.data.model.LinkCategory
import com.example.data.model.SavedLink
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AbidMultiViewRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeSavedLinks(userId: String): Flow<List<SavedLink>> = flow {
    require(userId.isNotBlank()) { "userId must not be blank" }
    val path = "users/$userId/savedLinks"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("savedLinks")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            SavedLink::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeHistory(userId: String): Flow<List<HistoryEntry>> = flow {
    require(userId.isNotBlank()) { "userId must not be blank" }
    val path = "users/$userId/history"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("history")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(150)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            HistoryEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeGrowthMetrics(userId: String): Flow<List<GrowthMetric>> = flow {
    require(userId.isNotBlank()) { "userId must not be blank" }
    val path = "users/$userId/growthMetrics"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("growthMetrics")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            GrowthMetric::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveLink(
    title: String,
    url: String,
    category: LinkCategory,
    videoId: String = "",
    panelUrls: List<String> = emptyList(),
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedLinks"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim().take(120).ifEmpty { "Saved Link" }
      val cleanUrl = url.trim().take(1000)
      require(cleanUrl.isNotEmpty()) { "URL must not be empty" }
      val cleanVideoId = videoId.trim().take(32)
      val boundedPanels = panelUrls.map { it.trim().take(1000) }.filter { it.isNotEmpty() }.take(100)

      val docRef = db.collection("users").document(uid).collection("savedLinks").document()
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "title" to cleanTitle,
          "url" to cleanUrl,
          "linkType" to category.name,
          "videoId" to cleanVideoId,
          "panelUrls" to boundedPanels,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteSavedLink(linkId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedLinks/$linkId"
    return try {
      val uid = requireUserId()
      require(linkId.isNotBlank()) { "linkId must not be blank" }
      val docRef = db.collection("users").document(uid).collection("savedLinks").document(linkId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun addHistoryEntry(
    title: String,
    url: String,
    category: LinkCategory,
    videoId: String = "",
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history"
    return try {
      val uid = requireUserId()
      val safeCategory =
        if (category == LinkCategory.WORKSPACE) LinkCategory.WEBSITE else category
      val cleanTitle = title.trim().take(160).ifEmpty { url.take(60) }
      val cleanUrl = url.trim().take(1000)
      require(cleanUrl.isNotEmpty()) { "URL must not be empty" }
      val cleanVideoId = videoId.trim().take(32)

      val docRef = db.collection("users").document(uid).collection("history").document()
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "title" to cleanTitle,
          "url" to cleanUrl,
          "entryType" to safeCategory.name,
          "videoId" to cleanVideoId,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteHistoryEntry(historyId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history/$historyId"
    return try {
      val uid = requireUserId()
      require(historyId.isNotBlank()) { "historyId must not be blank" }
      val docRef = db.collection("users").document(uid).collection("history").document(historyId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun clearAllHistory(entries: List<HistoryEntry>): Result<Unit> {
    val uid =
      try {
        requireUserId()
      } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/unauthenticated/history")
        return Result.failure(e)
      }
    return try {
      val chunks = entries.mapNotNull { it.id.takeIf(String::isNotBlank) }.chunked(400)
      for (chunk in chunks) {
        val batch = db.batch()
        for (id in chunk) {
          batch.delete(db.collection("users").document(uid).collection("history").document(id))
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "users/$uid/history")
      Result.failure(e)
    }
  }

  suspend fun addGrowthMetric(
    label: String,
    videoUrl: String,
    videoId: String,
    contentType: GrowthContentType,
    genuineViews: Long,
    subscribers: Long,
    likesCount: Long,
    ctrPercent: Double,
    avgViewDurationSec: Long,
    notes: String,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/growthMetrics"
    return try {
      val uid = requireUserId()
      val cleanLabel = label.trim().take(120)
      require(cleanLabel.isNotEmpty()) { "Label must not be empty" }
      val clampedViews = genuineViews.coerceIn(0L, 10_000_000_000L)
      val clampedSubs = subscribers.coerceIn(0L, 1_000_000_000L)
      val clampedLikes = likesCount.coerceIn(0L, 1_000_000_000L)
      val clampedCtr = ctrPercent.coerceIn(0.0, 100.0)
      val clampedDuration = avgViewDurationSec.coerceIn(0L, 86_400L)

      val docRef = db.collection("users").document(uid).collection("growthMetrics").document()
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "label" to cleanLabel,
          "videoUrl" to videoUrl.trim().take(1000),
          "videoId" to videoId.trim().take(32),
          "contentType" to contentType.name,
          "genuineViews" to clampedViews,
          "subscribers" to clampedSubs,
          "likesCount" to clampedLikes,
          "ctrPercent" to clampedCtr,
          "avgViewDurationSec" to clampedDuration,
          "notes" to notes.trim().take(500),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateGrowthMetric(
    metricId: String,
    genuineViews: Long,
    subscribers: Long,
    likesCount: Long,
    ctrPercent: Double,
    avgViewDurationSec: Long,
    notes: String,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/growthMetrics/$metricId"
    return try {
      val uid = requireUserId()
      require(metricId.isNotBlank()) { "metricId must not be blank" }
      val docRef = db.collection("users").document(uid).collection("growthMetrics").document(metricId)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "genuineViews" to genuineViews.coerceIn(0L, 10_000_000_000L),
            "subscribers" to subscribers.coerceIn(0L, 1_000_000_000L),
            "likesCount" to likesCount.coerceIn(0L, 1_000_000_000L),
            "ctrPercent" to ctrPercent.coerceIn(0.0, 100.0),
            "avgViewDurationSec" to avgViewDurationSec.coerceIn(0L, 86_400L),
            "notes" to notes.trim().take(500),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteGrowthMetric(metricId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/growthMetrics/$metricId"
    return try {
      val uid = requireUserId()
      require(metricId.isNotBlank()) { "metricId must not be blank" }
      val docRef = db.collection("users").document(uid).collection("growthMetrics").document(metricId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
