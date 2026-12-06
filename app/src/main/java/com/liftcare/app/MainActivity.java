package com.liftcare.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.TextPaint;
import android.text.TextDirectionHeuristics;
import android.text.StaticLayout;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
 DB db; LinearLayout body; int navy=Color.rgb(7,28,58),blue=Color.rgb(16,91,178),teal=Color.rgb(0,151,167),bg=Color.rgb(241,246,252),ink=Color.rgb(27,43,65),muted=Color.rgb(104,121,145),red=Color.rgb(190,54,67),gold=Color.rgb(202,160,75);
 static class S {String table,title;String[] cols,labels;S(String t,String h,String[] c,String[] l){table=t;title=h;cols=c;labels=l;}}
 S[] ss;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable shape(int color,int rad){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(rad));d.setStroke(dp(1),0xffe5edf6);return d;} GradientDrawable grad(int a,int z,int rad){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{a,z});d.setCornerRadius(dp(rad));return d;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);db=new DB(this); db.getWritableDatabase(); ReminderReceiver.createChannel(this); AlarmScheduler.scheduleAll(this); if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},701);
 ss=new S[]{
 new S("customers","مشتریان و ساختمان‌ها",new String[]{"name","phone","address","manager","notes"},new String[]{"نام ساختمان/مشتری *","تلفن","نشانی","مدیر ساختمان","توضیحات"}),
 new S("contracts","قراردادها",new String[]{"code","customer","elevator","start_date","end_date","amount","status","notes"},new String[]{"کد قرارداد *","مشتری","آسانسور","تاریخ شروع","تاریخ پایان","مبلغ تومان","وضعیت","توضیحات"}),
 new S("technicians","تکنسین‌ها",new String[]{"name","phone","specialty","active","notes"},new String[]{"نام تکنسین *","تلفن","تخصص","وضعیت","توضیحات"}),
 new S("parts","انبار قطعات",new String[]{"name","sku","qty","unit","cost","notes"},new String[]{"نام قطعه *","کد قطعه","موجودی","واحد","قیمت واحد","توضیحات"}),
 new S("finance","درآمد و هزینه",new String[]{"kind","title","amount","date","related","notes"},new String[]{"نوع درآمد/هزینه *","عنوان","مبلغ تومان","تاریخ","مرتبط با","توضیحات"}),
 new S("faults","خرابی و تعمیرات",new String[]{"elevator","problem","date","action","cost","status","technician"},new String[]{"کد آسانسور *","شرح خرابی","تاریخ","اقدام انجام‌شده","هزینه","وضعیت باز/بسته","تکنسین"}),
 new S("services","سرویس و بازدید",new String[]{"elevator","date","period","checklist","notes","technician","status"},new String[]{"کد آسانسور *","تاریخ سرویس/سررسید","دوره","چک‌لیست","یادداشت","تکنسین","وضعیت"}),
 new S("invoices","فاکتورها",new String[]{"invoice_no","customer","phone","address","date","items","subtotal","discount","tax","total","status","notes"},new String[]{"شماره فاکتور *","مشتری","تلفن","نشانی","تاریخ","شرح اقلام و تعداد","جمع جزء","تخفیف","مالیات","مبلغ نهایی","وضعیت","توضیحات"})
 };home();}
 TextView t(String s,int z,boolean bold,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(z);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);v.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);v.setPadding(dp(12),dp(9),dp(12),dp(9));return v;}
 Button b(String s,Runnable r){Button x=new Button(this);x.setText(s);x.setAllCaps(false);x.setTextColor(Color.WHITE);x.setTextSize(14);x.setTypeface(Typeface.DEFAULT,Typeface.BOLD);x.setBackground(grad(blue,teal,15));x.setMinHeight(dp(50));x.setElevation(dp(3));x.setOnClickListener(v->r.run());return x;}
 void page(String title){
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);root.setBackgroundColor(bg);
 LinearLayout head=new LinearLayout(this);head.setOrientation(1);head.setPadding(dp(10),dp(7),dp(10),dp(9));head.setBackground(grad(0xff061d50,0xff086bd0,0));
 LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);brand.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
 TextView menu=t("☰",22,true,Color.WHITE);menu.setGravity(Gravity.CENTER);menu.setOnClickListener(v->settings());brand.addView(menu,new LinearLayout.LayoutParams(dp(42),dp(40)));
 LinearLayout names=new LinearLayout(this);names.setOrientation(1);names.setGravity(Gravity.CENTER);TextView logo=t("LiftCare",25,true,Color.WHITE);logo.setGravity(Gravity.CENTER);names.addView(logo);TextView sub=t("Smart Elevator Management",9,false,0xffd9efff);sub.setGravity(Gravity.CENTER);names.addView(sub);brand.addView(names,new LinearLayout.LayoutParams(0,-2,1));
 TextView bell=t("♧",22,true,Color.WHITE);bell.setGravity(Gravity.CENTER);bell.setOnClickListener(v->notifications());brand.addView(bell,new LinearLayout.LayoutParams(dp(42),dp(40)));head.addView(brand);
 TextView heading=t(title,14,true,Color.WHITE);heading.setGravity(Gravity.CENTER);heading.setPadding(0,dp(5),0,0);head.addView(heading);root.addView(head);
 ScrollView sc=new ScrollView(this);sc.setFillViewport(true);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(10),dp(10),dp(10),dp(15));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout nav=new LinearLayout(this);nav.setPadding(dp(4),dp(4),dp(4),dp(4));nav.setElevation(dp(9));nav.setBackgroundColor(Color.WHITE);
 nav.addView(nav("⌂\nخانه",()->home()),new LinearLayout.LayoutParams(0,dp(54),1));nav.addView(nav("▤\nگزارش‌ها",()->reports()),new LinearLayout.LayoutParams(0,dp(54),1));nav.addView(nav("⚙\nتنظیمات",()->settings()),new LinearLayout.LayoutParams(0,dp(54),1));nav.addView(nav("☰\nبیشتر",()->more()),new LinearLayout.LayoutParams(0,dp(54),1));root.addView(nav);setContentView(root);
 }
 View nav(String s,Runnable r){TextView v=t(s,11,true,navy);v.setGravity(Gravity.CENTER);v.setLineSpacing(0,0.9f);v.setOnClickListener(w->r.run());return v;}
 void gap(){View v=new View(this);body.addView(v,new LinearLayout.LayoutParams(1,dp(8)));}
 void tile(LinearLayout row,String name,int n){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(2));c.addView(t(name,12,true,muted));c.addView(t(String.valueOf(n),28,true,navy));View line=new View(this);line.setBackground(grad(teal,blue,5));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(46),dp(4));lp.topMargin=dp(5);c.addView(line,lp);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(4),dp(5),dp(4),dp(5));row.addView(c,p);}
 void menu(String s,Runnable r){LinearLayout c=new LinearLayout(this);c.setGravity(Gravity.CENTER_VERTICAL);c.setPadding(dp(14),dp(7),dp(12),dp(7));c.setBackground(shape(Color.WHITE,17));c.setElevation(dp(1));TextView v=t(s,14,true,ink);c.addView(v,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=t("‹",25,true,blue);arrow.setGravity(Gravity.CENTER);arrow.setBackground(shape(0xffedf5ff,30));c.addView(arrow,new LinearLayout.LayoutParams(dp(38),dp(42)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(5));body.addView(c,p);c.setOnClickListener(w->r.run());}

 void dashboardTile(String icon,String title,String sub,Runnable action){
  LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setGravity(Gravity.CENTER);c.setPadding(dp(9),dp(10),dp(9),dp(10));c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(3));
  TextView ic=t(icon,27,true,blue);ic.setGravity(Gravity.CENTER);ic.setPadding(0,0,0,dp(3));c.addView(ic);
  TextView h=t(title,13,true,navy);h.setGravity(Gravity.CENTER);c.addView(h);
  TextView d=t(sub,10,false,muted);d.setGravity(Gravity.CENTER);c.addView(d);
  c.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(112),1);p.setMargins(dp(4),dp(4),dp(4),dp(4));body.addView(c,p);
 }
 void dashboardRow(String i1,String h1,String s1,Runnable a1,String i2,String h2,String s2,Runnable a2){
  LinearLayout r=new LinearLayout(this);r.setOrientation(0);r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  dashboardTileInto(r,i1,h1,s1,a1);dashboardTileInto(r,i2,h2,s2,a2);body.addView(r);
 }
 void dashboardTileInto(LinearLayout row,String icon,String title,String sub,Runnable action){
  LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setGravity(Gravity.CENTER);c.setPadding(dp(8),dp(8),dp(8),dp(8));c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(3));
  TextView ic=t(icon,27,true,blue);ic.setGravity(Gravity.CENTER);c.addView(ic);
  TextView h=t(title,13,true,navy);h.setGravity(Gravity.CENTER);c.addView(h);
  TextView d=t(sub,10,false,muted);d.setGravity(Gravity.CENTER);c.addView(d);
  c.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(112),1);p.setMargins(dp(4),dp(4),dp(4),dp(4));row.addView(c,p);
 }
 String nextServiceLabel(){
  Cursor c=db.getReadableDatabase().rawQuery("SELECT name,next_service FROM elevators WHERE next_service IS NOT NULL AND TRIM(next_service)<>'' ORDER BY id DESC LIMIT 1",null);
  String out="برای ثبت برنامه سرویس، اینجا را لمس کنید";
  if(c.moveToFirst())out="آسانسور "+val(c,"name")+"  •  "+val(c,"next_service");
  c.close();return out;
 }

 class ElevatorDoorView extends View {
  android.graphics.Paint p=new android.graphics.Paint(3);
  ElevatorDoorView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
  protected void onDraw(android.graphics.Canvas c){
   super.onDraw(c);float w=getWidth(),h=getHeight();
   p.setShader(new android.graphics.LinearGradient(0,0,w,h,new int[]{0xff102b50,0xff42617f,0xff10243d},null,android.graphics.Shader.TileMode.CLAMP));
   c.drawRoundRect(0,0,w,h,dp(18),dp(18),p);p.setShader(null);
   p.setColor(0xff081a31);c.drawRoundRect(w*.17f,h*.08f,w*.83f,h*.94f,dp(8),dp(8),p);
   p.setShader(new android.graphics.LinearGradient(w*.18f,0,w*.5f,0,new int[]{0xffdce7f0,0xff758ba2,0xffd9e3ed},null,android.graphics.Shader.TileMode.CLAMP));
   c.drawRoundRect(w*.20f,h*.11f,w*.495f,h*.91f,dp(3),dp(3),p);
   p.setShader(new android.graphics.LinearGradient(w*.5f,0,w*.82f,0,new int[]{0xffaebfd0,0xffe6edf4,0xff71869c},null,android.graphics.Shader.TileMode.CLAMP));
   c.drawRoundRect(w*.505f,h*.11f,w*.80f,h*.91f,dp(3),dp(3),p);p.setShader(null);
   p.setColor(0xff526b83);p.setStrokeWidth(dp(2));c.drawLine(w*.5f,h*.12f,w*.5f,h*.9f,p);
   p.setColor(0xffe9f4ff);p.setTextSize(dp(10));p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("LIFTCARE",w*.29f,h*.055f,p);
   p.setColor(0xffc7d7e8);p.setStrokeWidth(dp(1));c.drawLine(w*.23f,h*.84f,w*.77f,h*.84f,p);
   p.setColor(0xfff4c66a);c.drawCircle(w*.87f,h*.42f,dp(3),p);
  }
 }
 void elevatorShowcase(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(10),dp(10),dp(10),dp(10));panel.setBackground(grad(0xff071c3d,0xff164c80,18));panel.setElevation(dp(4));
  TextView title=t("نمای سه‌بعدی آسانسور",14,true,Color.WHITE);panel.addView(title);
  LinearLayout content=new LinearLayout(this);content.setGravity(Gravity.CENTER_VERTICAL);content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  ElevatorDoorView door=new ElevatorDoorView();LinearLayout.LayoutParams doorP=new LinearLayout.LayoutParams(0,dp(174),1.05f);doorP.setMargins(dp(3),dp(6),dp(6),dp(3));content.addView(door,doorP);
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(1);actions.setGravity(Gravity.CENTER);
  String[] labels={"پرونده آسانسورها","ثبت سرویس","ثبت خرابی","قراردادها"};
  Runnable[] jobs={()->elevators(),()->form("services","سرویس",ss[6].cols,ss[6].labels,-1,()->home()),()->form("faults","خرابی",ss[5].cols,ss[5].labels,-1,()->home()),()->records(ss[1])};
  for(int i=0;i<labels.length;i++){final int k=i;TextView item=t("◆  "+labels[i],11,true,0xff10365d);item.setGravity(Gravity.CENTER);item.setBackground(shape(0xfff1f7ff,11));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,dp(36));ip.setMargins(dp(2),dp(3),dp(2),dp(3));actions.addView(item,ip);item.setOnClickListener(v->jobs[k].run());}
  content.addView(actions,new LinearLayout.LayoutParams(0,dp(174),1));panel.addView(content);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.setMargins(0,dp(8),0,dp(8));body.addView(panel,pp);
 }
 void home(){
 page("داشبورد");
 int lifts=db.count("elevators"),faults=db.openFaults(),services=db.count("services");
 elevatorShowcase();
 int active=Math.max(0,lifts-faults),percent=lifts==0?0:Math.max(0,Math.min(100,(int)Math.round(100.0*active/lifts)));
 LinearLayout summary=new LinearLayout(this);summary.setOrientation(1);summary.setPadding(dp(16),dp(15),dp(16),dp(15));summary.setBackground(grad(0xff061d50,0xff087bd3,22));summary.setElevation(dp(4));
 LinearLayout heroTop=new LinearLayout(this);heroTop.setGravity(Gravity.CENTER_VERTICAL);heroTop.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
 LinearLayout heroText=new LinearLayout(this);heroText.setOrientation(1);heroText.addView(t("مرکز کنترل هوشمند",14,true,0xffd7ecff));heroText.addView(t("مدیریت یکپارچه آسانسورها",11,false,0xffc4def7));heroTop.addView(heroText,new LinearLayout.LayoutParams(0,-2,1));
 TextView ico=t("⇅",31,true,Color.WHITE);ico.setGravity(Gravity.CENTER);ico.setBackground(grad(0xff1687e8,0xff00a896,14));heroTop.addView(ico,new LinearLayout.LayoutParams(dp(54),dp(54)));summary.addView(heroTop);
 View heroLine=new View(this);heroLine.setBackgroundColor(0x55ffffff);LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(-1,dp(1));hlp.setMargins(0,dp(12),0,dp(8));summary.addView(heroLine,hlp);
 LinearLayout total=new LinearLayout(this);total.setGravity(Gravity.CENTER_VERTICAL);total.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);LinearLayout tt=new LinearLayout(this);tt.setOrientation(1);tt.addView(t("کل آسانسورهای تحت مدیریت",12,true,0xffd7ecff));tt.addView(t(String.valueOf(lifts),34,true,Color.WHITE));total.addView(tt,new LinearLayout.LayoutParams(0,-2,1));TextView status=t(faults==0?"● وضعیت پایدار":"● نیازمند رسیدگی",11,true,faults==0?0xff8ff0c0:0xffffd18a);status.setGravity(Gravity.CENTER);status.setPadding(dp(10),dp(8),dp(10),dp(8));status.setBackground(shape(0x33ffffff,24));total.addView(status);summary.addView(total);body.addView(summary);
 LinearLayout metrics=new LinearLayout(this);metrics.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);metric(metrics,"✓","سرویس منظم",String.valueOf(active),0xffe1f6eb,0xff15965a);metric(metrics,"⚒","خرابی فعال",String.valueOf(faults),0xfffff0dc,0xffe18a18);metric(metrics,"▦","سرویس ثبت‌شده",String.valueOf(services),0xffeee8ff,0xff7042b8);body.addView(metrics);
 gap();LinearLayout performance=new LinearLayout(this);performance.setOrientation(1);performance.setPadding(dp(14),dp(10),dp(14),dp(10));performance.setBackground(shape(Color.WHITE,18));performance.setElevation(dp(2));performance.addView(t("وضعیت کلی",14,true,navy));LinearLayout perf=new LinearLayout(this);perf.setGravity(Gravity.CENTER_VERTICAL);perf.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);TextView ring=t(percent+"%",25,true,0xff087c55);ring.setGravity(Gravity.CENTER);ring.setBackground(shape(0xffe5f7ef,60));perf.addView(ring,new LinearLayout.LayoutParams(dp(86),dp(86)));LinearLayout ptxt=new LinearLayout(this);ptxt.setOrientation(1);ptxt.addView(t(faults==0?"✓  عملکرد عالی":"!  نیازمند بررسی",14,true,faults==0?0xff15965a:red));ptxt.addView(t("بر اساس وضعیت آسانسورهای ثبت‌شده",10,false,muted));perf.addView(ptxt,new LinearLayout.LayoutParams(0,-2,1));performance.addView(perf);body.addView(performance);
 gap();body.addView(t("عملیات سریع",15,true,navy));
 dashboardRow("⚒","ثبت سرویس","سرویس دوره‌ای",()->form("services","سرویس",ss[6].cols,ss[6].labels,-1,()->home()),"⚠","ثبت خرابی","گزارش مشکل",()->form("faults","خرابی",ss[5].cols,ss[5].labels,-1,()->home()));
 dashboardRow("＋","ثبت آسانسور","افزودن آسانسور",()->elevForm(-1),"▤","فاکتورها","ثبت و ارسال PDF",()->invoices());
 gap();LinearLayout schedule=new LinearLayout(this);schedule.setGravity(Gravity.CENTER_VERTICAL);schedule.setPadding(dp(12),dp(10),dp(12),dp(10));schedule.setBackground(grad(0xff087ce0,0xff073c91,18));schedule.setElevation(dp(3));TextView cal=t("▦\n◷",31,true,Color.WHITE);cal.setGravity(Gravity.CENTER);schedule.addView(cal,new LinearLayout.LayoutParams(dp(58),dp(68)));LinearLayout tx=new LinearLayout(this);tx.setOrientation(1);tx.addView(t("برنامه سرویس بعدی",14,true,Color.WHITE));tx.addView(t(nextServiceLabel(),11,true,0xffffe66d));tx.addView(t("یادآوری سرویس و قرارداد",10,false,0xffe4f2ff));schedule.addView(tx,new LinearLayout.LayoutParams(0,-2,1));schedule.setOnClickListener(v->notifications());body.addView(schedule);
 gap();body.addView(t("مدیریت آسانسورها",15,true,navy));menu("فهرست آسانسورها",()->elevators());menu("مشتریان و ساختمان‌ها",()->records(ss[0]));menu("قراردادهای نگهداری",()->records(ss[1]));menu("گزارش‌ها و عملکرد",()->reports());
 }
 void metric(LinearLayout row,String icon,String title,String value,int back,int accent){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setGravity(Gravity.CENTER);c.setPadding(dp(5),dp(8),dp(5),dp(8));c.setBackground(shape(back,13));TextView i=t(icon,20,true,accent);i.setGravity(Gravity.CENTER);c.addView(i);TextView h=t(title,10,true,ink);h.setGravity(Gravity.CENTER);c.addView(h);TextView n=t(value,21,true,navy);n.setGravity(Gravity.CENTER);c.addView(n);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(92),1);p.setMargins(dp(3),dp(8),dp(3),0);row.addView(c,p);}
 void notifications(){page("اعلان‌ها");body.addView(t("یادآوری‌ها و رویدادهای ثبت‌شده",14,true,navy));Cursor f=db.getReadableDatabase().rawQuery("SELECT elevator,problem,date,status FROM faults ORDER BY id DESC LIMIT 20",null);while(f.moveToNext()){body.addView(t("❗ خرابی "+val(f,"elevator"),14,true,red));body.addView(t(val(f,"problem")+"  •  "+val(f,"date")+"  •  "+val(f,"status"),11,false,ink));}f.close();Cursor c=db.getReadableDatabase().rawQuery("SELECT elevator,date,period,status FROM services ORDER BY id DESC LIMIT 20",null);while(c.moveToNext()){body.addView(t("✓ سرویس "+val(c,"elevator"),14,true,teal));body.addView(t(val(c,"period")+"  •  "+val(c,"date")+"  •  "+val(c,"status"),11,false,ink));}c.close();body.addView(b("تنظیم برنامه یادآوری",()->records(ss[6])));}
 void settings(){page("تنظیمات");menu("اطلاعات کاربری",()->new AlertDialog.Builder(this).setTitle("اطلاعات کاربری").setMessage("LiftCare | مدیریت هوشمند آسانسور").setPositiveButton("باشه",null).show());menu("تنظیمات اعلان‌ها",()->notifications());menu("پشتیبان‌گیری و بازیابی",()->backup());menu("درباره برنامه",()->new AlertDialog.Builder(this).setTitle("LiftCare").setMessage("Smart Elevator Management\nنسخه 4.2.2").setPositiveButton("باشه",null).show());menu("پشتیبانی و راهنما",()->new AlertDialog.Builder(this).setTitle("پشتیبانی").setMessage("برای پشتیبانی با مدیر برنامه تماس بگیرید.").setPositiveButton("باشه",null).show());}
 void more(){page("بیشتر");menu("آسانسورها",()->elevators());menu("سرویس و نگهداری",()->records(ss[6]));menu("خرابی‌ها و تعمیرات",()->records(ss[5]));menu("قراردادها",()->records(ss[1]));menu("فاکتورها و ارسال",()->invoices());menu("اعلان‌ها",()->notifications());menu("تنظیمات",()->settings());}
 void card(String title,String detail,Runnable edit,Runnable del,LinearLayout target){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(2));c.addView(t("●  "+title,15,true,navy));View divider=new View(this);divider.setBackgroundColor(0xffeaf0f7);LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-1,dp(1));dl.setMargins(0,dp(5),0,dp(5));c.addView(divider,dl);TextView info=t(detail,12,false,ink);info.setPadding(dp(4),dp(5),dp(4),dp(8));c.addView(info);LinearLayout row=new LinearLayout(this);Button e=b("ویرایش",edit),x=b("حذف",del);row.addView(e,new LinearLayout.LayoutParams(0,-2,1));row.addView(x,new LinearLayout.LayoutParams(0,-2,1));c.addView(row);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));target.addView(c,p);}
 String val(Cursor c,String col){int i=c.getColumnIndex(col);return i<0||c.isNull(i)?"":c.getString(i);}
 void elevators(){page("پرونده فنی آسانسورها");Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM elevators ORDER BY id DESC",null);while(c.moveToNext()){int id=c.getInt(0);String[] k={"name","loc","cap","floors","spec","motor","controller","speed","door","last_service","next_service"};String[] l={"کد","ساختمان","ظرفیت","طبقات","مشخصات","موتور","تابلو","سرعت","درب","آخرین سرویس","سرویس بعدی"};StringBuilder d=new StringBuilder();for(int i=0;i<k.length;i++)if(!val(c,k[i]).isEmpty())d.append(l[i]).append(": ").append(val(c,k[i])).append("\n");card(val(c,"name"),d.toString(),()->elevForm(id),()->remove("elevators",id,()->elevators()),body);}c.close();body.addView(b("＋ ثبت آسانسور",()->elevForm(-1)));}
 void elevForm(int id){String[] k={"name","loc","cap","floors","spec","motor","controller","speed","door","last_service","next_service"};String[] l={"کد/نام آسانسور *","ساختمان/آدرس","ظرفیت نفر","تعداد طبقات","کاربری/مشخصات","نوع موتور","برند تابلو فرمان","سرعت متر بر ثانیه","نوع درب","تاریخ آخرین سرویس","تاریخ سرویس بعدی"};form("elevators","پرونده آسانسور",k,l,id,()->elevators());}
 void records(S s){page(s.title);EditText search=new EditText(this);search.setSingleLine(true);search.setHint("جستجو...");body.addView(search);LinearLayout list=new LinearLayout(this);list.setOrientation(1);body.addView(list);Runnable draw=()->{list.removeAllViews();Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM "+s.table+" ORDER BY id DESC",null);String q=search.getText().toString().toLowerCase(Locale.ROOT);while(c.moveToNext()){int id=c.getInt(0);StringBuilder d=new StringBuilder();String title=s.title;for(int i=0;i<s.cols.length;i++){String z=val(c,s.cols[i]);if(!z.isEmpty()){if(d.length()==0)title=z;d.append(s.labels[i]).append(": ").append(z).append("\n");}}if(d.toString().toLowerCase(Locale.ROOT).contains(q))card(title,d.toString(),()->form(s.table,s.title,s.cols,s.labels,id,()->records(s)),()->remove(s.table,id,()->records(s)),list);}c.close();};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){draw.run();}public void afterTextChanged(android.text.Editable e){}});draw.run();gap();body.addView(b("＋ ثبت مورد جدید",()->{String[] z=new String[s.cols.length];Arrays.fill(z,"");form(s.table,s.title,s.cols,s.labels,-1,()->records(s));}));}
 String jalaliToday(){Calendar c=Calendar.getInstance();int[] j=toJalali(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));return String.format(Locale.US,"%04d/%02d/%02d",j[0],j[1],j[2]);}
 int[] toJalali(int gy,int gm,int gd){int[] gdm={0,31,((gy%4==0&&gy%100!=0)||gy%400==0)?29:28,31,30,31,30,31,31,30,31,30,31};int gy2=gm>2?gy+1:gy;int days=355666+365*gy+(gy2+3)/4-(gy2+99)/100+(gy2+399)/400+gd;for(int i=1;i<gm;i++)days+=gdm[i];int jy=-1595+33*(days/12053);days%=12053;jy+=4*(days/1461);days%=1461;if(days>365){jy+=(days-1)/365;days=(days-1)%365;}int jm,jd;if(days<186){jm=1+days/31;jd=1+days%31;}else{jm=7+(days-186)/30;jd=1+(days-186)%30;}return new int[]{jy,jm,jd};}
 int[] toGregorian(int jy,int jm,int jd){jy+=1595;int days=-355668+365*jy+(jy/33)*8+((jy%33+3)/4)+jd+(jm<=6?(jm-1)*31:186+(jm-7)*30);int gy=400*(days/146097);days%=146097;if(days>36524){gy+=100*((--days)/36524);days%=36524;if(days>=365)days++;}gy+=4*(days/1461);days%=1461;if(days>365){gy+=(days-1)/365;days=(days-1)%365;}int gd=days+1;int[] md={0,31,((gy%4==0&&gy%100!=0)||gy%400==0)?29:28,31,30,31,30,31,31,30,31,30,31};int gm=1;while(gm<=12&&gd>md[gm])gd-=md[gm++];return new int[]{gy,gm,gd};}
 String addJalaliDays(String raw,int n){try{String[] p=raw.trim().replace('-','/').replace('.','/').split("/");int[] g=toGregorian(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]));Calendar c=Calendar.getInstance();c.clear();c.set(g[0],g[1]-1,g[2]);c.add(Calendar.DAY_OF_YEAR,n);int[] j=toJalali(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));return String.format(Locale.US,"%04d/%02d/%02d",j[0],j[1],j[2]);}catch(Exception e){return "";}}
 int serviceDays(String p){p=p==null?"":p.trim();if(p.matches("\\d+"))try{return Math.max(1,Integer.parseInt(p));}catch(Exception ignored){}if(p.contains("هفته"))return 7;if(p.contains("دوماهه"))return 60;if(p.contains("سه‌ماهه")||p.contains("سه ماه"))return 90;if(p.contains("شش"))return 180;if(p.contains("سال"))return 365;return 30;}
 String nextInvoiceNumber(){String day=jalaliToday().replace("/","");Cursor c=db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM invoices WHERE invoice_no LIKE ?",new String[]{"EL-"+day+"-%"});c.moveToFirst();int n=c.getInt(0)+1;c.close();return String.format(Locale.US,"EL-%s-%04d",day,n);}
 long parseMoney(String raw){if(raw==null)return 0;String x=raw.trim().replace(",","").replace("٬","").replace("٫","");StringBuilder b=new StringBuilder();for(int i=0;i<x.length();i++){char c=x.charAt(i);if(c>='۰'&&c<='۹')b.append((char)('0'+c-'۰'));else if(c>='٠'&&c<='٩')b.append((char)('0'+c-'٠'));else if(Character.isDigit(c)||c=='-')b.append(c);}try{return Long.parseLong(b.toString());}catch(Exception e){return 0;}}
 int colIndex(String[] a,String s){for(int i=0;i<a.length;i++)if(a[i].equals(s))return i;return -1;}
 void form(String table,String title,String[] cols,String[] labels,int id,Runnable done){
  String[] values=new String[cols.length];Arrays.fill(values,"");
  if(id>0){Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM "+table+" WHERE id=?",new String[]{""+id});if(c.moveToFirst())for(int i=0;i<cols.length;i++)values[i]=val(c,cols[i]);c.close();}
  else{String today=jalaliToday();for(int i=0;i<cols.length;i++){String k=cols[i];if(k.equals("date")||k.equals("start_date"))values[i]=today;if(k.equals("end_date")&&table.equals("contracts"))values[i]=addJalaliDays(today,365);if(k.equals("invoice_no")&&table.equals("invoices"))values[i]=nextInvoiceNumber();if(k.equals("period")&&table.equals("services"))values[i]="ماهانه";if(k.equals("discount")||k.equals("tax"))values[i]="0";if(k.equals("status")){if(table.equals("faults"))values[i]="باز";else if(table.equals("services"))values[i]="برنامه‌ریزی‌شده";else if(table.equals("invoices"))values[i]="پرداخت‌نشده";else if(table.equals("contracts"))values[i]="فعال";}if(k.equals("active")&&table.equals("technicians"))values[i]="فعال";}}
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(12),0,dp(12),0);ScrollView sc=new ScrollView(this);sc.addView(l);EditText[] f=new EditText[cols.length];
  for(int i=0;i<cols.length;i++){l.addView(t(labels[i],12,true,muted));f[i]=new EditText(this);f[i].setText(values[i]);f[i].setTextSize(14);f[i].setPadding(dp(10),dp(6),dp(10),dp(6));f[i].setBackground(shape(0xfff5f7fa,10));if(cols[i].equals("invoice_no")&&table.equals("invoices")&&id<0)f[i].setEnabled(false);if(cols[i].contains("date")||cols[i].equals("date"))f[i].setHint("تاریخ شمسی: "+jalaliToday());l.addView(f[i]);}
  AlertDialog dlg=new AlertDialog.Builder(this).setTitle((id<0?"ثبت ":"ویرایش ")+title).setView(sc).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",null).create();
  dlg.setOnShowListener(v->dlg.getButton(-1).setOnClickListener(w->{if(f[0].getText().toString().trim().isEmpty()){f[0].setError("الزامی است");return;}ContentValues cv=new ContentValues();for(int i=0;i<cols.length;i++)cv.put(cols[i],f[i].getText().toString().trim());if(table.equals("contracts")){int si=colIndex(cols,"start_date"),ei=colIndex(cols,"end_date");if(ei>=0&&si>=0){String start=f[si].getText().toString().trim();String end=addJalaliDays(start,365);if(!end.isEmpty()){f[ei].setText(end);cv.put("end_date",end);}}}
   if(table.equals("invoices")){int si=colIndex(cols,"subtotal"),di=colIndex(cols,"discount"),ti=colIndex(cols,"tax"),fi=colIndex(cols,"total");long sub=0,dis=0,tax=0;try{if(si>=0)sub=parseMoney(f[si].getText().toString());}catch(Exception ignored){}try{if(di>=0)dis=parseMoney(f[di].getText().toString());}catch(Exception ignored){}try{if(ti>=0)tax=parseMoney(f[ti].getText().toString());}catch(Exception ignored){}if(fi>=0){String calculated=String.valueOf(Math.max(0,sub-dis+tax));f[fi].setText(calculated);cv.put("total",calculated);}}
   SQLiteDatabase wdb=db.getWritableDatabase();long row=id<0?wdb.insert(table,null,cv):wdb.update(table,cv,"id=?",new String[]{""+id});
   if(table.equals("services")&&row!=-1){int ei=colIndex(cols,"elevator"),di=colIndex(cols,"date"),pi=colIndex(cols,"period");String elevator=ei<0?"":f[ei].getText().toString().trim(),date=di<0?"":f[di].getText().toString().trim(),period=pi<0?"ماهانه":f[pi].getText().toString().trim();String next=addJalaliDays(date,serviceDays(period));if(!elevator.isEmpty()&&!next.isEmpty()){ContentValues ec=new ContentValues();ec.put("last_service",date);ec.put("next_service",next);wdb.update("elevators",ec,"name=? OR loc=?",new String[]{elevator,elevator});}}
   dlg.dismiss();AlarmScheduler.scheduleAll(MainActivity.this);done.run();}));dlg.show();
 }
 void remove(String table,int id,Runnable done){new AlertDialog.Builder(this).setTitle("تأیید حذف").setMessage("این اطلاعات برای همیشه از برنامه حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(d,w)->{db.getWritableDatabase().delete(table,"id=?",new String[]{""+id});AlarmScheduler.cancelRecord(MainActivity.this,table,id);done.run();}).show();}
 void reports(){page("گزارش مدیریتی");long income=db.sum("finance","amount","kind LIKE '%درآمد%'"),cost=db.sum("finance","amount","kind LIKE '%هزینه%'");body.addView(t("درآمد: "+income+" تومان",16,true,teal));body.addView(t("هزینه: "+cost+" تومان",16,true,red));body.addView(t("مانده: "+(income-cost)+" تومان",16,true,navy));body.addView(t("آسانسورها: "+db.count("elevators")+" | مشتریان: "+db.count("customers")+" | قراردادها: "+db.count("contracts"),14,true,ink));body.addView(t("خرابی‌های باز: "+db.openFaults()+" | تکنسین‌ها: "+db.count("technicians")+" | سرویس‌ها: "+db.count("services"),14,true,ink));body.addView(b("فاکتورها و ارسال",()->invoices()));body.addView(b("اشتراک‌گذاری پشتیبان متنی",()->backup()));}

 void invoices(){
  page("فاکتورها و ارسال");
  body.addView(t("ثبت فاکتور، نگهداری سوابق و ارسال فایل PDF",12,true,muted));
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM invoices ORDER BY id DESC",null);
  while(c.moveToNext()){
   int id=c.getInt(0);String no=val(c,"invoice_no"),customer=val(c,"customer"),total=val(c,"total");
   LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(13),dp(10),dp(13),dp(10));box.setBackground(shape(Color.WHITE,16));box.setElevation(dp(2));
   box.addView(t("فاکتور "+no,15,true,navy));box.addView(t("مشتری: "+customer+"\nمبلغ نهایی: "+total+" تومان\nتاریخ: "+val(c,"date")+"  |  وضعیت: "+val(c,"status"),12,false,ink));
   LinearLayout actions=new LinearLayout(this);Button edit=b("ویرایش",()->form("invoices","فاکتور",ss[7].cols,ss[7].labels,id,()->invoices()));Button send=b("ارسال PDF",()->shareInvoice(id));Button del=b("حذف",()->remove("invoices",id,()->invoices()));
   actions.addView(edit,new LinearLayout.LayoutParams(0,-2,1));actions.addView(send,new LinearLayout.LayoutParams(0,-2,1));actions.addView(del,new LinearLayout.LayoutParams(0,-2,1));box.addView(actions);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));body.addView(box,p);
  }
  c.close();gap();body.addView(b("＋ ثبت فاکتور جدید",()->form("invoices","فاکتور",ss[7].cols,ss[7].labels,-1,()->invoices())));
 }
 void shareInvoice(int id){
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM invoices WHERE id=?",new String[]{String.valueOf(id)});
  if(!c.moveToFirst()){c.close();return;}
  String no=val(c,"invoice_no"),customer=val(c,"customer"),phone=val(c,"phone"),address=val(c,"address"),date=val(c,"date"),items=val(c,"items"),subtotal=val(c,"subtotal"),discount=val(c,"discount"),tax=val(c,"tax"),total=val(c,"total"),status=val(c,"status"),notes=val(c,"notes");c.close();
  String content="فاکتور فروش / خدمات LiftCare\nشماره: "+no+"\nمشتری: "+customer+"\nتلفن: "+phone+"\nنشانی: "+address+"\nتاریخ: "+date+"\n\nشرح اقلام:\n"+items+"\n\nجمع جزء: "+subtotal+" تومان\nتخفیف: "+discount+" تومان\nمالیات: "+tax+" تومان\nمبلغ نهایی: "+total+" تومان\nوضعیت: "+status+"\nتوضیحات: "+notes;
  try{
   File dir=new File(getCacheDir(),"invoices");if(!dir.exists())dir.mkdirs();File file=new File(dir,"LiftCare-Invoice-"+no+".pdf");
   PdfDocument pdf=new PdfDocument();PdfDocument.PageInfo pi=new PdfDocument.PageInfo.Builder(595,842,1).create();PdfDocument.Page page=pdf.startPage(pi);android.graphics.Canvas canvas=page.getCanvas();
   TextPaint paint=new TextPaint(3);paint.setColor(Color.BLACK);paint.setTextSize(15);paint.setTextAlign(android.graphics.Paint.Align.RIGHT);
   String printable=content;StaticLayout layout=StaticLayout.Builder.obtain(printable,0,printable.length(),paint,535).setAlignment(Layout.Alignment.ALIGN_NORMAL).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(true).build();
   canvas.drawColor(Color.WHITE);paint.setColor(navy);paint.setTextSize(22);canvas.drawText("LiftCare",550,48,paint);paint.setColor(Color.BLACK);paint.setTextSize(15);canvas.save();canvas.translate(550,85);layout.draw(canvas);canvas.restore();pdf.finishPage(page);
   FileOutputStream out=new FileOutputStream(file);pdf.writeTo(out);out.close();pdf.close();
   android.net.Uri uri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",file);
   Intent send=new Intent(Intent.ACTION_SEND);send.setType("application/pdf");send.putExtra(Intent.EXTRA_SUBJECT,"فاکتور LiftCare شماره "+no);send.putExtra(Intent.EXTRA_TEXT,"فاکتور شماره "+no+" برای "+customer);send.putExtra(Intent.EXTRA_STREAM,uri);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"ارسال فاکتور"));
  }catch(Exception e){Toast.makeText(this,"ساخت یا ارسال فاکتور انجام نشد: "+e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 void backup(){StringBuilder o=new StringBuilder("ELORA BACKUP\n");String[] tables={"elevators","customers","contracts","technicians","parts","finance","faults","services","invoices"};for(String table:tables){o.append("\n").append(table).append("\n");Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM "+table,null);while(c.moveToNext()){for(int i=0;i<c.getColumnCount();i++)o.append(c.getColumnName(i)).append("=").append(c.isNull(i)?"":c.getString(i)).append(" | ");o.append("\n");}c.close();}Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_SUBJECT,"LiftCare backup");i.putExtra(Intent.EXTRA_TEXT,o.toString());startActivity(Intent.createChooser(i,"ذخیره یا ارسال پشتیبان"));}
 class DB extends SQLiteOpenHelper{
 DB(Context c){super(c,"liftcare.db",null,7);}
 void create(SQLiteDatabase d,String table,String fields){d.execSQL("CREATE TABLE IF NOT EXISTS "+table+"(id INTEGER PRIMARY KEY AUTOINCREMENT,"+fields+")");}
 public void onCreate(SQLiteDatabase d){create(d,"elevators","name TEXT,loc TEXT,cap TEXT,floors TEXT,spec TEXT,motor TEXT,controller TEXT,speed TEXT,door TEXT,last_service TEXT,next_service TEXT");extra(d);}
 void extra(SQLiteDatabase d){create(d,"invoices","invoice_no TEXT,customer TEXT,phone TEXT,address TEXT,date TEXT,items TEXT,subtotal TEXT,discount TEXT,tax TEXT,total TEXT,status TEXT,notes TEXT");create(d,"customers","name TEXT,phone TEXT,address TEXT,manager TEXT,notes TEXT");create(d,"contracts","code TEXT,customer TEXT,elevator TEXT,start_date TEXT,end_date TEXT,amount TEXT,status TEXT,notes TEXT");create(d,"technicians","name TEXT,phone TEXT,specialty TEXT,active TEXT,notes TEXT");create(d,"parts","name TEXT,sku TEXT,qty TEXT,unit TEXT,cost TEXT,notes TEXT");create(d,"finance","kind TEXT,title TEXT,amount TEXT,date TEXT,related TEXT,notes TEXT");create(d,"faults","elevator TEXT,problem TEXT,date TEXT,action TEXT,cost TEXT,status TEXT,technician TEXT");create(d,"services","elevator TEXT,date TEXT,period TEXT,checklist TEXT,notes TEXT,technician TEXT,status TEXT");}
 void add(SQLiteDatabase d,String t,String c){try{d.execSQL("ALTER TABLE "+t+" ADD COLUMN "+c+" TEXT");}catch(Exception e){}}
 public void onUpgrade(SQLiteDatabase d,int old,int now){create(d,"elevators","name TEXT,loc TEXT,cap TEXT,floors TEXT,spec TEXT,motor TEXT,controller TEXT,speed TEXT,door TEXT,last_service TEXT,next_service TEXT");extra(d);if(old<5){String[][] a={{"customers","manager"},{"faults","problem"},{"faults","date"},{"faults","action"},{"faults","cost"},{"faults","status"},{"faults","technician"},{"services","date"},{"services","period"},{"services","checklist"},{"services","technician"},{"services","status"},{"elevators","spec"}};for(String[] x:a)add(d,x[0],x[1]);}}
 int count(String t){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+t,null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
 long sum(String t,String col,String where){Cursor c=getReadableDatabase().rawQuery("SELECT SUM(CAST(REPLACE("+col+",',','') AS INTEGER)) FROM "+t+" WHERE "+where,null);c.moveToFirst();long n=c.isNull(0)?0:c.getLong(0);c.close();return n;}
 int openFaults(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM faults WHERE status IS NULL OR status NOT LIKE '%بسته%'",null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
 }
}