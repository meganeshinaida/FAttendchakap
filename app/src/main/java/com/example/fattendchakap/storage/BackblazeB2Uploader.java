package com.example.fattendchakap.storage;

import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BackblazeB2Uploader {

    private static final String B2_AUTH_URL = "https://api.backblazeb2.com/b2api/v2/b2_authorize_account";

    private final String applicationKeyId;
    private final String applicationKey;
    private final String bucketId;
    private final String bucketName;
    private final Handler mainHandler;
    private final OkHttpClient client;
    private final Gson gson;

    private volatile String apiUrl;
    private volatile String authToken;
    private volatile String uploadAuthToken;
    private volatile String uploadUrl;

    public BackblazeB2Uploader(String applicationKeyId, String applicationKey, String bucketId, String bucketName) {
        this.applicationKeyId = applicationKeyId;
        this.applicationKey = applicationKey;
        this.bucketId = bucketId;
        this.bucketName = bucketName;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    public interface UploadCallback {
        void onSuccess(String downloadUrl);
        void onFailure(String error);
    }

    public void uploadPhoto(final File photoFile, final String fileName, final UploadCallback callback) {
        new Thread(() -> {
            try {
                if (authToken == null) {
                    authorize();
                }
                getUploadUrl();
                uploadFileToB2(uploadUrl, uploadAuthToken, photoFile, fileName, callback);
            } catch (final Exception e) {
                mainHandler.post(() -> callback.onFailure(e.getMessage()));
            }
        }).start();
    }

    private void authorize() throws IOException {
        String credentials = Base64.encodeToString(
                (applicationKeyId + ":" + applicationKey).getBytes("UTF-8"),
                Base64.NO_WRAP
        );

        Request request = new Request.Builder()
                .url(B2_AUTH_URL)
                .header("Authorization", "Basic " + credentials)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String body = response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException("B2 auth failed: " + body);
            }
            JsonObject json = gson.fromJson(body, JsonObject.class);
            this.apiUrl = json.get("apiUrl").getAsString();
            this.authToken = json.get("authorizationToken").getAsString();
        }
    }

    private void getUploadUrl() throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("bucketId", bucketId);

        Request request = new Request.Builder()
                .url(apiUrl + "/b2api/v2/b2_get_upload_url")
                .header("Authorization", authToken)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException("B2 get upload URL failed: " + responseBody);
            }
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);
            this.uploadUrl = json.get("uploadUrl").getAsString();
            this.uploadAuthToken = json.get("authorizationToken").getAsString();
        }
    }

    private void uploadFileToB2(String uploadUrl, String uploadAuthToken, File file, String fileName, UploadCallback callback) throws IOException {
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        String sha1 = sha1(fileBytes);

        Request request = new Request.Builder()
                .url(uploadUrl)
                .header("Authorization", uploadAuthToken)
                .header("X-Bz-File-Name", fileName)
                .header("Content-Type", "image/jpeg")
                .header("X-Bz-Content-Sha1", sha1)
                .header("Content-Length", String.valueOf(fileBytes.length))
                .post(RequestBody.create(fileBytes, MediaType.parse("image/jpeg")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            final String responseBody = response.body().string();
            if (!response.isSuccessful()) {
                mainHandler.post(() -> callback.onFailure("B2 upload failed: " + responseBody));
                return;
            }
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);
            String uploadedFileName = json.get("fileName").getAsString();
            final String downloadUrl = "https://f005.backblazeb2.com/file/" + bucketName + "/" + uploadedFileName;
            mainHandler.post(() -> callback.onSuccess(downloadUrl));
        }
    }

    private String sha1(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
