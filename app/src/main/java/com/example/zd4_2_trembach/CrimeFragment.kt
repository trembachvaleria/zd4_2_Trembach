package com.example.zd4_2_trembach

import android.Manifest
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale

class CrimeFragment : Fragment() {

    private lateinit var crime: Crime

    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var reportButton: Button
    private lateinit var saveButton: Button
    private lateinit var listButton: Button
    private lateinit var categorySpinner: Spinner
    private lateinit var recipientField: EditText

    private val responsiblePerson = "Трембач В.Е."

    private val categories = listOf(
        "Административные (А-Д)",
        "Уголовные (Е-К)",
        "Особо тяжкие (Л-П)",
        "Прочие (Р-Я)"
    )

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                pickContactLauncher.launch(null)
            } else {
                Toast.makeText(requireContext(), "Разрешение не предоставлено", Toast.LENGTH_LONG).show()
            }
        }

    private val pickContactLauncher =
        registerForActivityResult(
            ActivityResultContracts.PickContact()
        ) { contactUri ->
            contactUri?.let {
                loadContact(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crime = Crime()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.crime_fragment, container, false)

        titleField = view.findViewById(R.id.crime_title)
        dateButton = view.findViewById(R.id.crime_date)
        solvedCheckBox = view.findViewById(R.id.crime_solved)
        suspectButton = view.findViewById(R.id.crime_suspect)
        callButton = view.findViewById(R.id.crime_call)
        reportButton = view.findViewById(R.id.crime_report)
        saveButton = view.findViewById(R.id.crime_save)
        listButton = view.findViewById(R.id.crime_list)
        categorySpinner = view.findViewById(R.id.crime_category)
        recipientField = view.findViewById(R.id.crime_recipient)

        setupCategorySpinner()
        updateDateButtonText()

        suspectButton.setOnClickListener {
            checkContactsPermission()
        }

        callButton.setOnClickListener {
            if (crime.phone.isBlank()) {
                Toast.makeText(requireContext(), "Сначала выберите подозреваемого с номером", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.fromParts("tel", crime.phone, null)
            }

            if (dialIntent.resolveActivity(requireActivity().packageManager) != null) {
                try {
                    startActivity(dialIntent)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(requireContext(), "Не найдено приложение для звонков", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "На этом устройстве нет приложения для звонков", Toast.LENGTH_LONG).show()
            }
        }

        reportButton.setOnClickListener {
            if (crime.title.isBlank()) {
                Toast.makeText(requireContext(), "Введите информацию о преступлении", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, "Отчет о преступлении")
            }

            startActivity(Intent.createChooser(intent, "Отправить отчет"))
        }

        saveButton.setOnClickListener {
            saveCrimeInformation()
        }

        listButton.setOnClickListener {
            (requireActivity() as MainActivity).showRecipientList()
        }

        dateButton.setOnClickListener {
            showDatePickerDialog()
        }

        return view
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                crime.category = categories[position]
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun checkContactsPermission() {
        val permission = Manifest.permission.READ_CONTACTS
        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            pickContactLauncher.launch(null)
        } else {
            permissionLauncher.launch(permission)
        }
    }

    private fun loadContact(contactUri: Uri) {
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME
        )
        requireActivity().contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val contactId = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                val contactName = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))

                crime.suspect = contactName
                suspectButton.text = contactName

                loadPhoneNumber(contactId)
            }
        }
    }

    private fun loadPhoneNumber(contactId: String) {
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"

        try {
            requireActivity().contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                arrayOf(contactId),
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    crime.phone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                    Toast.makeText(requireContext(), "Номер телефона получен", Toast.LENGTH_SHORT).show()
                } else {
                    crime.phone = ""
                    Toast.makeText(requireContext(), "У контакта нет номера телефона", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            crime.phone = ""
            Toast.makeText(requireContext(), "Ошибка при получении номера", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveCrimeInformation() {
        crime.title = titleField.text.toString().trim()
        crime.isSolved = solvedCheckBox.isChecked
        val recipientName = recipientField.text.toString().trim()

        if (crime.title.isBlank()) {
            Toast.makeText(requireContext(), "Введите информацию о преступлении", Toast.LENGTH_SHORT).show()
            return
        }
        if (recipientName.isBlank()) {
            Toast.makeText(requireContext(), "Введите фамилию получателя", Toast.LENGTH_SHORT).show()
            return
        }
        if (crime.suspect.isBlank()) {
            Toast.makeText(requireContext(), "Выберите подозреваемого", Toast.LENGTH_SHORT).show()
            return
        }

        val surname = recipientName.substringAfterLast(" ").uppercase(Locale("ru", "RU"))
        val firstLetter = surname.firstOrNull()

        val allowed = firstLetter != null && when (crime.category) {
            "Административные (А-Д)" -> firstLetter in 'А'..'Д'
            "Уголовные (Е-К)" -> firstLetter in 'Е'..'К'
            "Особо тяжкие (Л-П)" -> firstLetter in 'Л'..'П'
            "Прочие (Р-Я)" -> firstLetter in 'Р'..'Я'
            else -> false
        }

        if (!allowed) {
            Toast.makeText(requireContext(), "Фамилия получателя не подходит для выбранной категории", Toast.LENGTH_LONG).show()
            return
        }

        val dateString = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(crime.date)
        val record = RecipientRecord(
            recipientName = recipientName,
            crimeTitle = crime.title,
            category = crime.category,
            crimeDate = dateString,
            suspect = crime.suspect,
            phone = crime.phone,
            responsiblePerson = responsiblePerson
        )

        RecipientListFragment.saveRecord(requireContext(), record)
        Toast.makeText(requireContext(), "Информация сохранена для $recipientName", Toast.LENGTH_LONG).show()
        (requireActivity() as MainActivity).showRecipientList()
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.isSolved) "Раскрыто" else "Не раскрыто"
        val dateString = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(crime.date)

        return """
            Информация о преступлении: ${crime.title}
            Дата: $dateString
            Категория: ${crime.category}
            Статус: $solvedString
            Подозреваемый: ${crime.suspect}
            Телефон: ${crime.phone}
            Ответственное лицо: $responsiblePerson
        """.trimIndent()
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        calendar.time = crime.date

        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                crime.date = calendar.time
                updateDateButtonText()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.maxDate = System.currentTimeMillis()

        datePicker.show()
    }

    private fun updateDateButtonText() {
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
        dateButton.text = dateFormat.format(crime.date)
    }
}