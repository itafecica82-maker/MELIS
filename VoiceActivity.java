package com.melis.app;
import android.app.Activity;import android.app.AlertDialog;import android.content.Intent;import android.os.Bundle;import android.speech.RecognizerIntent;
public class VoiceActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);try{startActivityForResult(i,1);}catch(Exception e){show("Speech recognition unavailable");}}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==1){if(c==RESULT_OK&&d!=null){java.util.ArrayList<String> t=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(t!=null&&!t.isEmpty()){show(t.get(0)+"\nAI not connected");return;}}finish();}}
 void show(String t){new AlertDialog.Builder(this).setTitle("MELIS Voice").setMessage(t).setPositiveButton("Close",(d,w)->finish()).setOnCancelListener(d->finish()).show();}
}