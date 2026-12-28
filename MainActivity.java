package com.melis.app;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;import android.graphics.Color;import android.graphics.drawable.GradientDrawable;import android.view.Gravity;import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff10132a);getWindow().setNavigationBarColor(0xff10132a);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setPadding(30,40,30,40);l.setBackgroundColor(0xff10132a);
 TextView title=new TextView(this);title.setText("M E L I S");title.setTextSize(26);title.setTextColor(0xffc5b8ff);l.addView(title);
 Button mic=new Button(this);mic.setText("◉");mic.setTextSize(64);mic.setTextColor(Color.WHITE);GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffa6eaff,0xff6754df,0xff352164});g.setCornerRadius(1000);mic.setBackground(g);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(240,240);p.setMargins(0,70,0,50);l.addView(mic,p);
 TextView status=new TextView(this);status.setText("Tap to talk • AI preview");status.setTextColor(Color.WHITE);l.addView(status);setContentView(l);mic.setOnClickListener(v->startActivity(new Intent(this,VoiceActivity.class)));}
}