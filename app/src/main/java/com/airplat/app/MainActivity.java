package com.airplat.app;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.airplat.app.database.DatabaseHelper;
import com.airplat.app.utilities.LocaleHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int NAVY=Color.rgb(24,43,76), BLUE=Color.rgb(66,105,177), BG=Color.rgb(245,247,251), TEXT=Color.rgb(35,47,66), MUTED=Color.rgb(112,124,143), GREEN=Color.rgb(34,150,112), RED=Color.rgb(205,83,83);
    private LinearLayout root, body, content;
    private String current="خانه";
    private SQLiteDatabase db;

    @Override protected void attachBaseContext(Context base){ super.attachBaseContext(LocaleHelper.wrap(base)); }
    @Override protected void onCreate(Bundle state){ super.onCreate(state); getWindow().setStatusBarColor(NAVY); getWindow().setNavigationBarColor(Color.WHITE); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR); db=DatabaseHelper.getInstance(this).getWritableDatabase(); show("خانه"); }

    private void show(String page){ current=page; root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(18),dp(18),dp(18),dp(26)); scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if("خانه".equals(page)) home(); else if("وظایف".equals(page)) tasks(); else if("یادداشت‌ها".equals(page)) notes(); else if("تقویم".equals(page)) calendar(); else if("مالی".equals(page)) finance(); else if("عادت‌ها".equals(page)) habits(); else settings();
        root.addView(nav(),new LinearLayout.LayoutParams(-1,dp(66))); setContentView(root);
    }

    private void home(){
        LinearLayout top=row(); TextView brand=txt("AIR PLAT",23,NAVY,true); top.addView(brand,new LinearLayout.LayoutParams(0,-2,1)); top.addView(pill("AP",BLUE,Color.WHITE),new LinearLayout.LayoutParams(dp(42),dp(42))); content.addView(top);
        addSpace(22); content.addView(txt("سلام، خوش آمدی 👋",23,TEXT,true)); content.addView(txt(new SimpleDateFormat("EEEE، d MMMM yyyy",new Locale("fa")).format(new Date()),13,MUTED,false));
        section("نمای کلی امروز","اطلاعات واقعی ذخیره‌شده در دستگاه");

LinearLayout stats = row();

stats.addView(
    stat("وظایف", String.valueOf(count("tasks")),
    "ثبت‌شده", Color.rgb(231,239,255)), weight()
);

stats.addView(gap(8));

stats.addView(
    stat("یادداشت‌ها", String.valueOf(count("notes")),
    "ذخیره‌شده", Color.rgb(240,235,255)), weight()
);

stats.addView(gap(8));

stats.addView(
    stat("رویدادها", String.valueOf(count("calendar_events")),
    "تقویم", Color.rgb(229,246,239)), weight()
);

content.addView(stats);
        section("دسترسی سریع","بخش موردنظرت را باز کن"); LinearLayout quick=row(); quick.addView(action("✓","وظایف",()->show("وظایف")),weight()); quick.addView(gap(8)); quick.addView(action("✎","یادداشت",()->show("یادداشت‌ها")),weight()); quick.addView(gap(8)); quick.addView(action("▦","تقویم",()->show("تقویم")),weight()); quick.addView(gap(8)); quick.addView(action("＋","مالی",()->show("مالی")),weight()); content.addView(quick);
        section("فضای هوشمند AIR","آماده توسعه برای اتصال امن به دستیار هوشمند"); LinearLayout ai=card(NAVY); ai.addView(txt("AIR INTELLIGENCE",11,Color.rgb(174,198,239),true)); addTo(ai,txt("فضای هوشمند ایر",20,Color.WHITE,true),0,8,0,0); addTo(ai,txt("در این نسخه اطلاعات و فعالیت‌ها به‌صورت محلی روی گوشی نگهداری می‌شوند. اتصال هوش مصنوعی هنوز فعال نیست.",12,Color.rgb(225,233,246),false),0,6,0,0); content.addView(ai);
        section("برنامه‌های اخیر","آخرین کارهای ثبت‌شده"); addRecentTasks();
    }
    private void tasks(){ header("وظایف","کارهایت را ثبت و پیگیری کن"); addButton("＋ افزودن وظیفه",()->inputDialog("وظیفه جدید","عنوان وظیفه",v->{ ContentValues c=new ContentValues(); c.put("title",v); c.put("created_at",System.currentTimeMillis()); db.insert("tasks",null,c); show("وظایف"); })); Cursor c=db.rawQuery("SELECT id,title,is_completed FROM tasks ORDER BY id DESC",null); boolean any=false; while(c.moveToNext()){ any=true; final long id=c.getLong(0); String title=c.getString(1); boolean done=c.getInt(2)==1; item(title,done?"انجام‌شده":"در انتظار",done?GREEN:BLUE,()->{ContentValues v=new ContentValues();v.put("is_completed",done?0:1);db.update("tasks",v,"id=?",new String[]{String.valueOf(id)});show("وظایف");},()->{db.delete("tasks","id=?",new String[]{String.valueOf(id)});show("وظایف");}); } c.close(); if(!any) empty("هنوز وظیفه‌ای ثبت نکرده‌ای."); }
    private void notes(){ header("یادداشت‌ها","یادداشت‌هایت را روی دستگاه نگه دار"); addButton("＋ یادداشت جدید",()->{ LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);EditText title=new EditText(this);title.setHint("عنوان یادداشت");EditText bodyInput=new EditText(this);bodyInput.setHint("متن یادداشت");bodyInput.setMinLines(3);box.addView(title);box.addView(bodyInput);new AlertDialog.Builder(this).setTitle("یادداشت جدید").setView(box).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{ContentValues v=new ContentValues();v.put("title",title.getText().toString().trim());v.put("content",bodyInput.getText().toString().trim());v.put("created_at",System.currentTimeMillis());v.put("updated_at",System.currentTimeMillis());db.insert("notes",null,v);show("یادداشت‌ها");}).show();}); Cursor c=db.rawQuery("SELECT id,title,content FROM notes ORDER BY id DESC",null);boolean any=false;while(c.moveToNext()){any=true;long id=c.getLong(0);String title=c.getString(1);String body=c.getString(2);item((title==null||title.isEmpty())?"بدون عنوان":title,(body==null?"":body),BLUE,()->new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("بستن",null).show(),()->{db.delete("notes","id=?",new String[]{String.valueOf(id)});show("یادداشت‌ها");});}c.close();if(!any)empty("هنوز یادداشتی نداری."); }
    private void calendar(){header("تقویم","رویدادهای شخصی");addButton("＋ افزودن رویداد",()->inputDialog("رویداد جدید","عنوان رویداد",v->{ContentValues x=new ContentValues();x.put("title",v);x.put("start_time",System.currentTimeMillis());x.put("created_at",System.currentTimeMillis());db.insert("calendar_events",null,x);show("تقویم");}));Cursor c=db.rawQuery("SELECT id,title,start_time FROM calendar_events ORDER BY start_time DESC",null);boolean any=false;while(c.moveToNext()){any=true;long id=c.getLong(0);String title=c.getString(1);String date=new SimpleDateFormat("yyyy/MM/dd",Locale.getDefault()).format(new Date(c.getLong(2)));item(title,date,BLUE,()->{},()->{db.delete("calendar_events","id=?",new String[]{String.valueOf(id)});show("تقویم");});}c.close();if(!any)empty("رویدادی ثبت نشده است.");}
    private void finance(){header("مدیریت مالی","ثبت ساده درآمد و هزینه");double income=sum("income"),expense=sum("expense");LinearLayout r=row();r.addView(stat("درآمد",String.format(Locale.US,"%,.0f",income),"واحد پولی دلخواه",Color.rgb(229,246,239)),weight());r.addView(gap(8));r.addView(stat("هزینه",String.format(Locale.US,"%,.0f",expense),"واحد پولی دلخواه",Color.rgb(255,237,237)),weight());content.addView(r);addSpace(12);content.addView(stat("مانده",String.format(Locale.US,"%,.0f",income-expense),"درآمد منهای هزینه",Color.rgb(231,239,255)));addSpace(12);addButton("＋ ثبت درآمد",()->amountDialog("income"));addButton("－ ثبت هزینه",()->amountDialog("expense"));Cursor c=db.rawQuery("SELECT id,amount,type,note FROM transactions ORDER BY transaction_date DESC",null);boolean any=false;while(c.moveToNext()){any=true;long id=c.getLong(0);double amount=c.getDouble(1);String type=c.getString(2),note=c.getString(3);item(("income".equals(type)?"＋ ":"－ ")+String.format(Locale.US,"%,.0f",amount),note==null?"":note,"income".equals(type)?GREEN:RED,()->{},()->{db.delete("transactions","id=?",new String[]{String.valueOf(id)});show("مالی");});}c.close();if(!any)empty("تراکنشی ثبت نشده است.");}
    private void amountDialog(String type){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);EditText amount=new EditText(this);amount.setHint("مبلغ");amount.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);EditText note=new EditText(this);note.setHint("توضیح (اختیاری)");box.addView(amount);box.addView(note);new AlertDialog.Builder(this).setTitle("ثبت "+("income".equals(type)?"درآمد":"هزینه")).setView(box).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{try{double a=Double.parseDouble(amount.getText().toString());ContentValues v=new ContentValues();v.put("amount",a);v.put("type",type);v.put("note",note.getText().toString());v.put("transaction_date",System.currentTimeMillis());db.insert("transactions",null,v);show("مالی");}catch(Exception e){Toast.makeText(this,"مبلغ معتبر وارد کن.",Toast.LENGTH_SHORT).show();}}).show();}
    private void habits(){header("عادت‌ها","عادت‌های موردنظرت را فهرست کن");addButton("＋ افزودن عادت",()->inputDialog("عادت جدید","مثلاً مطالعه روزانه",v->{ContentValues x=new ContentValues();x.put("name",v);x.put("created_at",System.currentTimeMillis());db.insert("habits",null,x);show("عادت‌ها");}));Cursor c=db.rawQuery("SELECT id,name FROM habits ORDER BY id DESC",null);boolean any=false;while(c.moveToNext()){any=true;long id=c.getLong(0);String name=c.getString(1);item(name,"برای پیگیری روزانه",GREEN,()->Toast.makeText(this,"برای ثبت پیشرفت روزانه در نسخه بعدی توسعه می‌یابد.",Toast.LENGTH_SHORT).show(),()->{db.delete("habits","id=?",new String[]{String.valueOf(id)});show("عادت‌ها");});}c.close();if(!any)empty("هنوز عادتی اضافه نکرده‌ای.");}
    private void settings(){header("تنظیمات","تنظیمات برنامه");item("زبان برنامه","فارسی و انگلیسی از زیرساخت فعلی پشتیبانی می‌شوند.",BLUE,()->Toast.makeText(this,"تنظیم زبان از نسخه بعد تکمیل می‌شود.",Toast.LENGTH_SHORT).show(),null);item("حریم خصوصی","اطلاعات این نسخه در پایگاه داده محلی دستگاه ذخیره می‌شوند.",GREEN,()->{},null);item("درباره Air Plat","نسخه 1.0.0 · Phase 1",NAVY,()->{},null);}

    private void addRecentTasks(){Cursor c=db.rawQuery("SELECT title,is_completed FROM tasks ORDER BY id DESC LIMIT 4",null);int n=0;while(c.moveToNext()){n++;item(c.getString(0),c.getInt(1)==1?"انجام‌شده":"در انتظار",c.getInt(1)==1?GREEN:BLUE,()->show("وظایف"),()->show("وظایف"));}c.close();if(n==0)empty("هنوز کاری ثبت نشده؛ از بخش وظایف شروع کن.");}
    private void header(String title,String subtitle){content.addView(txt("AIR PLAT",12,BLUE,true));addSpace(12);content.addView(txt(title,25,TEXT,true));content.addView(txt(subtitle,13,MUTED,false));}
    private void section(String title,String sub){addSpace(22);content.addView(txt(title,17,TEXT,true));content.addView(txt(sub,11,MUTED,false));addSpace(10);}
    private void item(String title,String sub,int accent,Runnable click,Runnable delete){LinearLayout card=card(Color.WHITE);LinearLayout line=row();LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);labels.addView(txt(title,14,TEXT,true));TextView s=txt(sub,11,MUTED,false);addTo(labels,s,0,4,0,0);line.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView mark=pill("●",accent,Color.WHITE);line.addView(mark,new LinearLayout.LayoutParams(dp(30),dp(30)));card.addView(line);if(click!=null)card.setOnClickListener(v->click.run());if(delete!=null){TextView del=txt("حذف",11,RED,true);del.setGravity(Gravity.RIGHT);addTo(card,del,0,8,0,0);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("این مورد حذف شود؟").setNegativeButton("خیر",null).setPositiveButton("حذف",(d,w)->delete.run()).show());}addTo(content,card,0,0,0,9);}
    private void addButton(String label,Runnable action){TextView b=txt(label,14,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setBackground(round(BLUE,14));b.setPadding(dp(12),dp(13),dp(12),dp(13));addTo(content,b,0,18,0,12);b.setOnClickListener(v->action.run());}
    private void inputDialog(String title,String hint,java.util.function.Consumer<String> save){EditText e=new EditText(this);e.setHint(hint);new AlertDialog.Builder(this).setTitle(title).setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{String v=e.getText().toString().trim();if(!v.isEmpty())save.accept(v);}).show();}
    private void empty(String s){LinearLayout c=card(Color.WHITE);TextView t=txt(s,13,MUTED,false);t.setGravity(Gravity.CENTER);c.addView(t);addTo(content,c,0,8,0,8);}
    private View stat(String title,String value,String caption,int color){LinearLayout c=card(color);c.addView(txt(title,11,MUTED,true));addTo(c,txt(value,21,NAVY,true),0,6,0,2);c.addView(txt(caption,10,MUTED,false));return c;}
    private View action(String symbol,String label,Runnable r){LinearLayout c=card(Color.WHITE);c.setGravity(Gravity.CENTER);c.addView(txt(symbol,23,BLUE,true));c.addView(txt(label,11,TEXT,true));c.setOnClickListener(v->r.run());return c;}
    private LinearLayout nav(){LinearLayout bar=new LinearLayout(this);bar.setBackgroundColor(Color.WHITE);bar.setGravity(Gravity.CENTER);String[] names={"خانه","وظایف","یادداشت‌ها","تقویم","بیشتر"};for(String name:names){TextView t=txt((name.equals(current)?"●\n":"○\n")+name,10,name.equals(current)?BLUE:MUTED,name.equals(current));t.setGravity(Gravity.CENTER);t.setOnClickListener(v->{if("بیشتر".equals(name))new AlertDialog.Builder(this).setTitle("بخش‌ها").setItems(new String[]{"مالی","عادت‌ها","تنظیمات"},(d,w)->show(new String[]{"مالی","عادت‌ها","تنظیمات"}[w])).show();else show(name);});bar.addView(t,new LinearLayout.LayoutParams(0,-1,1));}return bar;}
    private LinearLayout card(int color){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(round(color,16));return c;}
    private LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);return r;}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
    private TextView pill(String s,int bg,int fg){TextView t=txt(s,15,fg,true);t.setGravity(Gravity.CENTER);t.setBackground(round(bg,40));return t;}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout.LayoutParams weight(){return new LinearLayout.LayoutParams(0,dp(105),1);} private View gap(int w){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(w),1));return v;}
    private void addSpace(int h){View v=new View(this);content.addView(v,new LinearLayout.LayoutParams(1,dp(h)));} private void addTo(LinearLayout p,View v,int l,int t,int r,int b){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(l),dp(t),dp(r),dp(b));p.addView(v,lp);} private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private int count(String table){Cursor c=db.rawQuery("SELECT COUNT(*) FROM "+table,null);int n=c.moveToFirst()?c.getInt(0):0;c.close();return n;} private double sum(String type){Cursor c=db.rawQuery("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type=?",new String[]{type});double n=c.moveToFirst()?c.getDouble(0):0;c.close();return n;}
}
