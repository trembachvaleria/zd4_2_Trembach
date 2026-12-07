package com.example.zd4_2_trembach

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, CrimeFragment())
                .commit()
        }
    }

    fun showRecipientList() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, RecipientListFragment())
            .addToBackStack(null)
            .commit()
    }

    fun showRecipientDetail(record: RecipientRecord) {
        val fragment = RecipientDetailFragment()
        fragment.arguments = Bundle().apply {
            putString("recipientName", record.recipientName)
            putString("crimeTitle", record.crimeTitle)
            putString("category", record.category)
            putString("crimeDate", record.crimeDate)
            putString("suspect", record.suspect)
            putString("phone", record.phone)
            putString("responsiblePerson", record.responsiblePerson)
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}