package com.example.employeapp.network

import com.example.employeapp.model.CreateEmployeeRequest
import com.example.employeapp.model.EmployeeDetailResponse
import com.example.employeapp.model.EmployeeResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("employees")
    fun getAllEmployes(): Call<EmployeeResponse>

    @GET("employee/{id}")
    fun getAllEmployeDetail(
        @Path("id") id: Int
    ): Call<EmployeeDetailResponse>

    @POST("create")
    fun createEmployee(
        @Body body: CreateEmployeeRequest
    ): Call<EmployeeDetailResponse>

    @PUT("update/{id}")
    fun updateEmployee(
        @Path("id") id: Int,
        @Body body: CreateEmployeeRequest
    ): Call<EmployeeDetailResponse>

    @DELETE("delete/{id}")
    fun deleteEmployee(@Path("id") id: Int): Call<Response<Unit>>
}