package com.melis.app;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root, content, nav;
    String page = "Home";
    int white = Color.rgb(245,240,255);
    int muted = Color.rgb(155,146,180);
    int accent = Color.rgb(174,130,255);
    int panel = Color.rgb(24,20,39);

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

    TextView text(String s,int size,int color){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    LinearLayout column(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(1);
        return l;
    }

    TextView action(String s){
        TextView t=text(s,15,white);
        t.setGravity(Gravity.CENTER);
        t.setBackground(bg(panel,22));
        t.setPadding(d(12),d(12),d(12),d(12));
        return t;
    }

    void space(LinearLayout l,int height){
        l.addView(new View(this),
            new LinearLayout.LayoutParams(1,d(height)));
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(9,8,19));
        getWindow().setNavigationBarColor(Color.rgb(9,8,19));
        render();
    }

    void render(){
        root=column();
        root.setPadding(d(20),d(8),d(20),d(12));
        root.setBackgroundColor(Color.rgb(9,8,19));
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

        menu.setOnClickListener(v->menu());

        content=column();
        root.addView(content,
            new LinearLayout.LayoutParams(-1,0,1));

        if(page.equals("Home")) home();
        else if(page.equals("Voice")) voice();
        else if(page.equals("Chat")||page.equals("Code"))
            chat();
        else info();

        navigation();
    }

    void open(String p){
        page=p;
        render();
    }

    void home(){
        space(content,20);

        TextView tag=text("YOUR INTELLIGENCE, REIMAGINED",10,accent);
        content.addView(tag);

        space(content,12);

        TextView greeting=text("How can I help?",31,white);
        content.addView(greeting);

        space(content,7);

        content.addView(text("Think. Create. Explore.",15,muted));

        content.addView(new Planet(),
            new LinearLayout.LayoutParams(-1,d(245)));

        LinearLayout row1=new LinearLayout(this);
        LinearLayout row2=new LinearLayout(this);

        tile(row1,"✦  New chat","Start a conversation","Chat");
        tile(row1,"</>  Code","Build something","Code");
        tile(row2,"◎  Voice","Talk to Melis","Voice");
        tile(row2,"◇  Memory","Manage context","Memory");

        content.addView(row1);
        space(content,10);
        content.addView(row2);

        space(content,15);

        TextView ask=action("Ask Melis anything...      ↗");
        ask.setGravity(Gravity.CENTER_VERTICAL);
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
        nav=new LinearLayout(this);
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

    void chat(){
        space(content,20);

        TextView label=text(page.equals("Code")
            ?"CREATE WITH MELIS":"A NEW CONVERSATION",11,accent);
        content.addView(label);

        space(content,14);

        TextView greeting=text(page.equals("Code")
            ?"Let's build something."
            :"What are you thinking?",26,white);
        content.addView(greeting);

        space(content,10);

        content.addView(text(page.equals("Code")
            ?"Describe your idea, language or project."
            :"Ask a question or explore an idea.",14,muted));

        ScrollView scroll=new ScrollView(this);
        TextView messages=text("",16,white);
        messages.setPadding(0,d(20),0,d(10));
        scroll.addView(messages);

        content.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout composer=new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(d(12),0,d(7),0);
        composer.setBackground(bg(panel,25));

        EditText input=new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(white);
        input.setHintTextColor(muted);
        input.setHint(page.equals("Code")
            ?"Describe your code..."
            :"Message Melis...");
        input.setBackgroundColor(Color.TRANSPARENT);

        TextView send=action("➤");

        composer.addView(input,
            new LinearLayout.LayoutParams(0,d(54),1));
        composer.addView(send);

        content.addView(composer);
        space(content,15);

        send.setOnClickListener(v->{
            String message=input.getText().toString().trim();
            if(message.isEmpty())return;

            messages.append("\nYou\n"+message+
                "\n\nMelis\nAI service is not connected yet.\n");
            input.setText("");
            scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
        });
    }

    void voice(){
        space(content,10);

        TextView label=text("MELIS • VOICE EXPERIENCE",11,accent);
        label.setGravity(Gravity.CENTER);
        content.addView(label);

        content.addView(new Planet(),
            new LinearLayout.LayoutParams(-1,0,1));

        TextView state=text("Ready to listen",24,white);
        state.setGravity(Gravity.CENTER);
        content.addView(state);

        space(content,8);

        TextView sub=text("Intelligence in motion",14,muted);
        sub.setGravity(Gravity.CENTER);
        content.addView(sub);

        space(content,20);

        TextView mic=action("◎");
        mic.setTextSize(30);
        mic.setBackground(bg(
            Color.rgb(78,48,140),50));

        LinearLayout.LayoutParams mp=
            new LinearLayout.LayoutParams(d(70),d(70));
        mp.gravity=Gravity.CENTER;
        content.addView(mic,mp);

        space(content,24);

        mic.setOnClickListener(v->
            state.setText("Microphone not connected"));
    }

    void info(){
        space(content,30);

        content.addView(text(page,29,white));
        space(content,14);

        String description;

        if(page.equals("Memory"))
            description="Manage the context Melis uses.\n\nShared AI memory is not connected yet.";
        else if(page.equals("History"))
            description="Your conversations will appear here after local storage is implemented.";
        else
            description="Melis 7.1 — Cosmic\n\nInterface edition.";

        content.addView(text(description,16,muted));
    }

    void menu(){
        String[] options={
            "Home","New chat","Code","Voice",
            "History","Memory","Settings"
        };

        new AlertDialog.Builder(this)
            .setTitle("Melis")
            .setItems(options,(dialog,index)->{
                String[] targets={
                    "Home","Chat","Code","Voice",
                    "History","Memory","Settings"
                };
                open(targets[index]);
            }).show();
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

            for(int i=0;i<65;i++){
                p.setShader(null);
                p.clearShadowLayer();
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(
                    50+(int)(70*Math.abs(
                        Math.sin(time+i))),
                    175,155,255));

                float sx=(float)(
                    (Math.sin(i*81.3)*.5+.5)*w);
                float sy=(float)(
                    (Math.cos(i*53.7)*.5+.5)*h);

                c.drawCircle(sx,sy,1+i%2,p);
            }

            float x=w/2;
            float y=h/2+(float)Math.sin(time)*d(4);
            float r=Math.min(w*.17f,h*.26f);

            p.setColor(Color.rgb(112,60,220));
            p.setShadowLayer(r,0,0,
                Color.rgb(110,45,245));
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

            for(int i=0;i<8;i++){
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.3f+i*.25f);
                p.setColor(Color.argb(
                    100+i*18,150+i*9,
                    100+i*10,255));

                float a=r*(1.3f+i*.12f);
                float b=r*(.35f+i*.04f);

                c.drawOval(x-a,y-b,x+a,y+b,p);
            }

            c.restore();
            p.setStyle(Paint.Style.FILL);

            p.setColor(Color.rgb(120,225,255));
            p.setShadowLayer(12,0,0,Color.CYAN);

            c.drawCircle(
                x+(float)Math.cos(time)*r*1.7f,
                y+(float)Math.sin(time)*r*.55f,
                d(3),p);

            p.clearShadowLayer();
            postInvalidateDelayed(33);
        }
    }
}
