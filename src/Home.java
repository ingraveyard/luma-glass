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
    TextView all, stars, settings;
    SharedPreferences prefs;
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
            focus?new int[]{0xfffaffff,0xffc3e3ff}:active?new int[]{0x7069cbff,0x505c60fa}:new int[]{0x40ffffff,0x14c3d3ff});
        d.setCornerRadius(dp(19));
        d.setStroke(Math.max(1,dp(focus?3:1)),focus?0xffffffff:0x50ffffff);
        t.setBackground(d);
        if(t instanceof TextView)((TextView)t).setTextColor(focus?0xff111633:Color.WHITE);
        else ((TextView)((LinearLayout)t).getChildAt(1)).setTextColor(focus?0xff111633:Color.WHITE);
        float scale=focus?1.045f:1;
        t.animate().scaleX(scale).scaleY(scale).setDuration(105).start();
    }
    void wire(View t){
        t.setFocusable(true);
        t.setOnFocusChangeListener((v,f)->{
            glass(v,v==(onlyStars?stars:all));
            if(f)last=(String)v.getTag();
        });
        glass(t,false);
    }
    TextView tab(LinearLayout bar,String title,int width,Runnable action){
        TextView t=label(title,16);
        wire(t);
        t.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(width),dp(44));
        p.rightMargin=dp(14);
        bar.addView(t,p);
        return t;
    }
    void open(String action){
        try{startActivity(new Intent(action));}
        catch(RuntimeException e){note("Этот раздел недоступен на устройстве");}
    }
    void note(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void options(){
        new AlertDialog.Builder(this).setTitle("Настройки Luma Glass")
          .setItems(new String[]{"Настройки устройства","Главный экран Android","Как изменить избранное"},(d,i)->{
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
        root.setPadding(dp(48),dp(25),dp(48),dp(18));
        root.setBackground(new Drawable(){
            Paint p=new Paint(Paint.DITHER_FLAG);
            public void draw(Canvas c){
                int w=getBounds().width(),h=getBounds().height();
                c.drawColor(0xff080c21);
                glow(c,.20f*w,.40f*h,.56f*w,0xff562e97);
                glow(c,.86f*w,.78f*h,.55f*w,0xff184b95);
                glow(c,.68f*w,1.25f*h,.47f*w,0xff227baa);
            }
            void glow(Canvas c,float x,float y,float r,int color){
                p.setShader(new RadialGradient(x,y,r,color,color&0xffffff,Shader.TileMode.CLAMP));
                c.drawCircle(x,y,r,p);
            }
            public int getOpacity(){return PixelFormat.OPAQUE;}
            public void setAlpha(int a){}
            public void setColorFilter(ColorFilter f){}
        });
        LinearLayout head=row(false);
        ImageView mark=new ImageView(this);
        mark.setImageResource(R.drawable.mark);
        mark.setClipToOutline(true);
        mark.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){o.setOval(0,0,v.getWidth(),v.getHeight());}
        });
        head.addView(mark,dp(46),dp(46));
        TextView name=label("  Luma Glass",26);
        name.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        head.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextClock clock=new TextClock(this);
        clock.setTextSize(0,dp(30));
        clock.setTextColor(Color.WHITE);
        head.addView(clock);
        root.addView(head,-1,dp(60));
        LinearLayout bar=row(false);
        all=tab(bar,"Приложения",158,()->{onlyStars=false;refresh(true);});
        stars=tab(bar,"★   Избранное",170,()->{onlyStars=true;refresh(true);});
        bar.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
        settings=tab(bar,"⚙   Настройки",162,this::options);
        root.addView(bar,-1,dp(82));
        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        list=row(true);
        list.setGravity(Gravity.TOP);
        scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView hint=label("Стрелки   Перемещение       •       OK   Открыть       •       Удерживать OK   ★       •       Назад   К меню",14);
        hint.setTextColor(0xffd0dbf5);
        root.addView(hint,-1,dp(39));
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
        refresh(getCurrentFocus()==null||last!=null);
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
                list.addView(line,-1,dp(149));
            }
            LinearLayout tile=row(true);
            tile.setGravity(Gravity.CENTER);
            tile.setTag(key);
            ImageView icon=new ImageView(this);
            icon.setImageDrawable(r.loadIcon(pm));
            tile.addView(icon,dp(68),dp(68));
            TextView title=label((star?"★  ":"")+r.loadLabel(pm),16);
            title.setPadding(dp(6),dp(6),dp(6),0);
            tile.addView(title,-1,dp(34));
            wire(tile);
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
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(155),dp(130));
            p.leftMargin=p.rightMargin=dp(8);
            line.addView(tile,p);
            if(first==null)first=tile;
            if(key.equals(wanted))match=tile;
        }
        if(first==null){
            list.addView(label(onlyStars?"Удерживайте OK на приложении, чтобы добавить его сюда":"ТВ-приложений пока нет",21),-1,dp(160));
            first=onlyStars?stars:all;
        }
        if(select)(match==null?first:match).requestFocus();
    }
}
