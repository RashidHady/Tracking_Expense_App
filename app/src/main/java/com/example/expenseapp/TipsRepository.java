package com.example.expenseapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Loads and caches one daily motivational quote from the DummyJSON Web API. */
public class TipsRepository {

    private static final String ENDPOINT = "https://dummyjson.com/quotes/random";
    private static final String PREFS = "daily_tip_cache";
    private static final String KEY_DATE = "date";
    private static final String KEY_QUOTE = "quote";
    private static final String KEY_AUTHOR = "author";

    public interface Callback {
        void onLoaded(String quote, String author);
        void onError();
    }

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public TipsRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public void loadDaily(boolean forceRefresh, Callback callback) {
        SharedPreferences cache = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String cachedQuote = cache.getString(KEY_QUOTE, null);
        if (!forceRefresh && today.equals(cache.getString(KEY_DATE, null))
                && cachedQuote != null) {
            callback.onLoaded(cachedQuote, cache.getString(KEY_AUTHOR, ""));
            return;
        }

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Accept", "application/json");
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new IOException("Unexpected response " + connection.getResponseCode());
                }
                String body = readAll(connection.getInputStream());
                JSONObject json = new JSONObject(body);
                String quote = json.getString("quote");
                String author = json.optString("author", "");
                cache.edit()
                        .putString(KEY_DATE, today)
                        .putString(KEY_QUOTE, quote)
                        .putString(KEY_AUTHOR, author)
                        .apply();
                mainHandler.post(() -> callback.onLoaded(quote, author));
            } catch (Exception exception) {
                if (cachedQuote != null) {
                    String author = cache.getString(KEY_AUTHOR, "");
                    mainHandler.post(() -> callback.onLoaded(cachedQuote, author));
                } else {
                    mainHandler.post(callback::onError);
                }
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    public void close() {
        executor.shutdownNow();
    }

    private static String readAll(InputStream stream) throws IOException {
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }
        return result.toString();
    }
}
