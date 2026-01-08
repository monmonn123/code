package com.example.doan_mau;

import java.util.List;
import java.util.Map;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface BlogApi {
    // --- 1. AUTHENTICATION & PROFILE ---
    @POST("api/auth/login")
    Call<Map<String, Object>> loginUser(@Body Map<String, String> body);

    @POST("api/auth/register")
    Call<ResponseBody> registerUser(@Body Map<String, String> body);

    @POST("api/auth/forgot-password/request")
    Call<Map<String, Object>> requestOTP(@Body Map<String, String> body);

    @POST("api/auth/forgot-password/reset")
    Call<Map<String, Object>> resetPassword(@Body Map<String, String> body);

    @Multipart
    @PUT("api/users/update-profile/{id}")
    Call<Map<String, Object>> updateProfile(
            @Path("id") String userId,
            @Part("hoTen") RequestBody hoTen,
            @Part("email") RequestBody email,
            @Part("mssv") RequestBody mssv,
            @Part MultipartBody.Part avatar
    );

    @GET("api/users/all")
    Call<Map<String, Object>> getAllUsers();

    @PUT("api/users/update-role")
    Call<Map<String, Object>> updateUserRole(@Body Map<String, String> body);

    // --- 2. BLOG & HỎI ĐÁP ---
    @GET("api/questions/public")
    Call<List<BlogPost>> getPublicPosts();

    @GET("api/questions/pending")
    Call<List<BlogPost>> getPendingPosts();

    @GET("api/questions/history/{adminId}")
    Call<Map<String, Object>> getManagerHistory(@Path("adminId") String adminId);

    @GET("api/questions/reports/all")
    Call<Map<String, Object>> getAllReportedPosts();

    @Multipart
    @POST("api/questions/post")
    Call<ResponseBody> postQuestion(
            @Part("userId") RequestBody userId,
            @Part("content") RequestBody content,
            @Part MultipartBody.Part image
    );

    @PUT("api/questions/like/{id}")
    Call<Map<String, Object>> toggleLike(@Path("id") String id, @Body Map<String, String> userId);

    @PUT("api/questions/dislike/{id}")
    Call<Map<String, Object>> toggleDislike(@Path("id") String id, @Body Map<String, String> userId);

    @POST("api/questions/comment/{id}")
    Call<ResponseBody> postComment(@Path("id") String id, @Body Map<String, String> commentData);

    @PUT("api/questions/approve/{id}")
    Call<ResponseBody> updateStatus(@Path("id") String id, @Body Map<String, String> body);

    // --- 3. TIN NHẮN & THÔNG BÁO ---
    @GET("api/messages/search/{mssv}")
    Call<Map<String, Object>> searchUserByMssv(@Path("mssv") String mssv);

    @GET("api/messages/history/{senderId}/{receiverId}")
    Call<Map<String, Object>> getUserChatHistory(@Path("senderId") String senderId, @Path("receiverId") String receiverId);

    @POST("api/messages/send")
    Call<Map<String, Object>> sendUserMessage(@Body Map<String, String> body);

    @GET("api/messages/conversations/{userId}")
    Call<Map<String, Object>> getConversationList(@Path("userId") String userId);

    @GET("api/notifications")
    Call<Map<String, Object>> getNotifications(@Header("Authorization") String token);

    @POST("api/chat/send")
    Call<Map<String, Object>> sendAiMessage(@Body Map<String, String> body);

    // --- 4. BÁO CÁO & PROFILE NGƯỜI DÙNG ---
    @GET("api/reports/profile/{userId}")
    Call<Map<String, Object>> getUserProfile(@Path("userId") String userId);

    @GET("api/reports/reasons")
    Call<List<ReportReason>> getReportReasons();

    @POST("api/reports/create")
    Call<Map<String, Object>> createReport(@Body Map<String, String> body);

    // --- 5. KHÁC ---
    @GET("api/documents")
    Call<List<DocumentModel>> getDocuments();
}
