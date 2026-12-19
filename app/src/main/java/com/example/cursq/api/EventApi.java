package com.example.cursq.api;

import com.example.cursq.model.AuthRequest;
import com.example.cursq.model.AuthResponse;
import com.example.cursq.model.Event;
import com.example.cursq.model.EventRequest;
import com.example.cursq.model.Participant;
import com.example.cursq.model.RegisterRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface EventApi {

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest request);

    @GET("api/events")
    Call<List<Event>> getEvents();

    @GET("api/events/{id}")
    Call<Event> getEvent(@Path("id") long id);

    @GET("api/events/mine")
    Call<List<Event>> getMyEvents();

    @GET("api/events/joined")
    Call<List<Event>> getJoinedEvents();

    @POST("api/events")
    Call<Event> createEvent(@Body EventRequest request);

    @PUT("api/events/{id}")
    Call<Event> updateEvent(@Path("id") long id, @Body EventRequest request);

    @DELETE("api/events/{id}")
    Call<Void> deleteEvent(@Path("id") long id);

    @GET("api/events/{id}/participants")
    Call<List<Participant>> getParticipants(@Path("id") long id);

    @POST("api/events/{id}/join")
    Call<Void> join(@Path("id") long id);

    @DELETE("api/events/{id}/join")
    Call<Void> leave(@Path("id") long id);
}
