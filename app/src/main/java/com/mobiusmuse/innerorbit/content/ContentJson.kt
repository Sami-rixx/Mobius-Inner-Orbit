package com.mobiusmuse.innerorbit.content

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

/** Android's platform JSON implementation; no runtime JSON framework/plugin. */
internal object ContentJson {
    fun encode(snapshot: ContentSnapshot): ByteArray {
        ContentIntegrity.validate(snapshot)
        val root = JSONObject().put("schemaVersion", snapshot.schemaVersion).put("seedVersion", snapshot.seedVersion)
            .put("currentAffirmationId", snapshot.currentAffirmationId ?: JSONObject.NULL)
        root.put("collections", JSONArray().apply {
            snapshot.collections.forEach { c -> put(JSONObject()
                .put("id", c.id).put("name", c.name).put("slug", c.slug).put("description", c.description)
                .put("origin", c.origin.name).put("sortOrder", c.sortOrder)
                .put("createdAt", c.createdAt).put("updatedAt", c.updatedAt)) }
        })
        root.put("affirmations", JSONArray().apply {
            snapshot.affirmations.forEach { a -> put(JSONObject()
                .put("id", a.id).put("collectionId", a.collectionId).put("text", a.text).put("shortText", a.shortText)
                .put("attribution", a.attribution ?: JSONObject.NULL).put("personalNote", a.personalNote ?: JSONObject.NULL)
                .put("isFavourite", a.isFavourite).put("sortOrder", a.sortOrder)
                .put("createdAt", a.createdAt).put("updatedAt", a.updatedAt)) }
        })
        return root.toString(2).toByteArray(Charsets.UTF_8)
    }

    fun decode(bytes: ByteArray): ContentSnapshot {
        try {
            val source = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
            val tokens = JSONTokener(source)
            val root = tokens.nextValue() as? JSONObject ?: throw InvalidContent("Expected object")
            if (tokens.nextClean() != '\u0000') throw InvalidContent("Trailing JSON content")
            val schema = root.integer("schemaVersion")
            if (schema != 1) throw UnsupportedContentVersion(schema) // Never downgrade/overwrite newer documents.
            val collections = root.getJSONArray("collections")
            val affirmations = root.getJSONArray("affirmations")
            val snapshot = ContentSnapshot(schema, root.integer("seedVersion"),
                (0 until collections.length()).map { index ->
                    val c = collections.getJSONObject(index)
                    Collection(c.string("id"), c.string("name"), c.string("slug"), c.string("description"),
                        Origin.valueOf(c.string("origin")), c.integer("sortOrder"), c.long("createdAt"), c.long("updatedAt"))
                },
                (0 until affirmations.length()).map { index ->
                    val a = affirmations.getJSONObject(index)
                    Affirmation(a.string("id"), a.string("collectionId"), a.string("text"), a.string("shortText"),
                        a.nullableString("attribution"), a.nullableString("personalNote"),
                        a.get("isFavourite") as? Boolean ?: throw InvalidContent("Expected favourite boolean"),
                        a.integer("sortOrder"), a.long("createdAt"), a.long("updatedAt"))
                }, root.nullableString("currentAffirmationId"))
            ContentIntegrity.validate(snapshot)
            return snapshot
        } catch (error: JSONException) { throw InvalidContent("Malformed JSON document", error)
        } catch (error: IllegalArgumentException) { throw InvalidContent("Invalid content value", error)
        } catch (error: java.nio.charset.CharacterCodingException) { throw InvalidContent("Invalid UTF-8", error) }
    }

    private fun JSONObject.string(key: String) = get(key) as? String ?: throw InvalidContent("Expected string: $key")
    private fun JSONObject.nullableString(key: String): String? = if (get(key) == JSONObject.NULL) null else string(key)
    private fun JSONObject.long(key: String): Long {
        val value = get(key)
        if (value !is Long && value !is Int) throw InvalidContent("Expected integer: $key")
        return (value as Number).toLong()
    }
    private fun JSONObject.integer(key: String): Int {
        val number = long(key)
        if (number !in Int.MIN_VALUE..Int.MAX_VALUE) throw InvalidContent("Integer overflow: $key")
        return number.toInt()
    }
}
