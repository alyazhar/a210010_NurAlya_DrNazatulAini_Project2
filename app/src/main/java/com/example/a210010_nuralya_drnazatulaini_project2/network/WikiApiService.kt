package com.example.a210010_nuralya_drnazatulaini_project2.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// Civic Knowledge API response model
data class WikiSummary(
    val title: String?,
    val displaytitle: String?,
    val extract: String?,
    val description: String?,
    val content_urls: ContentUrls?
)

data class ContentUrls(
    val desktop: DesktopUrl?
)

data class DesktopUrl(
    val page: String?
)

// Retrofit interface — Wikipedia REST API (free, no key needed)
interface WikiApiService {

    @GET("page/summary/{topic}")
    suspend fun getCivicContext(
        @Path("topic") topic: String
    ): WikiSummary

    companion object {
        private const val BASE_URL = "https://en.wikipedia.org/api/rest_v1/"

        // Civic topics relevant to community governance (SDG 16)
        val CIVIC_TOPICS = listOf(
            "Sustainable_Development_Goal_16" to "Peace, Justice & Governance",
            "Local_government_in_Malaysia" to "Local Government",
            "Urban_planning" to "Urban Planning",
            "Transportation_in_Malaysia" to "Public Transport",
            "Community_development" to "Community Development",
            "Elections_in_Malaysia" to "Elections in Malaysia"
        )

        fun create(): WikiApiService {
            val userAgentInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "PICKR-App/1.0 (Android; Educational Project)")
                    .build()
                chain.proceed(request)
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(userAgentInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WikiApiService::class.java)
        }
    }
}