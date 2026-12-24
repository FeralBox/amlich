package com.example.data

import com.example.lunar.VietnameseLunarCalendar
import org.json.JSONArray
import org.json.JSONObject

data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String,
    val birthYear: Int,
) {
    fun lunarAge(currentLunarYear: Int): Int =
        (currentLunarYear - birthYear + 1).coerceAtLeast(1)

    fun canChiYear(): String = VietnameseLunarCalendar.getCanChiYear(birthYear)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("relation", relation)
        put("birthYear", birthYear)
    }

    companion object {
        fun fromJson(obj: JSONObject): FamilyMember? {
            val name = obj.optString("name", "").trim()
            if (name.isEmpty()) return null
            return FamilyMember(
                id = obj.optString("id", System.nanoTime().toString()),
                name = name,
                relation = obj.optString("relation", "").trim(),
                birthYear = obj.optInt("birthYear", 1995),
            )
        }
    }
}

data class FamilyProfile(
    val homeownerName: String = "",
    val homeownerBirthYear: String = "",
    val address: String = "",
    val members: List<FamilyMember> = emptyList(),
) {
    val parsedHomeownerYear: Int?
        get() = homeownerBirthYear.trim().toIntOrNull()?.takeIf { it in 1900..2100 }

    fun homeownerLunarAge(currentLunarYear: Int): Int? =
        parsedHomeownerYear?.let { (currentLunarYear - it + 1).coerceAtLeast(1) }

    fun homeownerCanChi(): String? =
        parsedHomeownerYear?.let { VietnameseLunarCalendar.getCanChiYear(it) }

    val isComplete: Boolean
        get() = homeownerName.isNotBlank() || address.isNotBlank() || members.isNotEmpty()

    fun toJsonString(): String {
        val obj = JSONObject().apply {
            put("homeownerName", homeownerName)
            put("homeownerBirthYear", homeownerBirthYear)
            put("address", address)
            val arr = JSONArray()
            members.forEach { arr.put(it.toJson()) }
            put("members", arr)
        }
        return obj.toString()
    }

    companion object {
        fun fromJsonString(raw: String?): FamilyProfile {
            if (raw.isNullOrBlank()) return FamilyProfile()
            return try {
                val obj = JSONObject(raw)
                val membersArr = obj.optJSONArray("members")
                val membersList = mutableListOf<FamilyMember>()
                if (membersArr != null) {
                    for (i in 0 until membersArr.length()) {
                        val mObj = membersArr.optJSONObject(i) ?: continue
                        FamilyMember.fromJson(mObj)?.let { membersList.add(it) }
                    }
                }
                FamilyProfile(
                    homeownerName = obj.optString("homeownerName", ""),
                    homeownerBirthYear = obj.optString("homeownerBirthYear", ""),
                    address = obj.optString("address", ""),
                    members = membersList,
                )
            } catch (_: Exception) {
                FamilyProfile()
            }
        }
    }
}
