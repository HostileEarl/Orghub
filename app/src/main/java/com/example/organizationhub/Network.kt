package com.example.organizationhub

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// --- AUTHENTICATION MODELS ---
data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String
)

data class SignUpResponse(
    val message: String,
    val user: UserData?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserData?
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val role: String
)

// --- PAYMENT UPLOAD MODELS ---
data class AiAnalysis(
    val confidence: Double,
    @SerializedName("reference_number")
    val referenceNumber: String?,
    @SerializedName("extracted_amount")
    val extractedAmount: String?,
    val notes: String?
)

data class PaymentRecord(
    val id: Int,
    val status: String
)

data class ReceiptResponse(
    val message: String,
    val payment: PaymentRecord?,
    @SerializedName("ai_analysis")
    val aiAnalysis: AiAnalysis?
)

data class DailyStat(
    val day: String,
    val daily_total: Double?
)
// --- BULLETPROOF OFFICER DASHBOARD MODELS ---
data class OfficerStatsResponse(
    val total_collected: Double?,
    val pending_count: Int?,
    val active_collections: Int?,
    val total_members: Int?,
    val weekly_data: List<DailyStat>?
)

data class CollectionItem(
    val id: Int,
    val title: String?,
    val due_date: String?,
    val target_amount: Double?,
    val collected_amount: Double?,
    val members_paid: Int?
)

data class MemberItem(
    val id: Int,
    val name: String?,
    val email: String?,
    val role: String?
)



data class UpdateStatusRequest(
    val status: String
)

data class UpdateStatusResponse(
    val message: String,
    val payment: PaymentRecord?
)

data class CreateCollectionRequest(
    val title: String,
    @SerializedName("target_amount") val targetAmount: Double,
    @SerializedName("due_date") val dueDate: String
)

data class CreateCollectionResponse(
    val message: String
)

data class ReviewItem(
    val id: Int,
    val member_name: String?,
    val amount_paid: Double?,
    val status: String?,
    val fee_title: String?,
    val receipt_url: String?
)

data class MemberHistoryItem(
    val id: Int,
    val amount_paid: Double?,
    val status: String?,
    val fee_title: String?
)

// --- API SERVICE ---
interface ApiService {
    @GET("api/officer/stats")
    suspend fun getOfficerStats(): Response<OfficerStatsResponse>

    @GET("api/officer/reviews")
    suspend fun getReviewQueue(): Response<List<ReviewItem>>

    @PUT("api/officer/reviews/{id}")
    suspend fun updateReviewStatus(
        @Path("id") id: Int,
        @Body request: UpdateStatusRequest
    ): Response<PaymentRecord>

    @POST("api/officer/collections")
    suspend fun createCollection(
        @Body request: CreateCollectionRequest
    ): Response<CreateCollectionResponse>

    @GET("api/member/collections")
    suspend fun getMemberCollections(): retrofit2.Response<List<CollectionItem>>

    @GET("api/member/history/{name}")
    suspend fun getMemberHistory(@retrofit2.http.Path("name") memberName: String): retrofit2.Response<List<MemberHistoryItem>>

    @GET("api/officer/collections")
    suspend fun getCollections(): Response<List<CollectionItem>>

    @GET("api/officer/members")
    suspend fun getMembers(): Response<List<MemberItem>>

    @PUT("api/officer/payments/{id}/status")
    suspend fun updatePaymentStatus(
        @Path("id") paymentId: Int,
        @Body request: UpdateStatusRequest
    ): Response<UpdateStatusResponse>

    @POST("api/auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): Response<SignUpResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @Multipart
    @POST("api/payments/upload")
    suspend fun uploadReceipt(
        @Part("collection_id") collectionId: RequestBody,
        @Part("member_name") memberName: RequestBody,
        @Part("amount_paid") amountPaid: RequestBody,
        @Part receipt: MultipartBody.Part
    ): ReceiptResponse

}

// --- RETROFIT CLIENT ---
object RetrofitClient {
    //private const val BASE_URL = "http://192.168.8.37:3000/"
    private const val BASE_URL = "http://192.168.33.227:3000/"


    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
