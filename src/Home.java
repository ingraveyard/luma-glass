package tv.luma.glass;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Home extends Activity {
    float unit;
    LinearLayout list;
    TextView all, stars, settings, hero;
    ScrollView scroll;
    SharedPreferences prefs;
    FrameLayout mascot;
    static final String SHOW_MASCOT = "show_luma_portrait";

    void showMascot(boolean visible){
        mascot.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
    boolean onlyStars, home;
    String last;
    int dp(int n){return Math.round(unit*n);}
    LinearLayout row(boolean vertical){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?1:0);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    TextView label(String s,int size){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(0,dp(size));
        t.setTextColor(Color.WHITE);
        t.setSingleLine();
        t.setGravity(Gravity.CENTER);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return t;
    }
    void glass(View t,boolean active){
        boolean focus=t.hasFocus();
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            focus?new int[]{0xa98d73ff,0x803277a9}:active?new int[]{0x776f51d4,0x594c498f}:new int[]{0x38ffffff,0x158d9ae7});
        d.setCornerRadius(dp(19));
        d.setStroke(Math.max(1,dp(focus?3:1)),focus?0xffffffff:0x48d5ddff);
        t.setBackground(d);
        t.setDefaultFocusHighlightEnabled(false);
        float scale=focus?1.045f:1;
        t.animate().scaleX(scale).scaleY(scale).setDuration(105).start();
    }
    void wire(View t){
        t.setFocusable(true);
        t.setOnFocusChangeListener((v,f)->{
            glass(v,v==(onlyStars?stars:all));
            if(f){
                last=(String)v.getTag();
                hero.setText(last==null? (v==settings?"Настройки":v==stars?"Избранное":"Приложения"):v.getContentDescription());
            }
        });
        glass(t,false);
    }
    TextView tab(LinearLayout bar,String title,int width,Runnable action){
        TextView t=label(title,16);
        wire(t);
        t.setOnClickListener(v->action.run());
        t.setOnKeyListener((v,k,e)->{
            if(k!=KeyEvent.KEYCODE_DPAD_DOWN||list.getChildCount()==0||!(list.getChildAt(0) instanceof LinearLayout))return false;
            if(e.getAction()==KeyEvent.ACTION_DOWN)((LinearLayout)list.getChildAt(0)).getChildAt(0).requestFocus();
            return true;
        });
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(width),dp(40));
        p.rightMargin=dp(14);
        bar.addView(t,p);
        return t;
    }
    void open(String action){
        try{startActivity(new Intent(action));}
        catch(RuntimeException e){note("Этот раздел недоступен на устройстве");}
    }
    void note(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}

    void links(){
        android.widget.LinearLayout box=new android.widget.LinearLayout(this);
        box.setOrientation(1);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackgroundColor(0xff211638);
        int pad=getResources().getDisplayMetrics().heightPixels/50;
        box.setPadding(pad,pad,pad,pad);
        android.widget.ImageView qr=new android.widget.ImageView(this);
        qr.setImageResource(getResources().getIdentifier("profile","drawable",getPackageName()));
        qr.setContentDescription("TikTok @luma.by.ingraveyard");
        int size=getResources().getDisplayMetrics().heightPixels*28/100;
        box.addView(qr,size,size);
        android.widget.TextView caption=new android.widget.TextView(this);
        caption.setText("TikTok · @luma.by.ingraveyard");
        caption.setTextColor(Color.WHITE);
        caption.setGravity(Gravity.CENTER);
        caption.setTextSize(18);
        caption.setPadding(0,pad/2,0,pad/2);
        box.addView(caption,-1,-2);
        AlertDialog dialog=new AlertDialog.Builder(this).setView(box).create();
        for(String url:new String[]{"https://github.com/ingraveyard","https://boosty.to/ingraveyard"}){
            android.widget.Button button=new android.widget.Button(this);
            button.setText(url.substring(8));
            button.setAllCaps(false);
            button.setTextSize(18);
            button.setTextColor(Color.WHITE);
            button.setBackgroundTintList(new android.content.res.ColorStateList(
                new int[][]{{android.R.attr.state_focused},{}},new int[]{0xff7840d4,0xff473567}));
            button.setOnClickListener(v->{
                try {startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}
                catch(RuntimeException ex){android.widget.Toast.makeText(this,"Нет браузера · "+url,1).show();}
            });
            box.addView(button,-1,-2);
        }
        dialog.show();
        box.getChildAt(2).requestFocus();
    }
    void options(){
        boolean shown=mascot.getVisibility()==View.VISIBLE;
        new AlertDialog.Builder(this).setTitle("Настройки Luma Glass")
          .setItems(new String[]{"Настройки устройства","Главный экран Android","Как изменить избранное",
                shown?"Скрыть маскота Luma":"Показать маскота Luma","Ссылки Luma"},(d,i)->{
              if(i==4){links();return;}
              if(i==3){
                  prefs.edit().putBoolean(SHOW_MASCOT,!shown).apply();
                  showMascot(!shown);
                  return;
              }
              if(i==2)note("Удерживайте OK на плитке приложения");
              else open(i==0?Settings.ACTION_SETTINGS:Settings.ACTION_HOME_SETTINGS);
          }).show();
    }
    public void onCreate(Bundle b){
        super.onCreate(b);
        home=getIntent().hasCategory(Intent.CATEGORY_HOME);
        prefs=getSharedPreferences("stars",0);
        measureScreen();
        LinearLayout root=row(true);
        root.setGravity(Gravity.TOP);
        root.setPadding(dp(46),dp(26),dp(46),dp(20));
        root.setBackground(new Drawable(){
            Paint p=new Paint(Paint.DITHER_FLAG);
            final Path ribbon=new Path();
            Shader sky, silk, mist;
            protected void onBoundsChange(Rect rect){
                int w=rect.width(),h=rect.height();
                if(w==0||h==0)return;
                sky=new LinearGradient(0,0,w,h,new int[]{0xff110d28,0xff211445,0xff0c102b},null,Shader.TileMode.CLAMP);
                mist=new RadialGradient(.72f*w,.32f*h,.53f*w,0xff623bb1,0x00613cb4,Shader.TileMode.CLAMP);
                silk=new LinearGradient(0,0,w,0,new int[]{0x1856439b,0x544481ef,0x8ab187ff,0x2d876aff},null,Shader.TileMode.CLAMP);
                ribbon.reset();
                ribbon.moveTo(0,h*.28f);
                ribbon.cubicTo(.42f*w,.92f*h,.68f*w,.04f*h,w,.24f*h);
                ribbon.lineTo(w,h*.53f);
                ribbon.cubicTo(w*.64f,-.18f*h,w*.43f,1.04f*h,0,h*.33f);
                ribbon.close();
                p.setAntiAlias(true);
            }
            public void draw(Canvas c){
                p.setShader(sky); c.drawPaint(p);
                p.setShader(mist); c.drawPaint(p);
                p.setShader(silk); c.drawPath(ribbon,p);
            }
            public int getOpacity(){return PixelFormat.OPAQUE;}
            public void setAlpha(int a){}
            public void setColorFilter(ColorFilter f){}
        });
        LinearLayout head=row(false);
        TextClock clock=new TextClock(this);
        clock.setFormat12Hour("HH:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextSize(0,dp(46));
        clock.setTypeface(Typeface.create("sans-serif-light",0));
        clock.setTextColor(Color.WHITE);
        head.addView(clock);
        TextView date=new TextView(this){
            final Runnable tick=new Runnable(){
                public void run(){
                    long now=System.currentTimeMillis();
                    setText(new java.text.SimpleDateFormat("EEEE\nd MMMM",new Locale("ru")).format(new Date(now)));
                    postDelayed(this,60100-now%60000);
                }
            };
            protected void onAttachedToWindow(){super.onAttachedToWindow();tick.run();}
            protected void onDetachedFromWindow(){removeCallbacks(tick);super.onDetachedFromWindow();}
        };
        date.setTextColor(0xffddd5f8);
        date.setTextSize(0,dp(14));
        date.setPadding(dp(18),0,0,0);
        head.addView(date,new LinearLayout.LayoutParams(0,-2,1));
        all=tab(head,"Приложения",145,()->{onlyStars=false;refresh(true);});
        stars=tab(head,"★  Избранное",150,()->{onlyStars=true;refresh(true);});
        settings=tab(head,"⚙",48,this::options);
        settings.setContentDescription("Настройки");
        settings.setTextSize(0,dp(23));
        root.addView(head,-1,dp(65));

        LinearLayout header=row(false);
        LinearLayout heading=row(true);
        header.addView(heading,new LinearLayout.LayoutParams(0,dp(120),1));
        TextView brand=label("L U M A    /    G L A S S",12);
        brand.setTextColor(0xffcbbafa);
        brand.setGravity(Gravity.BOTTOM|Gravity.START);
        brand.setPadding(dp(9),0,0,0);
        heading.addView(brand,-1,dp(58));
        hero=label("Приложения",37);
        hero.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        hero.setPadding(dp(7),0,0,0);
        hero.setTypeface(Typeface.create("sans-serif-light",0));
        heading.addView(hero,-1,dp(62));

        // Keep the portrait outside the focus order and the scrolling app grid.
        mascot=new FrameLayout(this);
        mascot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        GradientDrawable frame=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x65c9b3ff,0x55262c70});
        frame.setCornerRadius(dp(25));
        frame.setStroke(Math.max(1,dp(1)),0x99eee5ff);
        mascot.setBackground(frame);
        ImageView portrait=new ImageView(this);
        portrait.setImageResource(R.drawable.luma_portrait);
        portrait.setScaleType(ImageView.ScaleType.FIT_CENTER);
        portrait.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline outline){
                outline.setRoundRect(0,0,v.getWidth(),v.getHeight(),dp(21));
            }
        });
        portrait.setClipToOutline(true);
        mascot.addView(portrait,new FrameLayout.LayoutParams(dp(72),dp(72),Gravity.CENTER));
        LinearLayout.LayoutParams badge=new LinearLayout.LayoutParams(dp(80),dp(80));
        badge.setMargins(dp(16),dp(10),dp(14),0);
        header.addView(mascot,badge);
        showMascot(prefs.getBoolean(SHOW_MASCOT,true));
        root.addView(header,-1,dp(120));
        scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFocusable(false);
        list=row(true);
        list.setGravity(Gravity.TOP);
        scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView hint=label("OK   Открыть          ·          Долгое OK   Избранное          ·          Назад   Меню",14);
        hint.setTextColor(0xffd0dbf5);
        root.addView(hint,-1,dp(32));
        setContentView(root);
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
    }
    void measureScreen(){
        android.util.DisplayMetrics m=getResources().getDisplayMetrics();
        unit=Math.min(Math.max(m.widthPixels,m.heightPixels)/960f,Math.min(m.widthPixels,m.heightPixels)/540f);
    }
    protected void onNewIntent(Intent i){
        super.onNewIntent(i);
        setIntent(i);
        home=i.hasCategory(Intent.CATEGORY_HOME);
        onlyStars=false;
        last=null;
        refresh(true);
    }
    protected void onResume(){
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(5894);
        refresh(getCurrentFocus()==null||last!=null||list.getChildCount()==0);
    }
    public void onBackPressed(){back();}
    void back(){
        if(last!=null)(onlyStars?stars:all).requestFocus();
        else if(onlyStars){onlyStars=false;all.requestFocus();refresh(false);}
        else if(!home)finish();
        else all.requestFocus();
    }
    void refresh(boolean select){
        String wanted=last;
        list.removeAllViews();
        if(wanted==null)scroll.scrollTo(0,0);
        glass(all,!onlyStars);
        glass(stars,onlyStars);
        PackageManager pm=getPackageManager();
        List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(
            new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER),0));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        LinearLayout line=null;
        View first=null,match=null;
        int n=0;
        for(ResolveInfo r:apps){
            ActivityInfo a=r.activityInfo;
            if(!a.exported||getPackageName().equals(a.packageName))continue;
            ComponentName cn=new ComponentName(a.packageName,a.name);
            String key=cn.flattenToString();
            boolean star=prefs.getBoolean(key,false);
            if(onlyStars&&!star)continue;
            if(n++%5==0){
                line=row(false);
                list.addView(line,-1,dp(133));
            }
            LinearLayout tile=row(true);
            tile.setGravity(Gravity.CENTER);
            tile.setTag(key);
            ImageView icon=new ImageView(this);
            icon.setImageDrawable(r.loadIcon(pm));
            tile.addView(icon,dp(58),dp(58));
            String name=r.loadLabel(pm).toString();
            tile.setContentDescription(name);
            TextView title=label((star?"★  ":"")+name,16);
            title.setPadding(dp(6),dp(6),dp(6),0);
            tile.addView(title,-1,dp(34));
            wire(tile);
            if(n<=5)tile.setOnKeyListener((v,k,e)->{
                if(k!=KeyEvent.KEYCODE_DPAD_UP)return false;
                if(e.getAction()==KeyEvent.ACTION_DOWN)(onlyStars?stars:all).requestFocus();
                return true;
            });
            tile.setOnClickListener(v->{
                try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER).setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));}
                catch(RuntimeException e){note("Не удалось открыть приложение");refresh(true);}
            });
            tile.setOnLongClickListener(v->{
                prefs.edit().putBoolean(key,!star).apply();
                note(star?"Удалено из избранного":"Добавлено в избранное");
                list.post(()->refresh(true));
                return true;
            });
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(155),dp(114));
            p.leftMargin=p.rightMargin=dp(8);
            line.addView(tile,p);
            if(first==null)first=tile;
            if(key.equals(wanted))match=tile;
        }
        if(first==null){
            list.addView(label(onlyStars?"Удерживайте OK на приложении, чтобы добавить его сюда":"ТВ-приложений пока нет",21),-1,dp(160));
            first=onlyStars?stars:all;
        }
        if(select){
            View target=match==null?first:match;
            target.requestFocus();
            if(!target.hasFocus())target.requestFocusFromTouch();
            if(target==stars||target==all)hero.setText(onlyStars?"Избранное":"Приложения");
            else hero.setText(target.getContentDescription());
        }
    }
}
