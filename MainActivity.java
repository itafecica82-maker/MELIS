package com.melis.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    int white=Color.rgb(245,240,255);
    int muted=Color.rgb(155,146,180);
    int accent=Color.rgb(174,130,255);
    int panel=Color.rgb(24,20,39);
    int dark=Color.rgb(9,8,19);

    String page="Home";
    LinearLayout root,content,chatLog,draft;
    ScrollView chatScroll;
    EditText input;
    Uri selectedPhoto;
    MediaRecorder recorder;
    MediaPlayer player;
    String audioPath;
    boolean recording=false;
    ArrayList<String> history=new ArrayList<>();

    int d(int n){
        return (int)(n*getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable bg(int color,int radius){
        GradientDrawable g=new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(d(radius));
        return g;
    }

    LinearLayout column(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(1);
        return l;
    }

    TextView text(String s,int size,int color){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    TextView action(String s){
        TextView t=text(s,15,white);
        t.setGravity(Gravity.CENTER);
        t.setPadding(d(12),d(12),d(12),d(12));
        t.setBackground(bg(panel,20));
        return t;
    }

    void space(LinearLayout l,int n){
        l.addView(new View(this),
            new LinearLayout.LayoutParams(1,d(n)));
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);
        render();
    }

    void open(String p){
        page=p;
        render();
    }

    void render(){

        root=column();
        root.setPadding(d(20),d(8),d(20),d(12));
        root.setBackgroundColor(dark);
        setContentView(root);

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo=text("Melis",27,white);
        logo.setTypeface(null,1);

        TextView menu=text("☰",25,accent);
        menu.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);

        header.addView(logo,
            new LinearLayout.LayoutParams(0,d(55),1));
        header.addView(menu);
        root.addView(header);

        menu.setOnClickListener(v->showMenu());

        content=column();
        root.addView(content,
            new LinearLayout.LayoutParams(-1,0,1));

        if(page.equals("Home"))home();
        else if(page.equals("Chat")||page.equals("Code"))
            chat();
        else if(page.equals("Voice"))voice();
        else if(page.equals("Settings"))settings();
        else info();

        navigation();
    }

    void home(){

        space(content,20);
        content.addView(text(
            "YOUR INTELLIGENCE, REIMAGINED",10,accent));

        space(content,12);
        content.addView(text("How can I help?",31,white));

        space(content,7);
        content.addView(text(
            "Think. Create. Explore.",15,muted));

        content.addView(new Planet(),
            new LinearLayout.LayoutParams(-1,d(220)));

        LinearLayout r1=new LinearLayout(this);
        LinearLayout r2=new LinearLayout(this);

        tile(r1,"✦  New chat","Start a conversation","Chat");
        tile(r1,"</>  Code","Build something","Code");
        tile(r2,"◎  Voice","Talk to Melis","Voice");
        tile(r2,"◇  Memory","Manage context","Memory");

        content.addView(r1);
        space(content,10);
        content.addView(r2);
        space(content,16);

        TextView ask=action("Ask Melis anything...      ↗");
        ask.setTextColor(muted);
        content.addView(ask);

        ask.setOnClickListener(v->open("Chat"));
    }

    void tile(LinearLayout row,String name,
              String description,String target){

        LinearLayout card=column();
        card.setPadding(d(14),d(15),d(8),d(15));
        card.setBackground(bg(panel,19));

        card.addView(text(name,17,white));
        space(card,7);
        card.addView(text(description,11,muted));

        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(0,d(82),1);
        lp.setMargins(0,0,d(8),0);
        row.addView(card,lp);

        card.setOnClickListener(v->open(target));
    }

    void navigation(){

        LinearLayout nav=new LinearLayout(this);
        nav.setPadding(d(5),d(5),d(5),d(5));
        nav.setBackground(bg(panel,25));

        String[] names={"Home","Chat","Code","Voice"};
        String[] icons={"⌂","✦","</>","◎"};

        for(int i=0;i<names.length;i++){

            final String target=names[i];

            TextView t=text(
                icons[i]+"\n"+names[i],12,
                page.equals(target)?white:muted);

            t.setGravity(Gravity.CENTER);

            if(page.equals(target))
                t.setBackground(bg(
                    Color.rgb(61,41,95),20));

            nav.addView(t,
                new LinearLayout.LayoutParams(0,d(52),1));

            t.setOnClickListener(v->open(target));
        }

        root.addView(nav);
    }

    void showMenu(){

        String[] names={
            "Home","New chat","Code","Voice",
            "History","Memory","Settings"
        };

        String[] targets={
            "Home","Chat","Code","Voice",
            "History","Memory","Settings"
        };

        new AlertDialog.Builder(this)
            .setTitle("Melis")
            .setItems(names,(dialog,index)->
                open(targets[index]))
            .show();
    }

    void chat(){

        space(content,12);

        content.addView(text(
            page.equals("Code")
                ?"Let's build something."
                :"What can I help with?",
            26,white));

        chatScroll=new ScrollView(this);

        if(chatLog==null)
            chatLog=column();

        if(chatLog.getParent()!=null)
            ((android.view.ViewGroup)
                chatLog.getParent()).removeView(chatLog);

        chatScroll.addView(chatLog);

        content.addView(chatScroll,
            new LinearLayout.LayoutParams(-1,0,1));

        draft=column();
        content.addView(draft);
        showDraft();

        LinearLayout composer=new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(d(8),0,d(8),0);
        composer.setBackground(bg(panel,28));

        TextView photo=action("＋");
        photo.setTextSize(24);

        input=new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(white);
        input.setHintTextColor(muted);
        input.setHint(page.equals("Code")
            ?"Describe your idea..."
            :"Ask Melis anything...");
        input.setBackgroundColor(Color.TRANSPARENT);

        TextView voice=action("◉");
        TextView send=action("➤");

        composer.addView(photo);
        composer.addView(input,
            new LinearLayout.LayoutParams(0,d(56),1));
        composer.addView(voice);
        composer.addView(send);

        content.addView(composer);
        space(content,15);

        photo.setOnClickListener(v->choosePhoto());

        voice.setOnClickListener(v->{
            if(recording){
                finishRecording();
                voice.setText("◉");
            }else{
                beginRecording();
                if(recording)voice.setText("■");
            }
        });

        send.setOnClickListener(v->{

            String message=input.getText()
                .toString().trim();

            if(message.isEmpty()&&selectedPhoto==null)
                return;

            if(!message.isEmpty())
                addMessage("You",message);

            if(selectedPhoto!=null){
                addPhoto(selectedPhoto);
                selectedPhoto=null;
                showDraft();
            }

            addMessage("Melis",
                "AI service is not connected yet.");

            input.setText("");
        });
    }

    void addMessage(String name,String message){

        boolean large=getPreferences(0)
            .getBoolean("largeText",false);

        TextView bubble=text(
            name+"\n"+message,
            large?19:16,white);

        bubble.setPadding(d(16),d(14),d(16),d(14));
        bubble.setBackground(bg(panel,20));

        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(-1,-2);

        lp.setMargins(0,d(8),0,d(8));

        chatLog.addView(bubble,lp);

        if(name.equals("You"))
            history.add(message);

        chatScroll.post(()->
            chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    void choosePhoto(){

        Intent i=new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");

        startActivityForResult(i,101);
    }

    @Override protected void onActivityResult(
        int request,int result,Intent data){

        super.onActivityResult(request,result,data);

        if(request==101&&result==RESULT_OK
            &&data!=null){

            selectedPhoto=data.getData();

            if(draft!=null)showDraft();
        }
    }

    void showDraft(){

        if(draft==null)return;

        draft.removeAllViews();

        if(selectedPhoto==null)return;

        LinearLayout row=new LinearLayout(this);

        ImageView preview=new ImageView(this);
        preview.setImageURI(selectedPhoto);
        preview.setScaleType(
            ImageView.ScaleType.CENTER_CROP);

        row.addView(preview,
            new LinearLayout.LayoutParams(d(100),d(100)));

        TextView remove=action("✕");
        row.addView(remove);

        remove.setOnClickListener(v->{
            selectedPhoto=null;
            showDraft();
        });

        draft.addView(row);
    }

    void addPhoto(Uri uri){

        ImageView image=new ImageView(this);
        image.setImageURI(uri);
        image.setAdjustViewBounds(true);
        image.setMaxHeight(d(260));

        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(-1,-2);

        lp.setMargins(0,d(10),0,d(10));
        chatLog.addView(image,lp);

        chatScroll.post(()->
            chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    void beginRecording(){

        if(checkSelfPermission(
            Manifest.permission.RECORD_AUDIO)
            !=PackageManager.PERMISSION_GRANTED){

            requestPermissions(new String[]{
                Manifest.permission.RECORD_AUDIO
            },20);

            return;
        }

        try{

            audioPath=getCacheDir()+
                "/melis_"+System.currentTimeMillis()+
                ".m4a";

            recorder=new MediaRecorder();

            recorder.setAudioSource(
                MediaRecorder.AudioSource.MIC);

            recorder.setOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4);

            recorder.setAudioEncoder(
                MediaRecorder.AudioEncoder.AAC);

            recorder.setOutputFile(audioPath);
            recorder.prepare();
            recorder.start();

            recording=true;

            Toast.makeText(this,
                "Recording...",
                Toast.LENGTH_SHORT).show();

        }catch(Exception e){

            if(recorder!=null){
                recorder.release();
                recorder=null;
            }

            recording=false;

            Toast.makeText(this,
                "Microphone unavailable",
                Toast.LENGTH_SHORT).show();
        }
    }

    void finishRecording(){

        if(recorder==null)return;

        try{

            recorder.stop();
            String path=audioPath;

            TextView audio=action("▶  Voice message");

            LinearLayout.LayoutParams lp=
                new LinearLayout.LayoutParams(-1,d(58));

            lp.setMargins(0,d(8),0,d(8));

            chatLog.addView(audio,lp);

            audio.setOnClickListener(v->playVoice(path));

            chatScroll.post(()->
                chatScroll.fullScroll(View.FOCUS_DOWN));

        }catch(Exception e){

            Toast.makeText(this,
                "Recording too short",
                Toast.LENGTH_SHORT).show();

        }finally{

            recorder.release();
            recorder=null;
            recording=false;
        }
    }

    void playVoice(String path){

        try{

            if(player!=null)player.release();

            player=new MediaPlayer();
            player.setDataSource(path);
            player.prepare();
            player.start();

            player.setOnCompletionListener(mp->{
                mp.release();
                if(player==mp)player=null;
            });

        }catch(Exception e){

            Toast.makeText(this,
                "Cannot play audio",
                Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onRequestPermissionsResult(
        int request,String[] permissions,int[] results){

        super.onRequestPermissionsResult(
            request,permissions,results);

        if(request==20&&results.length>0&&
            results[0]==PackageManager.PERMISSION_GRANTED){

            Toast.makeText(this,
                "Microphone ready. Tap again.",
                Toast.LENGTH_SHORT).show();
        }
    }

    void voice(){

        space(content,12);

        TextView label=text(
            "MELIS • VOICE EXPERIENCE",11,accent);

        label.setGravity(Gravity.CENTER);
        content.addView(label);

        content.addView(new Planet(),
            new LinearLayout.LayoutParams(-1,0,1));

        TextView state=text("Ready to listen",24,white);
        state.setGravity(Gravity.CENTER);
        content.addView(state);

        space(content,8);

        TextView sub=text(
            "Intelligence in motion",14,muted);

        sub.setGravity(Gravity.CENTER);
        content.addView(sub);

        space(content,20);

        TextView mic=action("◎");
        mic.setTextSize(30);
        mic.setBackground(bg(
            Color.rgb(78,48,140),50));

        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(d(70),d(70));

        lp.gravity=Gravity.CENTER;
        content.addView(mic,lp);

        space(content,24);

        mic.setOnClickListener(v->{
            open("Chat");
            Toast.makeText(this,
                "Use the microphone in Chat",
                Toast.LENGTH_SHORT).show();
        });
    }

    void section(LinearLayout target,String name){

        space(target,18);

        target.addView(text(
            name.toUpperCase(),11,accent));

        space(target,8);
    }

    void settingRow(
        LinearLayout target,
        String icon,String name,
        String description,Runnable click){

        LinearLayout card=column();

        card.setPadding(
            d(16),d(14),d(16),d(14));

        card.setBackground(bg(panel,20));

        card.addView(text(
            icon+"   "+name,16,white));

        space(card,5);
        card.addView(text(description,12,muted));

        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(-1,-2);

        lp.setMargins(0,0,0,d(8));

        target.addView(card,lp);

        if(click!=null)
            card.setOnClickListener(v->click.run());
    }

    void settings(){

        ScrollView scroll=new ScrollView(this);
        LinearLayout s=column();

        TextView heading=text("Settings",32,white);
        heading.setTypeface(null,1);

        s.addView(heading);
        space(s,6);
        s.addView(text("Make Melis yours.",15,muted));

        section(s,"Preferences");

        boolean large=getPreferences(0)
            .getBoolean("largeText",false);

        settingRow(s,"Aa","Text size",
            large?"Large":"Standard",()->{

            new AlertDialog.Builder(this)
                .setTitle("Text size")
                .setSingleChoiceItems(
                    new String[]{"Standard","Large"},
                    large?1:0,(dialog,which)->{

                        getPreferences(0).edit()
                            .putBoolean(
                                "largeText",which==1)
                            .apply();

                        dialog.dismiss();
                        render();
                    }).show();
        });

        settingRow(s,"◐","Appearance",
            "Cosmic dark theme",null);

        section(s,"Personalization");

        settingRow(s,"◇","Memory",
            "AI memory not connected",
            ()->open("Memory"));

        section(s,"Data & Privacy");

        settingRow(s,"▤","Conversation history",
            "Current session",
            ()->open("History"));

        settingRow(s,"⌫","Clear conversation",
            "Remove current messages",()->{

            new AlertDialog.Builder(this)
                .setTitle("Clear conversation?")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Clear",
                    (dialog,which)->{

                        chatLog=null;
                        draft=null;
                        selectedPhoto=null;
                        history.clear();

                        Toast.makeText(this,
                            "Conversation cleared",
                            Toast.LENGTH_SHORT).show();
                    }).show();
        });

        settingRow(s,"♧","Audio cache",
            "Remove temporary recordings",()->{

            if(recording){
                Toast.makeText(this,
                    "Stop recording first",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Clear audio cache?")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Clear",
                    (dialog,which)->{

                        if(player!=null){
                            player.release();
                            player=null;
                        }

                        java.io.File[] files=
                            getCacheDir().listFiles();

                        if(files!=null){
                            for(java.io.File f:files){

                                if(f.getName()
                                    .startsWith("melis_"))
                                    f.delete();
                            }
                        }

                        Toast.makeText(this,
                            "Audio cache cleared",
                            Toast.LENGTH_SHORT).show();
                    }).show();
        });

        section(s,"About");

        settingRow(s,"✦","Melis 7.2",
            "Cosmic • Multimodal",null);

        settingRow(s,"◎","AI connection",
            if(history.isEmpty()){

    content.addView(text(
        "No messages yet.",16,muted));

}else{

    for(String message:history){

        TextView item=action(message);
        content.addView(item);
        space(content,8);
    }
}
}
}

@Override protected void onDestroy(){

    if(recorder!=null){
        try{
            recorder.stop();
        }catch(Exception ignored){}

        recorder.release();
    }

    if(player!=null){
        player.release();
    }

    super.onDestroy();
}

class Planet extends View{

    Paint p=new Paint(3);
    float time=0;

    Planet(){
        super(MainActivity.this);
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }

    protected void onDraw(Canvas c){

        super.onDraw(c);

        float w=getWidth(),h=getHeight();

        if(w==0||h==0)return;

        time+=0.016f;

        float x=w/2;
        float y=h/2+(float)Math.sin(time)*d(4);
        float r=Math.min(w*.17f,h*.26f);

        p.setColor(Color.rgb(112,60,220));
        p.setShadowLayer(r,0,0,Color.rgb(110,45,245));
        c.drawCircle(x,y,r,p);
        p.clearShadowLayer();

        p.setShader(new RadialGradient(
            x-r*.35f,y-r*.4f,r*1.6f,
            new int[]{
                Color.rgb(225,200,255),
                Color.rgb(137,85,245),
                Color.rgb(58,38,140),
                Color.rgb(17,14,48)
            },null,Shader.TileMode.CLAMP));

        c.drawCircle(x,y,r,p);
        p.setShader(null);

        c.save();
        c.rotate(-17,x,y);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(Color.rgb(180,140,255));

        c.drawOval(
            x-r*1.7f,y-r*.45f,
            x+r*1.7f,y+r*.45f,p);

        c.restore();

        p.setStyle(Paint.Style.FILL);
        postInvalidateDelayed(33);
    }
}
}
              
