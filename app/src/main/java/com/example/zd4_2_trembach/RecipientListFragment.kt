package com.example.zd4_2_trembach

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONArray
import org.json.JSONObject

class RecipientListFragment : Fragment() {

    companion object {
        private const val PREFS_NAME = "recipient_storage"
        private const val KEY_RECORDS = "records"

        fun saveRecord(context: Context, record: RecipientRecord) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val array = JSONArray(prefs.getString(KEY_RECORDS, "[]"))

            val json = JSONObject().apply {
                put("recipientName", record.recipientName)
                put("crimeTitle", record.crimeTitle)
                put("category", record.category)
                put("crimeDate", record.crimeDate)
                put("suspect", record.suspect)
                put("phone", record.phone)
                put("responsiblePerson", record.responsiblePerson)
            }

            array.put(json)

            prefs.edit().putString(KEY_RECORDS, array.toString()).apply()
        }

        fun getRecords(context: Context): List<RecipientRecord> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val array = JSONArray(prefs.getString(KEY_RECORDS, "[]"))
            val records = mutableListOf<RecipientRecord>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                records.add(
                    RecipientRecord(
                        recipientName = item.optString("recipientName"),
                        crimeTitle = item.optString("crimeTitle"),
                        category = item.optString("category"),
                        crimeDate = item.optString("crimeDate"),
                        suspect = item.optString("suspect"),
                        phone = item.optString("phone"),
                        responsiblePerson = item.optString("responsiblePerson")
                    )
                )
            }
            return records
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recipient_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val container = view.findViewById<LinearLayout>(R.id.recordsContainer)
        val btnBack = view.findViewById<Button>(R.id.btnBack)

        val records = getRecords(requireContext())

        if (records.isEmpty()) {
            val tvEmpty = TextView(requireContext()).apply {
                text = "Список пока пуст"
                textSize = 18f
            }
            container.addView(tvEmpty)
        } else {
            records.forEachIndexed { index, record ->
                val button = Button(requireContext()).apply {
                    text = "${index + 1}. ${record.recipientName}\nКатегория: ${record.category}"
                    setOnClickListener {
                        (requireActivity() as MainActivity).showRecipientDetail(record)
                    }
                }
                container.addView(button)
            }
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}