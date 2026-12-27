package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AppCategory
import com.example.data.model.AppCategoryEntry
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.CloudBackup
import com.example.data.model.CustomTheme
import com.example.data.model.CustomWidget
import com.example.data.model.LauncherExtension
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.util.AppMetadataCategorizer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class CloudSyncConnectionState(val label: String) {
    LIVE_SERVER("Live · сервер"),
    LOCAL_CACHE("Локальный кэш"),
    PENDING_UPLOAD("Ожидает выгрузки"),
    OFFLINE_PREVIEW("Офлайн-превью"),
    ERROR("Ошибка Firestore"),
    CONNECTING("Подключение...")
}

data class CloudSyncTelemetry(
    val state: CloudSyncConnectionState = CloudSyncConnectionState.OFFLINE_PREVIEW,
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false,
    val lastSnapshotAtMs: Long = 0L,
    val snapshotCount: Int = 0
)

class LauncherRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Требуется авторизация через Google.")
    }

    fun observeProfile(userId: String): Flow<LauncherProfile> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Mismatch userId" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            LauncherProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: LauncherProfile(userId = uid)
                    } else {
                        LauncherProfile(
                            userId = uid,
                            displayName = auth.currentUser?.displayName?.take(60)?.ifBlank { "Мастер Внутрянки" }
                                ?: "Мастер Внутрянки"
                        )
                    }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureDefaultProfile(userId: String, displayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().take(60).ifBlank { "Мастер Внутрянки" }
                val defaults = LauncherProfile(userId = uid, displayName = safeName)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to defaults.displayName,
                    "activeThemeId" to defaults.activeThemeId,
                    "darkMode" to defaults.darkMode,
                    "accentHex" to defaults.accentHex,
                    "iconShape" to defaults.iconShape,
                    "fontStyle" to defaults.fontStyle,
                    "gridIndex" to defaults.gridIndex,
                    "transitionStyle" to defaults.transitionStyle,
                    "minimalMode" to defaults.minimalMode,
                    "gpuSaverMode" to defaults.gpuSaverMode,
                    "lockScreenIndex" to defaults.lockScreenIndex,
                    "wallpaperStyle" to defaults.wallpaperStyle,
                    "gestures" to defaults.gestures,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ensureDefaultProfile(uid, auth.currentUser?.displayName ?: "Мастер Внутрянки")
            }
            val safeFields = fields.toMutableMap()
            safeFields["updatedAt"] = FieldValue.serverTimestamp()
            ref.update(safeFields).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeFolders(userId: String): Flow<List<LauncherFolder>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/folders"
        emitAll(
            db.collection("users").document(uid).collection("folders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LauncherFolder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveFolder(folder: LauncherFolder): Result<Unit> {
        var docPath = "users/unknown/folders"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("folders")
            val hasExplicitId = folder.id.isNotBlank()
            val safeId = if (hasExplicitId) AppMetadataCategorizer.sanitizeFirestoreDocId(folder.id) else ""
            val ref = if (!hasExplicitId) collection.document() else collection.document(safeId)
            docPath = ref.path
            val safeName = folder.name.trim().take(40).ifBlank { "Папка" }
            val safePackages = folder.packageNames.take(30)
            val existsAlready = if (hasExplicitId) ref.get().await().exists() else false
            if (!existsAlready) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to safeName,
                        "colorHex" to folder.colorHex.take(10),
                        "packageNames" to safePackages,
                        "pageIndex" to folder.pageIndex.coerceIn(0, 10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to safeName,
                        "colorHex" to folder.colorHex.take(10),
                        "packageNames" to safePackages,
                        "pageIndex" to folder.pageIndex.coerceIn(0, 10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeAppCategories(userId: String): Flow<List<AppCategoryEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/appCategories"
        emitAll(
            db.collection("users").document(uid).collection("appCategories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AppCategoryEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveAppCategoryEntry(entry: AppCategoryEntry): Result<Unit> {
        var docPath = "users/unknown/appCategories"
        return try {
            val uid = requireUserId()
            val docId = AppMetadataCategorizer.sanitizeFirestoreDocId(entry.id.ifBlank { entry.packageName })
            val ref = db.collection("users").document(uid).collection("appCategories").document(docId)
            docPath = ref.path
            val safeCategory = AppCategory.fromRaw(entry.category).name
            val safeLabel = entry.appLabel.trim().take(100).ifBlank { entry.packageName.take(100) }
            val safePkg = entry.packageName.trim().take(200)
            val safeSource = entry.source.trim().take(40).ifBlank { "heuristic" }
            val exists = ref.get().await().exists()
            if (!exists) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "packageName" to safePkg,
                        "appLabel" to safeLabel,
                        "category" to safeCategory,
                        "source" to safeSource,
                        "manualOverride" to entry.manualOverride,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "appLabel" to safeLabel,
                        "category" to safeCategory,
                        "source" to safeSource,
                        "manualOverride" to entry.manualOverride,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAppCategoryEntries(entries: List<AppCategoryEntry>): Result<Unit> {
        var docPath = "users/unknown/appCategories"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("appCategories")
            val existingIds = col.get().await().documents.map { it.id }.toSet()
            val chunks = entries.chunked(200)
            for (chunk in chunks) {
                val batch = db.batch()
                for (entry in chunk) {
                    val docId = AppMetadataCategorizer.sanitizeFirestoreDocId(entry.id.ifBlank { entry.packageName })
                    val ref = col.document(docId)
                    docPath = ref.path
                    val safeCategory = AppCategory.fromRaw(entry.category).name
                    val safeLabel = entry.appLabel.trim().take(100).ifBlank { entry.packageName.take(100) }
                    val safePkg = entry.packageName.trim().take(200)
                    val safeSource = entry.source.trim().take(40).ifBlank { "heuristic" }
                    if (docId !in existingIds) {
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "packageName" to safePkg,
                                "appLabel" to safeLabel,
                                "category" to safeCategory,
                                "source" to safeSource,
                                "manualOverride" to entry.manualOverride,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.update(
                            ref,
                            mapOf(
                                "appLabel" to safeLabel,
                                "category" to safeCategory,
                                "source" to safeSource,
                                "manualOverride" to entry.manualOverride,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFolder(folderId: String): Result<Unit> {
        var docPath = "users/unknown/folders/$folderId"
        return try {
            val uid = requireUserId()
            require(folderId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("folders").document(folderId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeCustomThemes(userId: String): Flow<List<CustomTheme>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/customThemes"
        emitAll(
            db.collection("users").document(uid).collection("customThemes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CustomTheme::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveCustomTheme(theme: CustomTheme): Result<Unit> {
        var docPath = "users/unknown/customThemes"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("customThemes").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to theme.name.trim().take(50).ifBlank { "Авторский оттиск" },
                    "darkMode" to theme.darkMode,
                    "backgroundHex" to theme.backgroundHex.take(10),
                    "surfaceHex" to theme.surfaceHex.take(10),
                    "inkHex" to theme.inkHex.take(10),
                    "accentHex" to theme.accentHex.take(10),
                    "iconShape" to theme.iconShape.take(24),
                    "fontKey" to theme.fontKey.take(40),
                    "wallpaperPattern" to theme.wallpaperPattern.take(40),
                    "stickerLabels" to theme.stickerLabels.take(20),
                    "crossPlatformTarget" to theme.crossPlatformTarget.take(32),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertCustomTheme(theme: CustomTheme): Result<Unit> {
        var docPath = "users/unknown/customThemes"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("customThemes")
            val hasExplicitId = theme.id.isNotBlank()
            val safeId = if (hasExplicitId) AppMetadataCategorizer.sanitizeFirestoreDocId(theme.id) else ""
            val ref = if (!hasExplicitId) collection.document() else collection.document(safeId)
            docPath = ref.path
            val safeName = theme.name.trim().take(50).ifBlank { "Авторский оттиск" }
            val safeBg = theme.backgroundHex.take(10).ifBlank { "#F7F5F0" }
            val safeSurface = theme.surfaceHex.take(10).ifBlank { "#ECE8DF" }
            val safeInk = theme.inkHex.take(10).ifBlank { "#141316" }
            val safeAccent = theme.accentHex.take(10).ifBlank { "#2B3440" }
            val safeShape = theme.iconShape.take(24).ifBlank { "STAMP" }
            val safeFont = theme.fontKey.take(40).ifBlank { "Playfair Display" }
            val safeWallpaper = theme.wallpaperPattern.take(40).ifBlank { "StampInk" }
            val safeStickers = theme.stickerLabels.take(20)
            val safeTarget = theme.crossPlatformTarget.take(32).ifBlank { "Android" }
            val existsAlready = if (hasExplicitId) ref.get().await().exists() else false
            if (!existsAlready) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to safeName,
                        "darkMode" to theme.darkMode,
                        "backgroundHex" to safeBg,
                        "surfaceHex" to safeSurface,
                        "inkHex" to safeInk,
                        "accentHex" to safeAccent,
                        "iconShape" to safeShape,
                        "fontKey" to safeFont,
                        "wallpaperPattern" to safeWallpaper,
                        "stickerLabels" to safeStickers,
                        "crossPlatformTarget" to safeTarget,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to safeName,
                        "darkMode" to theme.darkMode,
                        "backgroundHex" to safeBg,
                        "surfaceHex" to safeSurface,
                        "inkHex" to safeInk,
                        "accentHex" to safeAccent,
                        "iconShape" to safeShape,
                        "fontKey" to safeFont,
                        "wallpaperPattern" to safeWallpaper,
                        "stickerLabels" to safeStickers,
                        "crossPlatformTarget" to safeTarget,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeWidgets(userId: String): Flow<List<CustomWidget>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/widgets"
        emitAll(
            db.collection("users").document(uid).collection("widgets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CustomWidget::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addCustomWidget(widget: CustomWidget): Result<Unit> {
        var docPath = "users/unknown/widgets"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("widgets").document()
            docPath = ref.path
            val res = ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to widget.title.trim().take(50).ifBlank { "Виджет" },
                    "widgetType" to widget.widgetType.take(32),
                    "developerName" to widget.developerName.trim().take(50).ifBlank { "Community Dev" },
                    "accentHex" to widget.accentHex.take(10),
                    "bodyText" to widget.bodyText.take(500),
                    "spanCols" to widget.spanCols.coerceIn(1, 5),
                    "spanRows" to widget.spanRows.coerceIn(1, 4),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertCustomWidget(widget: CustomWidget): Result<Unit> {
        var docPath = "users/unknown/widgets"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("widgets")
            val hasExplicitId = widget.id.isNotBlank()
            val safeId = if (hasExplicitId) AppMetadataCategorizer.sanitizeFirestoreDocId(widget.id) else ""
            val ref = if (!hasExplicitId) collection.document() else collection.document(safeId)
            docPath = ref.path
            val existsAlready = if (hasExplicitId) ref.get().await().exists() else false
            if (!existsAlready) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to widget.title.trim().take(50).ifBlank { "Виджет" },
                        "widgetType" to widget.widgetType.take(32),
                        "developerName" to widget.developerName.trim().take(50).ifBlank { "Мастерская" },
                        "accentHex" to widget.accentHex.take(10),
                        "bodyText" to widget.bodyText.take(500),
                        "spanCols" to widget.spanCols.coerceIn(1, 5),
                        "spanRows" to widget.spanRows.coerceIn(1, 4),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to widget.title.trim().take(50).ifBlank { "Виджет" },
                        "widgetType" to widget.widgetType.take(32),
                        "developerName" to widget.developerName.trim().take(50).ifBlank { "Мастерская" },
                        "accentHex" to widget.accentHex.take(10),
                        "bodyText" to widget.bodyText.take(500),
                        "spanCols" to widget.spanCols.coerceIn(1, 5),
                        "spanRows" to widget.spanRows.coerceIn(1, 4),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCustomWidget(widget: CustomWidget): Result<Unit> {
        var docPath = "users/unknown/widgets/${widget.id}"
        return try {
            val uid = requireUserId()
            require(widget.id.isNotBlank()) { "Widget id required" }
            val ref = db.collection("users").document(uid).collection("widgets").document(widget.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "title" to widget.title.trim().take(50).ifBlank { "Виджет" },
                    "widgetType" to widget.widgetType.take(32),
                    "developerName" to widget.developerName.trim().take(50).ifBlank { "Мастерская" },
                    "accentHex" to widget.accentHex.take(10),
                    "bodyText" to widget.bodyText.take(500),
                    "spanCols" to widget.spanCols.coerceIn(1, 5),
                    "spanRows" to widget.spanRows.coerceIn(1, 4),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWidget(widgetId: String): Result<Unit> {
        var docPath = "users/unknown/widgets/$widgetId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("widgets").document(widgetId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeExtensions(userId: String): Flow<List<LauncherExtension>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/extensions"
        emitAll(
            db.collection("users").document(uid).collection("extensions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LauncherExtension::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveExtension(ext: LauncherExtension): Result<Unit> {
        var docPath = "users/unknown/extensions"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("extensions")
            val isNew = ext.id.isBlank()
            val ref = if (isNew) collection.document() else collection.document(ext.id)
            docPath = ref.path
            if (isNew) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to ext.name.trim().take(60).ifBlank { "Расширение" },
                        "category" to ext.category.take(32),
                        "version" to ext.version.take(16).ifBlank { "1.0.0" },
                        "author" to ext.author.trim().take(50).ifBlank { "Vnutryanka" },
                        "enabled" to ext.enabled,
                        "configValues" to ext.configValues,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "enabled" to ext.enabled,
                        "configValues" to ext.configValues,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeBackups(userId: String): Flow<List<CloudBackup>> =
        observeBackupsWithTelemetry(userId).map { it.first }

    fun observeBackupsWithTelemetry(userId: String): Flow<Pair<List<CloudBackup>, CloudSyncTelemetry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/backups"
        emitAll(
            db.collection("users").document(uid).collection("backups")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    val items = snap.toObjects(
                        CloudBackup::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val meta = snap.metadata
                    val state = when {
                        meta.hasPendingWrites() -> CloudSyncConnectionState.PENDING_UPLOAD
                        meta.isFromCache -> CloudSyncConnectionState.LOCAL_CACHE
                        else -> CloudSyncConnectionState.LIVE_SERVER
                    }
                    items to CloudSyncTelemetry(
                        state = state,
                        isFromCache = meta.isFromCache,
                        hasPendingWrites = meta.hasPendingWrites(),
                        lastSnapshotAtMs = System.currentTimeMillis(),
                        snapshotCount = items.size
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createBackup(backup: CloudBackup): Result<Unit> {
        var docPath = "users/unknown/backups"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("backups").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "label" to backup.label.trim().take(60).ifBlank { "Облачный снимок" },
                    "deviceName" to backup.deviceName.trim().take(60).ifBlank { "Android" },
                    "activeThemeId" to backup.activeThemeId.take(64),
                    "gridIndex" to backup.gridIndex.coerceIn(0, 4),
                    "summary" to backup.summary.take(300).ifBlank { "Синхронизация лаунчера" },
                    "snapshotData" to backup.snapshotData,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBackup(backupId: String): Result<Unit> {
        var docPath = "users/unknown/backups/$backupId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("backups").document(backupId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // Collaborative Chat Rooms
    fun observeChatRooms(userId: String): Flow<List<ChatRoom>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "chatRooms"
        emitAll(
            db.collection("chatRooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createChatRoom(title: String, sharedThemeName: String): Result<ChatRoom> {
        var docPath = "chatRooms"
        return try {
            val uid = requireUserId()
            val code = "VN-" + (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
            val ref = db.collection("chatRooms").document(code)
            docPath = ref.path
            val safeTitle = title.trim().take(60).ifBlank { "Мастерская V.nutryanka" }
            val safeTheme = sharedThemeName.trim().take(60)
            ref.set(
                mapOf(
                    "ownerId" to uid,
                    "title" to safeTitle,
                    "inviteCode" to code,
                    "sharedThemeName" to safeTheme,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(
                ChatRoom(
                    id = code,
                    ownerId = uid,
                    title = safeTitle,
                    inviteCode = code,
                    sharedThemeName = safeTheme,
                    memberUids = listOf(uid)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinChatRoomByCode(rawCodeOrLink: String): Result<String> {
        val cleanCode = rawCodeOrLink
            .trim()
            .substringAfterLast("/")
            .uppercase()
            .filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        var docPath = "chatRooms/$cleanCode"
        return try {
            val uid = requireUserId()
            require(cleanCode.length in 4..24) { "Неверный код приглашения" }
            val ref = db.collection("chatRooms").document(cleanCode)
            docPath = ref.path
            ref.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(cleanCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeChatMessages(roomId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "chatRooms/$roomId/messages"
        emitAll(
            db.collection("chatRooms").document(roomId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun sendChatMessage(
        room: ChatRoom,
        senderName: String,
        text: String,
        sharedPresetName: String = "",
        sharedAccentHex: String = ""
    ): Result<Unit> {
        var docPath = "chatRooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            val safeText = text.trim().take(1000)
            require(safeText.isNotEmpty()) { "Сообщение не может быть пустым" }
            val ref = db.collection("chatRooms").document(room.id).collection("messages").document()
            docPath = ref.path
            val members = if (uid in room.memberUids) room.memberUids else (room.memberUids + uid)
            ref.set(
                mapOf(
                    "roomId" to room.id,
                    "senderId" to uid,
                    "senderName" to senderName.trim().take(60).ifBlank { "Участник" },
                    "text" to safeText,
                    "sharedPresetName" to sharedPresetName.take(60),
                    "sharedAccentHex" to sharedAccentHex.take(10),
                    "memberUids" to members.take(25),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
