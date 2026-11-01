package com.example.sozo.data.repo

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.data.db.PostEntity
import java.io.File

/**
 * Stores each post as a readable Markdown document in the selected folder.
 */
class MarkdownStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("sozo_settings", Context.MODE_PRIVATE)
    private val directory = File(appContext.filesDir, "sozo").apply { mkdirs() }

    fun selectedLocationLabel(): String {
        val storedUri = preferences.getString(STORAGE_URI_KEY, null) ?: return "Internal storage / sozo"
        val treeUri = Uri.parse(storedUri)
        val folderName = runCatching {
            appContext.contentResolver.query(
                treeUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        if (!folderName.isNullOrBlank()) return folderName

        val documentId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
        if (documentId.isNullOrBlank()) return "Selected folder"

        val readablePath = documentId
            .replaceFirst(":", "/")
            .replace("/", " / ")
        return readablePath
    }

    fun setStorageUri(uri: Uri?) {
        preferences.edit().apply {
            if (uri == null) remove(STORAGE_URI_KEY) else putString(STORAGE_URI_KEY, uri.toString())
        }.apply()
    }

    fun clearStorageUri() {
        setStorageUri(null)
    }

    fun write(post: PostEntity, ideas: List<IdeaEntity>) {
        val markdown = markdown(post, ideas)
        val selectedTree = preferences.getString(STORAGE_URI_KEY, null)?.let(Uri::parse)
        if (selectedTree == null) {
            fileFor(post.id).writeText(markdown)
        } else {
            val document = findOrCreateDocument(selectedTree, "${post.id}.md")
            appContext.contentResolver.openOutputStream(document, "wt")?.use {
                it.writer().use { writer -> writer.write(markdown) }
            } ?: error("Unable to open the selected storage folder")
        }
    }

    fun markdown(post: PostEntity, ideas: List<IdeaEntity>): String = formatMarkdown(post, ideas)

    fun readAll(): List<Pair<String, String>> {
        val treeUri = preferences.getString(STORAGE_URI_KEY, null)?.let(Uri::parse) ?: return emptyList()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri),
        )
        val files = mutableListOf<Pair<String, String>>()
        appContext.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(1)
                if (!name.endsWith(".md", ignoreCase = true)) continue
                val document = DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(0))
                val content = appContext.contentResolver.openInputStream(document)
                    ?.bufferedReader()?.use { it.readText() }
                if (content != null) files += name.removeSuffix(".md") to content
            }
        }
        return files
    }

    private fun findOrCreateDocument(treeUri: Uri, name: String): Uri =
        findDocument(treeUri, name)
            ?: DocumentsContract.createDocument(
                appContext.contentResolver,
                DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri)),
                "text/markdown",
                name,
            )
            ?: error("Unable to create $name in the selected storage folder")

    private fun findDocument(treeUri: Uri, name: String): Uri? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri),
        )
        appContext.contentResolver.query(
            childrenUri,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            "${DocumentsContract.Document.COLUMN_DISPLAY_NAME} = ?",
            arrayOf(name),
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                return DocumentsContract.buildDocumentUriUsingTree(
                    treeUri,
                    cursor.getString(0),
                )
            }
        }
        return null
    }

    private fun fileFor(postId: String): File = File(directory, "$postId.md")

    companion object {
        private const val STORAGE_URI_KEY = "storage_uri"

        fun formatMarkdown(post: PostEntity, ideas: List<IdeaEntity>): String {
            val headings = ideas.filter { it.parentId == null }
            val headingIds = headings.map { it.id }.toSet()
            val children = ideas.filter { it.parentId != null }.groupBy { it.parentId }
            val content = buildString {
                append("# ").appendLine(post.title.trim())
                appendLine()
                if (post.description.isNotBlank()) {
                    appendLine(post.description.trim())
                    appendLine()
                }

                headings.forEach { heading ->
                    append("## ").appendLine(heading.content.trim())
                    children[heading.id].orEmpty().forEach { child ->
                        append("### ").appendLine(child.content.trim())
                    }
                    appendLine()
                }

                // Preserve orphaned ideas instead of silently losing them in an export.
                ideas.filter { it.parentId != null && it.parentId !in headingIds }
                    .forEach { append("## ").appendLine(it.content.trim()) }
            }
            return content.trimEnd() + "\n"
        }
    }
}
