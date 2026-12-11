/*
 *
 *   Copyright 2026 soul_99 (suIMD)
 *
 *   Licensed under the GNU General Public License v3.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.gnu.org/licenses/gpl-3.0
 *
 */
package com.android.geto.framework.assetmanager

import com.android.geto.domain.model.AppSettingTemplate
import com.android.geto.domain.model.SettingType
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Reads AppSettingTemplates.json into templates — r32a.
 *
 * ⚠ **org.json, not Gson, on purpose.** Gson filled the model by reflection, and R8 renamed what
 * that reflection needed: every release build of v3 got `LinkedTreeMap`s back instead of templates
 * and crashed the moment the Setting template dialog drew one. org.json reads keys by string and
 * builds the model by hand, so there is nothing here for R8 to rename. Do not bring Gson back for
 * this file without keep rules for `TypeToken` and the model's fields.
 *
 * Silent by design, like the Gson version it replaces: malformed JSON gives an empty list. One bad
 * entry — an unknown `settingType`, a missing or null field, an element that is not an object —
 * is skipped on its own, so the other templates still show.
 *
 * No Android imports, so tools/host-tests compiles and runs it.
 */
internal fun parseAppSettingTemplates(json: String): List<AppSettingTemplate> {
    val entries = try {
        JSONArray(json)
    } catch (_: JSONException) {
        return emptyList()
    }

    return (0 until entries.length()).mapNotNull { index ->
        entries.optJSONObject(index)?.toAppSettingTemplate()
    }
}

private fun JSONObject.toAppSettingTemplate(): AppSettingTemplate? = try {
    buildTemplate()
} catch (_: JSONException) {
    // A value of the wrong JSON type.
    null
} catch (_: IllegalArgumentException) {
    // SettingType.valueOf on a name that is not a constant.
    null
}

/** Null for a missing or null required field; throws for the two cases the caller catches. */
private fun JSONObject.buildTemplate(): AppSettingTemplate? {
    return AppSettingTemplate(
        settingType = SettingType.valueOf(stringOrNull("settingType") ?: return null),
        label = stringOrNull("label") ?: return null,
        // ⚠ Null when absent, null, or empty — never "". The template dialog draws the small
        // print whenever this is non-null, so "" would be an empty line under the label.
        description = stringOrNull("description")?.takeIf { it.isNotEmpty() },
        key = stringOrNull("key") ?: return null,
        valueOnLaunch = stringOrNull("valueOnLaunch") ?: return null,
        valueOnRevert = stringOrNull("valueOnRevert") ?: return null,
    )
}

/**
 * ⚠ `isNull` first, then `getString`. Android's org.json turns an explicit JSON null into the
 * four-letter string "null" — in `getString` and `optString` alike — so without the guard a
 * `"description": null` would print the word "null" under the label.
 */
private fun JSONObject.stringOrNull(name: String): String? = if (isNull(name)) null else getString(name)
