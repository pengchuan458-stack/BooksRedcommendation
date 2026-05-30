package com.example.lessiondesign;

import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @POST("api/auth/login")
    Call<Map<String, Object>> login(@Body Map<String, String> body);

    @POST("api/auth/register")
    Call<Map<String, Object>> register(@Body Map<String, String> body);

    @GET("api/books")
    Call<List<Map<String, Object>>> getAllBooks();

    @GET("api/books/isbn/{isbn}")
    Call<Map<String, Object>> getBookByIsbn(@Path("isbn") String isbn);

    @POST("api/books")
    Call<Map<String, Object>> addBook(@Body Map<String, Object> body);

    @POST("api/recommendations")
    Call<Map<String, Object>> addRecommendation(@Body Map<String, Object> body);

    @GET("api/recommendations")
    Call<List<Map<String, Object>>> getAllRecommendations();

    @GET("api/recommendations/stats")
    Call<List<Map<String, Object>>> getStats();

    @PUT("api/recommendations/{id}/status")
    Call<Map<String, Object>> updateStatus(@Path("id") long id,
                                           @Body Map<String, Integer> body);

    @GET("api/recommendations/user/{userId}")
    Call<List<Map<String, Object>>> getUserRecommendations(@Path("userId") long userId);
}