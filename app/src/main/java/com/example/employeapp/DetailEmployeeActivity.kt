package com.example.employeapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.employeapp.databinding.ActivityDetailEmployeeBinding
import com.example.employeapp.model.CreateEmployeeRequest
import com.example.employeapp.model.EmployeeDetailResponse
import com.example.employeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailEmployeeBinding
    private val client = ApiClient.getInstance()
    private var employeeId: Int = -1

    companion object {
        private const val EXTRA_EMPLOYEE_ID = "extra_employee_id"

        fun newIntent(context: Context, employeeId: Int): Intent =
            Intent(context, DetailEmployeeActivity::class.java)
                .putExtra(EXTRA_EMPLOYEE_ID, employeeId)

        fun start(context: Context, employeeId: Int) {
            context.startActivity(newIntent(context,  employeeId))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        employeeId = intent.getIntExtra(EXTRA_EMPLOYEE_ID, -1)
        if (employeeId == -1) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        getDetailEmployee(employeeId)

        binding.btnUpdate.setOnClickListener {
            updateEmployee()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun getDetailEmployee(id: Int) {
        val response = client.getAllEmployeDetail(id = id)

        response.enqueue(object: Callback<EmployeeDetailResponse> {
            override fun onResponse(
                call: Call<EmployeeDetailResponse?>,
                response: Response<EmployeeDetailResponse?>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                    return
                }

                val employee = response.body()?.data
                if (employee == null) {
                    Toast.makeText(this@DetailEmployeeActivity, "Data karyawan tidak ditemukan", Toast.LENGTH_SHORT).show()
                    return
                }

                binding.txtName.setText(employee.employeeName.orEmpty())
                binding.txtAge.setText(employee.employeeAge.toString())
                binding.txtSalary.setText(employee.employeeSalary.toString())
            }

            override fun onFailure(p0: Call<EmployeeDetailResponse?>, p1: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Get data failed: ${p1.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Karyawan")
            .setMessage("Apakah Anda yakin ingin menghapus karyawan ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteEmployee()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteEmployee() {
        if (employeeId == -1) return

        client.deleteEmployee(employeeId).enqueue(object : Callback<Response<Unit>> {
            override fun onResponse(call: Call<Response<Unit>>, response: Response<Response<Unit>>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "Karyawan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DetailEmployeeActivity, "Gagal menghapus: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Response<Unit>>, t: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateEmployee() {
        if (employeeId == -1) return

        val name = binding.txtName.text.toString().trim()
        val age = binding.txtAge.text.toString().toIntOrNull()
        val salary = binding.txtSalary.text.toString().toIntOrNull()

        if (name.isEmpty() || age == null || salary == null) {
            Toast.makeText(this, "Harap isi semua data dengan benar", Toast.LENGTH_SHORT).show()
            return
        }

        val requestBody = CreateEmployeeRequest(name, salary, age)
        client.updateEmployee(employeeId, requestBody).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(call: Call<EmployeeDetailResponse>, response: Response<EmployeeDetailResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailEmployeeActivity, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DetailEmployeeActivity, "Gagal memperbarui: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@DetailEmployeeActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
