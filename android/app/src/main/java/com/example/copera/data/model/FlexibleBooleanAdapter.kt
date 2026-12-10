
package com.example.copera.data.model

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonPrimitive
import java.lang.reflect.Type

class FlexibleBooleanAdapter : JsonDeserializer<Boolean> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): Boolean {

        if (json == null || json is JsonNull) {
            return false
        }

        if (!json.isJsonPrimitive) {
            return false
        }

        val value: JsonPrimitive = json.asJsonPrimitive

        return when {
            value.isBoolean -> value.asBoolean
            value.isNumber -> value.asInt != 0
            value.isString -> {
                value.asString.equals("true", ignoreCase = true) ||
                        value.asString == "1"
            }
            else -> false
        }
    }
}
