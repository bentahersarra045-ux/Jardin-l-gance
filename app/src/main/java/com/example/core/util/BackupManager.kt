package com.example.core.util

import com.example.data.local.AppointmentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.GardenEntryEntity
import com.example.data.local.InterventionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ParsedBackup(
    val customers: List<CustomerEntity>,
    val gardens: List<GardenEntryEntity>,
    val interventions: List<InterventionEntity>,
    val appointments: List<AppointmentEntity>,
)

object BackupManager {
    private const val BACKUP_FORMAT = "jardin_pro_backup"
    private const val BACKUP_VERSION = 1

    fun buildCustomersCsv(customers: List<CustomerEntity>): String {
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel properly displays Arabic and French characters
        sb.append('\uFEFF')
        sb.appendLine("id,first_name,last_name,phone,whatsapp,address,city,service_type,notes,date_added")
        customers.forEach { c ->
            sb.appendLine(
                listOf(
                    c.id,
                    c.firstName,
                    c.lastName,
                    c.phone,
                    c.whatsapp,
                    c.address,
                    c.city,
                    c.serviceType,
                    c.notes,
                    df.format(Date(c.createdAt)),
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    fun buildFullBackupJson(
        customers: List<CustomerEntity>,
        gardens: List<GardenEntryEntity>,
        interventions: List<InterventionEntity>,
        appointments: List<AppointmentEntity>,
    ): String {
        val root = JSONObject()
        root.put("format", BACKUP_FORMAT)
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val customersArr = JSONArray()
        customers.forEach { c ->
            customersArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("firstName", c.firstName)
                    put("lastName", c.lastName)
                    put("phone", c.phone)
                    put("whatsapp", c.whatsapp)
                    put("address", c.address)
                    put("city", c.city)
                    put("serviceType", c.serviceType)
                    put("notes", c.notes)
                    put("createdAt", c.createdAt)
                }
            )
        }
        root.put("customers", customersArr)

        val gardensArr = JSONArray()
        gardens.forEach { g ->
            gardensArr.put(
                JSONObject().apply {
                    put("id", g.id)
                    put("customerId", g.customerId)
                    put("description", g.description)
                    put("completedWork", g.completedWork)
                    put("createdAt", g.createdAt)
                }
            )
        }
        root.put("gardens", gardensArr)

        val interventionsArr = JSONArray()
        interventions.forEach { i ->
            interventionsArr.put(
                JSONObject().apply {
                    put("id", i.id)
                    put("customerId", i.customerId)
                    put("serviceType", i.serviceType)
                    put("dateMillis", i.dateMillis)
                    put("notes", i.notes)
                    put("isCompleted", i.isCompleted)
                    put("createdAt", i.createdAt)
                }
            )
        }
        root.put("interventions", interventionsArr)

        val appointmentsArr = JSONArray()
        appointments.forEach { a ->
            appointmentsArr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("customerId", a.customerId)
                    put("dateTimeMillis", a.dateTimeMillis)
                    put("reminder", a.reminder)
                    put("notes", a.notes)
                    put("isDone", a.isDone)
                    put("createdAt", a.createdAt)
                }
            )
        }
        root.put("appointments", appointmentsArr)

        return root.toString(2)
    }

    fun parseBackupJson(rawJson: String): Result<ParsedBackup> = runCatching {
        val root = JSONObject(rawJson)
        val format = root.optString("format")
        require(format == BACKUP_FORMAT) { "Invalid backup format" }

        val customers = mutableListOf<CustomerEntity>()
        val customersArr = root.optJSONArray("customers") ?: JSONArray()
        for (i in 0 until customersArr.length()) {
            val o = customersArr.getJSONObject(i)
            val id = o.optString("id")
            if (id.isBlank()) continue
            customers.add(
                CustomerEntity(
                    id = id,
                    firstName = o.optString("firstName"),
                    lastName = o.optString("lastName"),
                    phone = o.optString("phone"),
                    whatsapp = o.optString("whatsapp"),
                    address = o.optString("address"),
                    city = o.optString("city"),
                    serviceType = o.optString("serviceType"),
                    notes = o.optString("notes"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                )
            )
        }

        val gardens = mutableListOf<GardenEntryEntity>()
        val gardensArr = root.optJSONArray("gardens") ?: JSONArray()
        for (i in 0 until gardensArr.length()) {
            val o = gardensArr.getJSONObject(i)
            val id = o.optString("id")
            val customerId = o.optString("customerId")
            if (id.isBlank() || customerId.isBlank()) continue
            gardens.add(
                GardenEntryEntity(
                    id = id,
                    customerId = customerId,
                    description = o.optString("description"),
                    completedWork = o.optString("completedWork"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                )
            )
        }

        val interventions = mutableListOf<InterventionEntity>()
        val intArr = root.optJSONArray("interventions") ?: JSONArray()
        for (i in 0 until intArr.length()) {
            val o = intArr.getJSONObject(i)
            val id = o.optString("id")
            val customerId = o.optString("customerId")
            if (id.isBlank() || customerId.isBlank()) continue
            interventions.add(
                InterventionEntity(
                    id = id,
                    customerId = customerId,
                    serviceType = o.optString("serviceType"),
                    dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                    notes = o.optString("notes"),
                    isCompleted = o.optBoolean("isCompleted", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                )
            )
        }

        val appointments = mutableListOf<AppointmentEntity>()
        val appArr = root.optJSONArray("appointments") ?: JSONArray()
        for (i in 0 until appArr.length()) {
            val o = appArr.getJSONObject(i)
            val id = o.optString("id")
            val customerId = o.optString("customerId")
            if (id.isBlank() || customerId.isBlank()) continue
            appointments.add(
                AppointmentEntity(
                    id = id,
                    customerId = customerId,
                    dateTimeMillis = o.optLong("dateTimeMillis", System.currentTimeMillis()),
                    reminder = o.optString("reminder"),
                    notes = o.optString("notes"),
                    isDone = o.optBoolean("isDone", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                )
            )
        }

        ParsedBackup(customers, gardens, interventions, appointments)
    }

    private fun csvEscape(value: String): String {
        val cleaned = value.replace("\r", " ").replace("\n", " ")
        return if (cleaned.contains(',') || cleaned.contains('"')) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }
}
