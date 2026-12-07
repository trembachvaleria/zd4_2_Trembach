package com.example.zd4_2_trembach

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecipientDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recipient_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val recipientName = args.getString("recipientName", "")
        val crimeTitle = args.getString("crimeTitle", "")
        val category = args.getString("category", "")
        val crimeDate = args.getString("crimeDate", "")
        val suspect = args.getString("suspect", "")
        val phone = args.getString("phone", "")
        val responsible = args.getString("responsiblePerson", "")

        view.findViewById<TextView>(R.id.tvRecipientName).text = "Получатель: $recipientName"
        view.findViewById<TextView>(R.id.tvCategory).text = "Категория: $category"
        view.findViewById<TextView>(R.id.tvCrimeTitle).text = "Преступление: $crimeTitle"
        view.findViewById<TextView>(R.id.tvCrimeDate).text = "Дата: $crimeDate"
        view.findViewById<TextView>(R.id.tvSuspect).text = "Подозреваемый: $suspect"
        view.findViewById<TextView>(R.id.tvPhone).text = "Телефон: $phone"
        view.findViewById<TextView>(R.id.tvResponsible).text = "Ответственное лицо: $responsible"

        view.findViewById<Button>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}