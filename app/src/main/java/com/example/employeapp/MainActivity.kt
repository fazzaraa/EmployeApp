package com.example.employeapp

import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.employeapp.databinding.ActivityMainBinding
import com.example.employeapp.databinding.DialogCreateEmployeeBinding
import com.example.employeapp.model.CreateEmployeeRequest
import com.example.employeapp.model.EmployeeDetailResponse
import com.example.employeapp.model.EmployeeResponse
import com.example.employeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = ApiClient.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding) {
            btnCreate.setOnClickListener {
                showCreateDialog()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadEmployees()
    }

    private fun loadEmployees() {
        val response = client.getAllEmployes()
        response.enqueue(object: Callback<EmployeeResponse> {
            override fun onResponse(
                call: Call<EmployeeResponse?>,
                response: Response<EmployeeResponse?>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                    return
                }

                val body = response.body()
                val employees = body?.data.orEmpty()

                if (employees.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Data kosong", Toast.LENGTH_SHORT).show()
                    binding.lvUsers.adapter = ArrayAdapter<String>(this@MainActivity, android.R.layout.simple_list_item_1, emptyList())
                    return
                }

                val names = employees.map { it.employeeName }
                val listAdapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    names
                )

                binding.lvUsers.adapter = listAdapter
                binding.lvUsers.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
                    val id = employees.getOrNull(position)?.id
                    if (id != null) {
                        DetailEmployeeActivity.start(this@MainActivity, id)
                    }
                }
            }

            override fun onFailure(p0: Call<EmployeeResponse?>, p1: Throwable) {
                Toast.makeText(this@MainActivity, "Get data failed", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showCreateDialog() {
        val dialogBinding = DialogCreateEmployeeBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Create Employee")
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Create") { dialog, _ ->
            val name = dialogBinding.etName.text.toString().trim()
            val salary = dialogBinding.etSalary.text.toString().toIntOrNull()
            val age = dialogBinding.etAge.text.toString().toIntOrNull()

            if (name.isEmpty() || salary == null || age == null) {
                Toast.makeText(this@MainActivity, "Isi semua data", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }

            createEmployee(name, salary, age) {
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun createEmployee(name: String, salary: Int, age: Int, onSuccess: () -> Unit) {
        val body = CreateEmployeeRequest(name, salary, age)
        client.createEmployee(body).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(c: Call<EmployeeDetailResponse>, r: Response<EmployeeDetailResponse>) {
                if (!r.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Create gagal: HTTP ${r.code()}", Toast.LENGTH_SHORT).show()
                    return
                }
                onSuccess()
            }
            override fun onFailure(c: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}