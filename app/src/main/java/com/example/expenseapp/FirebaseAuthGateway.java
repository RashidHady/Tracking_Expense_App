package com.example.expenseapp;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;

/**
 * Small adapter around Firebase Authentication.
 *
 * Firebase is active when app/google-services.json was present during the build. Without that
 * project-specific file, the application deliberately keeps its original local SQLite login so
 * the project remains runnable and demonstrable offline.
 */
public final class FirebaseAuthGateway {

    public interface Callback {
        void onSuccess();
        void onFailure(String message);
    }

    private FirebaseAuthGateway() {
    }

    public static boolean isConfigured(Context context) {
        try {
            FirebaseApp.getInstance();
            return true;
        } catch (IllegalStateException ignored) {
            try {
                return FirebaseApp.initializeApp(context) != null;
            } catch (RuntimeException exception) {
                return false;
            }
        }
    }

    public static void createAccount(Context context, String name, String email,
                                     String password, Callback callback) {
        if (!isConfigured(context)) {
            callback.onFailure("Firebase is not configured");
            return;
        }
        FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (result.getUser() == null) {
                        callback.onFailure("Could not create the Firebase user");
                        return;
                    }
                    UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    result.getUser().updateProfile(profile)
                            .addOnCompleteListener(task -> callback.onSuccess());
                })
                .addOnFailureListener(exception ->
                        callback.onFailure(readableMessage(exception)));
    }

    public static void signIn(Context context, String email, String password, Callback callback) {
        if (!isConfigured(context)) {
            callback.onFailure("Firebase is not configured");
            return;
        }
        FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess())
                .addOnFailureListener(exception ->
                        callback.onFailure(readableMessage(exception)));
    }

    public static String getDisplayName() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return null;
        }
        return FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
    }

    public static void signOut(Context context) {
        if (isConfigured(context)) {
            FirebaseAuth.getInstance().signOut();
        }
    }

    private static String readableMessage(Exception exception) {
        String message = exception.getLocalizedMessage();
        return message == null || message.trim().isEmpty()
                ? "Firebase authentication failed" : message;
    }
}
