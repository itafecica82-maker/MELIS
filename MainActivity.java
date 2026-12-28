package com.melis.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout root, panel, nav;
    EditText input;
    TextView output, heading;
    String mode = "VOICE";

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundColor(Color.rgb(38,25,66));
        return b;
    }

    void base() {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(20,30,20,20);
        root.setBackgroundColor(Color.rgb(7,6,20));
        setContentView(root);

        TextView logo = text("✦  M E L I S",28);
        logo.setTextColor(Color.rgb(188,151,255));
        root.addView(logo);

        heading = text(mode,17);
        root.addView(heading);
    }

    void navigation() {
        nav = new LinearLayout(this);
        nav.setOrientation(0);

        for(String m : new String[]{"VOICE","CHAT","CODE"}) {
            Button b = button(m);
            nav.addView(b,new LinearLayout.LayoutParams(0,55,1));
            b.setOnClickListener(v -> {
                mode = m;
                if(m.equals("VOICE")) showHome();
                else showChat();
            });
        }
        root.addView(nav);
    }

    void showHome() {
        mode = "VOICE";
        base();

        Saturn planet = new Saturn();

        root.addView(planet,
            new LinearLayout.LayoutParams(
                -1,0,1));

        TextView status = text("MELIS 7.0 • SATURN EDITION",15);
        status.setTextColor(Color.rgb(177,146,255));
        root.addView(status);

        TextView desc = text(
            "YOUR INTELLIGENT ASSISTANT",13);
        root.addView(desc);

        Button demo = button("◉  VOICE ANIMATION");
        root.addView(demo);

        demo.setOnClickListener(v -> {
            planet.active = !planet.active;
            demo.setText(planet.active
                ? "■  STOP ANIMATION"
                : "◉  VOICE ANIMATION");
        });

        navigation();
    }

    void showChat() {
        base();

        output = text(
            mode.equals("CODE")
            ? "MELIS CODE\n\nDescribe your coding idea."
            : "HELLO, I AM MELIS.\n\nHow can I help?",
            20);

        output.setGravity(Gravity.TOP | Gravity.START);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(output);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint(mode.equals("CODE")
            ? "Describe your code..."
            : "Message MELIS...");
        root.addView(input);

        Button send = button("SEND  ➤");
        root.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if(!message.isEmpty()) {
                output.append("\n\nYOU\n" + message
                    + "\n\nMELIS\n"
                    + "AI connection is not configured yet.");
                input.setText("");
                scroll.post(() ->
                    scroll.fullScroll(View.FOCUS_DOWN));
            }
        });

        navigation();
    }

    class Saturn extends View {

        Paint p = new Paint(3);
        Random random = new Random(7);
        float[] stars = new float[360];
        float phase = 0;
        boolean active = false;

        Saturn() {
            super(MainActivity.this);
            for(int i=0;i<stars.length;i++) {
                stars[i]=random.nextFloat();
            }
            setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        }

        void color(int c) {
            p.setColor(c);
            p.setStyle(Paint.Style.FILL);
            p.clearShadowLayer();
            p.setShader(null);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float w=getWidth(), h=getHeight();
            if(w==0 || h==0) return;

            phase += active ? 0.045f : 0.014f;

            for(int i=0;i<120;i++) {
                float x=stars[i*3]*w;
                float y=(stars[i*3+1]*h
                    + phase*(i%3+1)*12)%h;
                float r=0.6f+stars[i*3+2]*2;
                color(Color.argb(
                    90+(int)(70*Math.abs(
                        Math.sin(phase+i))),
                    175,160,255));
                c.drawCircle(x,y,r,p);
            }

            float x=w/2f;
            float y=h/2f;
            float radius=Math.min(w*0.19f,h*0.23f);

            float pulse=active
                ? 1f+0.12f*(float)Math.sin(phase*3)
                : 1f+0.025f*(float)Math.sin(phase);

            radius*=pulse;

            color(Color.rgb(125,68,230));
            p.setShadowLayer(radius*0.9f,0,0,
                Color.rgb(115,45,245));
            c.drawCircle(x,y,radius,p);

            p.clearShadowLayer();

            p.setShader(new RadialGradient(
                x-radius*0.35f,
                y-radius*0.4f,
                radius*1.6f,
                new int[]{
                    Color.rgb(224,192,255),
                    Color.rgb(132,83,242),
                    Color.rgb(54,34,132),
                    Color.rgb(16,14,55)
                },
                null,
                Shader.TileMode.CLAMP));

            c.drawCircle(x,y,radius,p);
            p.setShader(null);

            c.save();
            c.rotate(-18+(float)Math.sin(phase)*5,x,y);

            for(int i=0;i<7;i++) {
                float a=radius*(1.3f+i*0.13f);
                float b=radius*(0.38f+i*0.04f);

                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.5f+i*0.35f);
                p.setColor(Color.argb(
                    100+i*18,
                    145+i*12,
                    90+i*13,
                    255));

                p.setShadowLayer(7,0,0,
                    Color.rgb(120,75,255));

                c.drawOval(x-a,y-b,x+a,y+b,p);
            }

            p.clearShadowLayer();
            c.restore();

            p.setStyle(Paint.Style.FILL);

            float orbit=radius*1.8f;
            float sx=x+(float)Math.cos(phase)*orbit;
            float sy=y+(float)Math.sin(phase)
                *radius*0.55f;

            color(Color.rgb(135,220,255));
            p.setShadowLayer(15,0,0,Color.CYAN);
            c.drawCircle(sx,sy,5,p);
            p.clearShadowLayer();

            postInvalidateDelayed(33);
        }
    }
}
