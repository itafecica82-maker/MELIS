package com.melis.app;

import android.Manifest;
import android.app.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.media.MediaRecorder;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout root, body, bar;
    TextView title, status, conversation;
    EditText input;
    Orb orb;
    MediaRecorder mic;
    Handler handler = new Handler();
    boolean listening = false;
    String mode = "Voice";

    int white = Color.rgb(244,239,255);
    int purple = Color.rgb(174,130,255);
    int muted = Color.rgb(145,133,173);

    int dp(float n){
        return (int)(n*getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable bg(int color, int radius){
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String s,int size,int color){
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(9,8,19));
        getWindow().setNavigationBarColor(Color.rgb(9,8,19));
        render();
    }

    void render(){
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(20),dp(10),dp(20),dp(12));
        root.setBackgroundColor(Color.rgb(9,8,19));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        title = text("Melis",28,white);
        title.setTypeface(null,1);

        TextView version = text("SATURN",10,purple);
        version.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);

        header.addView(title,
            new LinearLayout.LayoutParams(0,dp(54),1));
        header.addView(version);
        root.addView(header);

        body = new LinearLayout(this);
        body.setOrientation(1);
        root.addView(body,
            new LinearLayout.LayoutParams(-1,0,1));

        if(mode.equals("Voice")) voice();
        else chat();

        bar = new LinearLayout(this);
        bar.setPadding(dp(5),dp(5),dp(5),dp(5));
        bar.setBackground(bg(Color.rgb(20,16,34),24));

        for(String m:new String[]{"Voice","Chat","Code"}){
            TextView tab = text(m,14,
                mode.equals(m)?white:muted);
            tab.setGravity(Gravity.CENTER);

            if(mode.equals(m))
                tab.setBackground(bg(
                    Color.rgb(57,38,89),19));

            bar.addView(tab,
                new LinearLayout.LayoutParams(0,dp(48),1));

            tab.setOnClickListener(v->{
                stopMic();
                mode=m;
                render();
            });
        }

        root.addView(bar);
    }

    void voice(){
        TextView caption=text("INTELLIGENCE IN MOTION",11,muted);
        caption.setGravity(Gravity.CENTER);
        body.addView(caption);

        orb = new Orb();
        body.addView(orb,
            new LinearLayout.LayoutParams(-1,0,1));

        TextView hello=text("How can I help?",23,white);
        hello.setGravity(Gravity.CENTER);
        body.addView(hello);

        status=text("Tap to listen",13,muted);
        status.setGravity(Gravity.CENTER);
        body.addView(status);

        TextView button=text("◉",32,white);
        button.setGravity(Gravity.CENTER);
        button.setBackground(bg(Color.rgb(83,48,145),30));

        LinearLayout.LayoutParams bp=
            new LinearLayout.LayoutParams(dp(62),dp(62));
        bp.gravity=Gravity.CENTER;
        bp.setMargins(0,dp(18),0,dp(24));
        body.addView(button,bp);

        button.setOnClickListener(v->{
            if(listening) stopMic();
            else startMic();
        });
    }

    void chat(){
        conversation=text(
            mode.equals("Code")
            ? "Let's build something.\n\nDescribe your coding idea."
            : "Hello.\n\nWhat would you like to explore?",
            19,white);

        conversation.setGravity(Gravity.TOP);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(conversation);
        body.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        input=new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(white);
        input.setHintTextColor(muted);
        input.setHint("Message Melis...");
        input.setPadding(dp(16),0,dp(12),0);
        input.setBackground(bg(Color.rgb(25,20,40),18));

        LinearLayout.LayoutParams ip=
            new LinearLayout.LayoutParams(-1,dp(52));
        ip.setMargins(0,0,0,dp(14));
        body.addView(input,ip);

        TextView send=text("Send  →",15,white);
        send.setGravity(Gravity.CENTER);
        send.setBackground(bg(Color.rgb(83,48,145),18));

        LinearLayout.LayoutParams sp=
            new LinearLayout.LayoutParams(-1,dp(48));
        sp.setMargins(0,0,0,dp(18));
        body.addView(send,sp);

        send.setOnClickListener(v->{
            String s=input.getText().toString().trim();
            if(s.isEmpty()) return;
            conversation.append("\n\nYou\n"+s+
                "\n\nMelis\nAI service is not connected yet.");
            input.setText("");
            scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
        });
    }

    void startMic(){
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{
                Manifest.permission.RECORD_AUDIO},10);
            return;
        }

        try{
            mic=new MediaRecorder();
            mic.setAudioSource(MediaRecorder.AudioSource.MIC);
            mic.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mic.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mic.setOutputFile(getCacheDir()+"/melis_audio.m4a");
            mic.prepare();
            mic.start();

            listening=true;
            status.setText("Listening...");
            sample();

        }catch(Exception e){
            status.setText("Microphone unavailable");
            stopMic();
        }
    }

    void sample(){
        if(!listening || mic==null) return;
        try{
            float volume=mic.getMaxAmplitude()/32767f;
            orb.level=Math.min(1f,volume*4f);
        }catch(Exception ignored){}
        handler.postDelayed(this::sample,50);
    }

    void stopMic(){
        listening=false;
        if(orb!=null) orb.level=0;
        if(status!=null) status.setText("Tap to listen");
        if(mic!=null){
            try{mic.stop();}catch(Exception ignored){}
            mic.release();
            mic=null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int r,String[] p,int[] g){
        super.onRequestPermissionsResult(r,p,g);
        if(r==10 && g.length>0 &&
            g[0]==PackageManager.PERMISSION_GRANTED)
            startMic();
    }

    @Override protected void onDestroy(){
        stopMic();
        super.onDestroy();
    }

    class Orb extends View{
        Paint p=new Paint(3);
        Random random=new Random(18);
        float[] stars=new float[240];
        float time=0,level=0;

        Orb(){
            super(MainActivity.this);
            for(int i=0;i<stars.length;i++)
                stars[i]=random.nextFloat();
            setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        }

        protected void onDraw(Canvas c){
            super.onDraw(c);
            float w=getWidth(),h=getHeight();
            if(w==0||h==0)return;
            time+=0.018f;

            for(int i=0;i<80;i++){
                p.setShader(null);
                p.clearShadowLayer();
                p.setColor(Color.argb(
                    55+(int)(50*Math.abs(Math.sin(time+i))),
                    175,155,255));
                c.drawCircle(stars[i*3]*w,
                    stars[i*3+1]*h,
                    0.6f+stars[i*3+2],p);
            }

            float x=w/2;
            float y=h/2+(float)Math.sin(time)*dp(5);
            float r=Math.min(w*0.19f,h*0.25f)
                *(1+level*0.22f);

            p.setShader(null);
            p.setColor(Color.rgb(106,60,220));
            p.setShadowLayer(r*0.9f,0,0,
                Color.rgb(112,47,255));
            c.drawCircle(x,y,r,p);
            p.clearShadowLayer();

            p.setShader(new RadialGradient(
                x-r*.35f,y-r*.4f,r*1.65f,
                new int[]{Color.rgb(232,204,255),
                Color.rgb(145,90,248),
                Color.rgb(67,43,153),
                Color.rgb(18,15,53)},
                null,Shader.TileMode.CLAMP));

            c.drawCircle(x,y,r,p);
            p.setShader(null);

            c.save();
            c.rotate(-17,x,y);

            for(int i=0;i<8;i++){
                float a=r*(1.3f+i*.12f);
                float b=r*(.35f+i*.035f);

                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.3f+i*.3f);
                p.setColor(Color.argb(
                    105+i*17,145+i*10,
                    100+i*9,255));

                c.drawOval(x-a,y-b,x+a,y+b,p);
            }
            c.restore();

            p.setStyle(Paint.Style.FILL);
            float sx=x+(float)Math.cos(time)*r*1.7f;
            float sy=y+(float)Math.sin(time)*r*.55f;

            p.setColor(Color.rgb(120,225,255));
            p.setShadowLayer(14,0,0,Color.CYAN);
            c.drawCircle(sx,sy,dp(3),p);
            p.clearShadowLayer();

            postInvalidateDelayed(33);
        }
    }
}
