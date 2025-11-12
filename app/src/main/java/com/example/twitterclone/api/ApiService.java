package com.example.twitterclone.api;

import com.example.twitterclone.models.Comment;
import com.example.twitterclone.models.Conversation;
import com.example.twitterclone.models.Message;
import com.example.twitterclone.models.Notification;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.models.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("api/register")
    Call<Map<String, Object>> register(@Body Map<String, String> body);

    @POST("api/login")
    Call<Map<String, Object>> login(@Body Map<String, String> body);

    // Tweets

    @GET("api/tweets/following")
    Call<List<Tweet>> getFollowingTweets(@Header("Authorization") String authHeader);

    @POST("api/tweets")
    Call<Tweet> createTweet(@Body Map<String, String> body, @Header("Authorization") String authHeader);

    @Multipart
    @POST("api/tweets")
    Call<Tweet> createTweetWithImage(
            @Part("content") RequestBody content,
            @Part MultipartBody.Part image,
            @Header("Authorization") String authHeader
    );

    @DELETE("api/tweets/{tweet_id}")
    Call<Map<String, String>> deleteTweet(
            @Path("tweet_id") int tweetId,
            @Header("Authorization") String authHeader
    );


    // Users
    @GET("api/users/{user_id}")
    Call<User> getUser(@Path("user_id") int userId);

    // ADD THIS - Get current user
    @GET("api/users/me")
    Call<User> getCurrentUser(@Header("Authorization") String authHeader);

    @PUT("api/users/me")
    Call<Map<String, String>> updateProfile(@Body Map<String, String> body, @Header("Authorization") String authHeader);

    @Multipart
    @POST("api/users/me/profile-image")
    Call<Map<String, String>> uploadProfileImage(
            @Part MultipartBody.Part image,
            @Header("Authorization") String authHeader
    );

    // Likes
    @POST("api/tweets/{tweet_id}/like")
    Call<Map<String, String>> likeTweet(@Path("tweet_id") int tweetId, @Header("Authorization") String authHeader);

    @POST("api/tweets/{tweet_id}/unlike")
    Call<Map<String, String>> unlikeTweet(@Path("tweet_id") int tweetId, @Header("Authorization") String authHeader);

    // Follow



    // Search
    @GET("api/search/users")
    Call<List<User>> searchUsers(@Query("q") String query);

    @GET("api/users/{user_id}/tweets")
    Call<List<Tweet>> getUserTweets(@Path("user_id") int userId);

    @GET("api/users/{user_id}/followers")
    Call<List<User>> getFollowers(@Path("user_id") int userId, @Header("Authorization") String authHeader);

    @GET("api/users/{user_id}/following")
    Call<List<User>> getFollowing(@Path("user_id") int userId, @Header("Authorization") String authHeader);

    // ADD THESE - Messages/Chat functionality (placeholder - not implemented in backend yet)
    @GET("api/messages/{user_id}")
    Call<List<Map<String, Object>>> getMessages(@Path("user_id") int userId, @Header("Authorization") String authHeader);

    @POST("api/messages/{user_id}")
    Call<Map<String, Object>> sendMessage(@Path("user_id") int userId, @Header("Authorization") String authHeader, @Body Map<String, String> body);


    @GET("api/search")
    Call<List<Tweet>> searchTweets(@Query("q") String query);
    @GET("api/notifications")
    Call<List<Notification>> getNotifications(@Header("Authorization") String authHeader);

    @POST("api/notifications/{id}/read")
    Call<Void> markNotificationRead(@Path("id") int notificationId, @Header("Authorization") String authHeader);
    // Get all conversations
    @GET("api/messages/conversations")
    Call<List<Conversation>> getConversations(@Header("Authorization") String authHeader);


    // Send a message
    @POST("api/messages")
    Call<Message> sendMessage(@Body Map<String, Object> message, @Header("Authorization") String authHeader);
    @POST("api/users/{userId}/follow")
    Call<Map<String, Object>> followUser(@Path("userId") int userId, @Header("Authorization") String authHeader);

    @POST("api/users/{userId}/unfollow")
    Call<Map<String, Object>> unfollowUser(@Path("userId") int userId, @Header("Authorization") String authHeader);

    @GET("api/users/{userId}/is_following")
    Call<Map<String, Boolean>> isFollowing(@Path("userId") int userId, @Header("Authorization") String authHeader);


    @GET("api/tweets")
    Call<List<Tweet>> getTweets();

    // ADD THIS METHOD
    @GET("api/tweets/{tweetId}")
    Call<Tweet> getTweet(@Path("tweetId") int tweetId);

    @GET("api/tweets/{tweetId}/comments")
    Call<List<Comment>> getComments(@Path("tweetId") int tweetId);

    @POST("api/tweets/{tweetId}/comments")
    Call<Comment> postComment(@Path("tweetId") int tweetId, @Body Map<String, String> comment, @Header("Authorization") String authHeader);
}
