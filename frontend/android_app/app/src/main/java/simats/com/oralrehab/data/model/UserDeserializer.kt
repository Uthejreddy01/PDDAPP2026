package simats.com.oralrehab.data.model

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

class UserDeserializer : JsonDeserializer<User> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): User {
        val jsonObject = json.asJsonObject

        // Clean up nulls for String fields to match non-nullable Kotlin definitions
        val stringFields = listOf(
            "id", "dob", "gender", "surgeryDate", "doctorId", "caretakerId",
            "linkedPatientId", "role", "name", "email", "password", "algorithmMode"
        )
        for (field in stringFields) {
            if (jsonObject.has(field) && jsonObject.get(field).isJsonNull) {
                if (field == "algorithmMode") {
                    jsonObject.addProperty(field, "static")
                } else {
                    jsonObject.addProperty(field, "")
                }
            } else if (!jsonObject.has(field)) {
                if (field == "algorithmMode") {
                    jsonObject.addProperty(field, "static")
                } else {
                    jsonObject.addProperty(field, "")
                }
            }
        }

        // Clean up primitives to match non-nullable Kotlin definitions
        val intFields = mapOf(
            "recoveryDay" to 0,
            "assignedReps" to 10,
            "assignedSets" to 2,
            "assignedHoldSec" to 5
        )
        for ((field, defaultVal) in intFields) {
            if (jsonObject.has(field) && jsonObject.get(field).isJsonNull) {
                jsonObject.addProperty(field, defaultVal)
            } else if (!jsonObject.has(field)) {
                jsonObject.addProperty(field, defaultVal)
            }
        }

        if (jsonObject.has("isOnboarded") && jsonObject.get("isOnboarded").isJsonNull) {
            jsonObject.addProperty("isOnboarded", false)
        } else if (!jsonObject.has("isOnboarded")) {
            jsonObject.addProperty("isOnboarded", false)
        }

        // Use standard Gson instance to avoid recursive calls
        return Gson().fromJson(jsonObject, User::class.java)
    }
}
