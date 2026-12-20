package com.jarvis.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int REQ_AUDIO = 71;
    private EditText messageBox, geminiKeyBox;
    private TextView conversation, status;
    private TextToSpeech tts;
    private SpeechRecognizer speech;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String languageTag = "en-IN";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE);
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.forLanguageTag("en-IN"));
                tts.setPitch(0.82f);
                tts.setSpeechRate(0.92f);
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speech = SpeechRecognizer.createSpeechRecognizer(this);
            speech.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { setStatus("Listening..."); }
                public void onBeginningOfSpeech() { setStatus("Listening..."); }
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { setStatus("Thinking..."); }
                public void onError(int e) { setStatus("Voice input stopped. Try again."); }
                public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        messageBox.setText(matches.get(0));
                        askJarvis(matches.get(0));
                    }
                }
                public void onPartialResults(Bundle p) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(16));
        page.setBackgroundColor(Color.rgb(5, 12, 28));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S.");
        title.setTextColor(Color.rgb(80, 220, 255));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.12f);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("PERSONAL AI ASSISTANT  •  GEMINI");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        page.addView(subtitle, matchWrap());

        status = new TextView(this);
        status.setText("SYSTEM ONLINE • Add your Gemini API key in Settings");
        status.setTextColor(Color.rgb(100, 230, 180));
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(14), 0, dp(12));
        page.addView(status, matchWrap());

        ScrollView scroll = new ScrollView(this);
        conversation = new TextView(this);
        conversation.setTextColor(Color.WHITE);
        conversation.setTextSize(16);
        conversation.setText("JARVIS: Hello! I am ready. Ask me something in Bengali, Hindi or English.");
        conversation.setPadding(dp(14), dp(14), dp(14), dp(14));
        conversation.setBackgroundColor(Color.rgb(12, 27, 48));
        scroll.addView(conversation);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(8);
        page.addView(scroll, scrollParams);

        messageBox = new EditText(this);
        messageBox.setSingleLine(false);
        messageBox.setMinLines(1);
        messageBox.setMaxLines(3);
        messageBox.setHint("Ask JARVIS anything...");
        messageBox.setHintTextColor(Color.GRAY);
        messageBox.setTextColor(Color.WHITE);
        messageBox.setPadding(dp(12), dp(8), dp(12), dp(8));
        page.addView(messageBox, matchWrap());

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button mic = makeButton("🎙 Speak");
        Button send = makeButton("Send");
        Button settings = makeButton("Settings");
        actions.addView(mic, new LinearLayout.LayoutParams(0, dp(48), 1));
        actions.addView(send, new LinearLayout.LayoutParams(0, dp(48), 1));
        actions.addView(settings, new LinearLayout.LayoutParams(0, dp(48), 1));
        page.addView(actions, matchWrap());

        mic.setOnClickListener(v -> startListening());
        send.setOnClickListener(v -> askJarvis(messageBox.getText().toString().trim()));
        settings.setOnClickListener(v -> showSettings());
        setContentView(page);
    }

    private void showSettings() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(10), dp(20), dp(5));
        TextView note = new TextView(this);
        note.setText("Paste your Gemini API key here. Keep it private. Get a key from Google AI Studio.");
        note.setTextColor(Color.DKGRAY);
        box.addView(note);
        geminiKeyBox = new EditText(this);
        geminiKeyBox.setHint("Gemini API key");
        geminiKeyBox.setSingleLine(true);
        geminiKeyBox.setText(prefs.getString("gemini_key", ""));
        box.addView(geminiKeyBox);
        new android.app.AlertDialog.Builder(this)
            .setTitle("JARVIS Settings")
            .setView(box)
            .setPositiveButton("Save", (d, w) -> {
                prefs.edit().putString("gemini_key", geminiKeyBox.getText().toString().trim()).apply();
                setStatus("Gemini key saved on this phone.");
                Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null).show();
    }

    private void startListening() {
        if (speech == null) {
            Toast.makeText(this, "Speech recognition is unavailable on this phone.", Toast.LENGTH_LONG).show();
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "auto");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-IN");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
        speech.startListening(intent);
    }

    private void askJarvis(String question) {
        if (question == null || question.trim().isEmpty()) return;
        String key = prefs.getString("gemini_key", "");
        append("YOU: " + question);
        messageBox.setText("");
        if (key.isEmpty()) {
            append("JARVIS: Open Settings and add your Gemini API key first.");
            setStatus("API key required");
            return;
        }
        setStatus("Thinking...");
        worker.execute(() -> {
            String answer;
            try { answer = callGemini(key, question); }
            catch (Exception ex) { answer = "Sorry, I could not connect. Check your internet and API key. Details: " + ex.getMessage(); }
            final String response = answer;
            runOnUiThread(() -> {
                append("JARVIS: " + response);
                setStatus("Ready");
                if (tts != null) tts.speak(response, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply");
            });
        });
    }

    private String callGemini(String key, String prompt) throws Exception {
        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + key);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(30000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        JSONObject part = new JSONObject().put("text",
            "You are JARVIS, a helpful personal assistant. Reply in the same language as the user (Bengali, Hindi, or English). Be concise and friendly. User says: " + prompt);
        JSONObject body = new JSONObject()
            .put("contents", new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(part))));
        byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream out = conn.getOutputStream()) { out.write(bytes); }
        int code = conn.getResponseCode();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
            code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(), StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) result.append(line);
        reader.close();
        conn.disconnect();
        JSONObject json = new JSONObject(result.toString());
        if (code < 200 || code >= 300) throw new Exception(json.optString("error", "HTTP " + code));
        return json.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
    }

    private void append(String text) {
        conversation.append("\n\n" + text);
    }
    private void setStatus(String text) { if (status != null) status.setText(text); }
    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0, 115, 160)));
        return b;
    }
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onDestroy() {
        if (speech != null) speech.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        worker.shutdownNow();
        super.onDestroy();
    }
}
