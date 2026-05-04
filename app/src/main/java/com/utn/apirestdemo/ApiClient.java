package com.utn.apirestdemo;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiClient {

    private static final String BASE_URL = "https://69f28b23b15130b97352fee0.mockapi.io/";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.parse("application/json");

    // ==================== DEPARTAMENTOS ====================

    // GET — obtiene todos los departamentos
    public static String getDepartamentos() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "departamentos")
                .build();
        Response response = client.newCall(request).execute();
        return response.body() != null ? response.body().string() : "[]";
    }

    // POST — crea un nuevo departamento
    public static String crearDepartamento(String jsonBody) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "departamentos")
                .post(RequestBody.create(jsonBody, JSON))
                .build();
        Response response = client.newCall(request).execute();
        return response.body() != null ? response.body().string() : "{}";
    }

    // PUT — actualiza un departamento
    public static void actualizarDepartamento(String id, String jsonBody) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "departamentos/" + id)
                .put(RequestBody.create(jsonBody, JSON))
                .build();
        client.newCall(request).execute();
    }

    // DELETE — elimina un departamento
    public static void eliminarDepartamento(String id) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "departamentos/" + id)
                .delete()
                .build();
        client.newCall(request).execute();
    }

    // ==================== USUARIOS ====================

    // GET — obtiene todos los usuarios
    public static String getUsuarios() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "users")
                .build();
        Response response = client.newCall(request).execute();
        return response.body() != null ? response.body().string() : "[]";
    }

    // POST — crea un nuevo usuario
    public static String crearUsuario(String jsonBody) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "users")
                .post(RequestBody.create(jsonBody, JSON))
                .build();
        Response response = client.newCall(request).execute();
        return response.body() != null ? response.body().string() : "{}";
    }

    // PUT — actualiza un usuario
    public static void actualizarUsuario(String id, String jsonBody) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "users/" + id)
                .put(RequestBody.create(jsonBody, JSON))
                .build();
        client.newCall(request).execute();
    }

    // DELETE — elimina un usuario
    public static void eliminarUsuario(String id) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "users/" + id)
                .delete()
                .build();
        client.newCall(request).execute();
    }
}