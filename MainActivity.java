package com.melis.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root, content, nav;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private boolean listening = false;
    private String currentPage = "Home";
    private final int BG = 0xFF080A14, PANEL = 0xFF15192B, PURPLE = 0xFF9B7BFF, CYAN = 0xFF48C9F5;
    private final ArrayList<String> history = new ArrayList<>();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        tts = new TextToSpeech(this, status -> { if(status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("en","US")); });
        showPage("Home");
    }

    private TextView text(String s, int size, int color) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setPadding(8,8,8,8); return v;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(1); return l;
    }
    private Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setOnClickListener(v -> r.run()); return b;
    }
    private void showPage(String page) {
        currentPage = page;
        root = column(); root.setBackgroundColor(BG);
        root.setPadding(18,18,18,12);
        setContentView(root);
        TextView brand = text("M E L I S     ✦     AI ASSISTANT", 17, PURPLE);
        root.addView(brand);
        content = column();
        ScrollView scroll = new ScrollView(this); scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setBackgroundColor(PANEL);
        for(String item : new String[]{"Home","Chat","Voice","Code","Settings"}) {
            Button b = button(item, () -> showPage(item));
            b.setTextSize(11); nav.addView(b, new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(nav);
        if(page.equals("Home")) home();
        else if(page.equals("Chat")) chat();
        else if(page.equals("Voice")) voice();
        else if(page.equals("Code")) code();
        else settings();
    }
    private void home() {
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(text("Welcome to MELIS", 25, -1));
        ImageView planet = new ImageView(this); planet.setImageResource(com.melis.app.R.drawable.planet);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(220,220); p.topMargin=20; p.bottomMargin=20;
        content.addView(planet,p);
        content.addView(text("Your AI workspace",16,0xFFB8C0D8));
        content.addView(button("Start a conversation", () -> showPage("Chat")));
        content.addView(button("Open voice assistant", () -> showPage("Voice")));
        content.addView(button("Open code workspace", () -> showPage("Code")));
        content.addView(text("Chat, Voice and Code are separate workspaces. Cloud AI requires a configured secure backend.",12,0xFF8993AE));
    }
    private void chat() {
        content.addView(text("CHAT",22,-1));
        TextView log = text(history.isEmpty() ? "Hello! I am MELIS. Connect an AI backend in Settings to enable cloud conversations." : String.join("\\n\\n",history),15,0xFFE6E9F5);
        content.addView(log);
        EditText input = new EditText(this); input.setHint("Write a message…"); input.setTextColor(-1); input.setHintTextColor(0xFF8993AE);
        content.addView(input);
        content.addView(button("Send", () -> {
            String s=input.getText().toString().trim(); if(s.isEmpty()) return;
            history.add("You: "+s); history.add("MELIS: Cloud AI is not connected yet. Configure a backend endpoint in Settings.");
            showPage("Chat");
        }));
        content.addView(button("Clear conversation", () -> { history.clear(); showPage("Chat"); }));
    }
    private void voice() {
        content.addView(text("VOICE",22,-1));
        content.addView(text("Speech recognition and device text-to-speech are available locally. Live AI voice needs a backend.",14,0xFFB8C0D8));
        content.addView(button(listening ? "Stop listening" : "🎙 Start listening", () -> {
            if(listening) { if(recognizer!=null) recognizer.cancel(); listening=false; showPage("Voice"); return; }
            startListening();
        }));
        content.addView(button("Speak a test phrase", () -> { if(tts!=null) tts.speak("Hello, this is MELIS.",TextToSpeech.QUEUE_FLUSH,null,"melis-test"); }));
    }
    private void startListening() {
        if(!SpeechRecognizer.isRecognitionAvailable(this)) { toast("Speech recognition is not available on this device."); return; }
        if(androidx.core.content.ContextCompat.checkSelfPermission(this,android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},10); return;
        }
        recognizer=SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { listening=true; }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { listening=false; }
            public void onError(int e) { listening=false; toast("Voice recognition error: "+e); }
            public void onResults(Bundle b) {
                listening=false; ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if(a!=null&&!a.isEmpty()) { String heard=a.get(0); history.add("You (voice): "+heard); if(tts!=null) tts.speak("I heard: "+heard,TextToSpeech.QUEUE_FLUSH,null,"heard"); }
                showPage("Voice");
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR");
        recognizer.startListening(i); toast("Listening…");
    }
    private void code() {
        content.addView(text("CODE WORKSPACE",22,-1));
        content.addView(text("Draft code, keep snippets locally, and prepare requests for a coding AI backend.",14,0xFFB8C0D8));
        EditText task=new EditText(this); task.setHint("Describe the code you need…"); task.setMinLines(3); task.setGravity(Gravity.TOP); task.setTextColor(-1);
        content.addView(task);
        content.addView(button("Save local request", () -> {
            String s=task.getText().toString().trim(); if(!s.isEmpty()){ history.add("Code task: "+s); toast("Saved in this session."); }
        }));
        content.addView(text("No code-generation API is connected in this build.",12,0xFF8993AE));
    }
    private void settings() {
        content.addView(text("SETTINGS",22,-1));
        content.addView(text("Appearance",16,CYAN));
        content.addView(text("Dark cosmic theme is enabled.",14,-1));
        content.addView(text("AI provider",16,CYAN));
        content.addView(text("Backend endpoint: not configured",14,-1));
        content.addView(text("For security, API keys must stay on a backend server and must never be embedded in the APK.",13,0xFFB8C0D8));
        content.addView(text("Privacy",16,CYAN));
        content.addView(text("Conversation history in this starter build is kept in memory and is cleared when the app process ends.",13,0xFFB8C0D8));
        content.addView(button("Open Android settings", () -> startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS))));
        content.addView(button("About MELIS", () -> new AlertDialog.Builder(this).setTitle("MELIS 8.0").setMessage("Native Android starter project. Cloud AI and persistent memory are not connected.").setPositiveButton("OK",null).show()));
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    @Override protected void onDestroy() {
        if(recognizer!=null) recognizer.destroy();
        if(tts!=null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
