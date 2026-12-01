package ir.nivoplus.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db; LinearLayout root, body; TextView summary;
    int green=Color.rgb(22,124,98);
    @Override public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); home();}
    TextView txt(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(35,45,42));t.setPadding(8,10,8,10);return t;}
    Button btn(String s){Button b=new Button(this);b.setText(s);return b;}
    void shell(String title){
        root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(Color.rgb(246,249,247));
        TextView h=txt("Nivo Plus  |  "+title,22);h.setTextColor(Color.WHITE);h.setBackgroundColor(green);h.setGravity(Gravity.RIGHT);root.addView(h);
        HorizontalScrollView nav=new HorizontalScrollView(this); LinearLayout row=new LinearLayout(this);
        String[] names={"خانه","تراکنش‌ها","کارت‌ها","وام‌ها","پیامک‌ها"};
        for(String n:names){Button x=btn(n);x.setOnClickListener(v->{switch(n){case "خانه":home();break;case "تراکنش‌ها":transactions();break;case "کارت‌ها":cards();break;case "وام‌ها":loans();break;case "پیامک‌ها":sms();}});row.addView(x);}
        nav.addView(row);root.addView(nav);
        ScrollView sc=new ScrollView(this);body=new LinearLayout(this);body.setPadding(14,8,14,24);body.setOrientation(1);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
    }
    void add(String s){body.addView(txt(s,16));}
    void home(){shell("داشبورد"); int inc=db.sum("income"),out=db.sum("expense");
        add("موجودی محاسباتی: "+money(db.cardBalance()+inc-out)+" تومان");
        add("درآمد ثبت‌شده: "+money(inc)+" تومان");add("هزینه ثبت‌شده: "+money(out)+" تومان");
        add("وام‌های فعال: "+db.count("loans"));add("تراکنش‌های در انتظار تأیید: "+db.count("pending"));
        body.addView(btn("ثبت تراکنش دستی"));((Button)body.getChildAt(body.getChildCount()-1)).setOnClickListener(v->transactionForm());
    }
    String money(int n){return String.format(Locale.US,"%,d",n);}
    void transactions(){shell("تراکنش‌ها");body.addView(btn("افزودن تراکنش"));((Button)body.getChildAt(body.getChildCount()-1)).setOnClickListener(v->transactionForm());
        Cursor c=db.getReadableDatabase().rawQuery("SELECT amount,kind,note,date FROM tx ORDER BY id DESC",null);
        while(c.moveToNext())add(c.getString(1)+" | "+money(c.getInt(0))+" تومان | "+c.getString(2)+" | "+c.getString(3));c.close();}
    void transactionForm(){EditText amount=new EditText(this);amount.setHint("مبلغ به تومان");amount.setInputType(2);
        EditText note=new EditText(this);note.setHint("شرح / دسته‌بندی");
        new AlertDialog.Builder(this).setTitle("ثبت تراکنش").setView(form(amount,note))
        .setPositiveButton("ثبت درآمد", (d,w)->{saveTx(amount,note,"income");transactions();})
        .setNeutralButton("ثبت هزینه",(d,w)->{saveTx(amount,note,"expense");transactions();}).setNegativeButton("لغو",null).show();}
    LinearLayout form(View...v){LinearLayout l=new LinearLayout(this);l.setPadding(20,5,20,5);l.setOrientation(1);for(View x:v)l.addView(x);return l;}
    void saveTx(EditText a,EditText n,String k){try{db.tx(Integer.parseInt(a.getText().toString()),k,n.getText().toString(),"دستی",System.currentTimeMillis());}catch(Exception e){toast("مبلغ معتبر وارد کن");}}
    void cards(){shell("کارت‌ها");body.addView(btn("افزودن کارت"));((Button)body.getChildAt(body.getChildCount()-1)).setOnClickListener(v->cardForm());
        Cursor c=db.getReadableDatabase().rawQuery("SELECT bank,last4,balance FROM cards",null);while(c.moveToNext())add(c.getString(0)+" •••• "+c.getString(1)+" | "+money(c.getInt(2))+" تومان");c.close();}
    void cardForm(){EditText bank=new EditText(this);bank.setHint("نام بانک");EditText last=new EditText(this);last.setHint("چهار رقم آخر کارت");last.setInputType(2);EditText bal=new EditText(this);bal.setHint("موجودی اولیه به تومان");bal.setInputType(2);
        new AlertDialog.Builder(this).setTitle("کارت جدید").setView(form(bank,last,bal)).setPositiveButton("ذخیره",(d,w)->{ContentValues v=new ContentValues();v.put("bank",bank.getText().toString());v.put("last4",last.getText().toString());v.put("balance",num(bal));db.getWritableDatabase().insert("cards",null,v);cards();}).setNegativeButton("لغو",null).show();}
    int num(EditText e){try{return Integer.parseInt(e.getText().toString());}catch(Exception x){return 0;}}
    void loans(){shell("وام‌ها");body.addView(btn("ثبت وام جدید"));((Button)body.getChildAt(body.getChildCount()-1)).setOnClickListener(v->loanForm());
        Cursor c=db.getReadableDatabase().rawQuery("SELECT name,total,installment,paid,total_count,next_date FROM loans ORDER BY id DESC",null);
        while(c.moveToNext()){add("وام "+c.getString(0));add("اصل وام: "+money(c.getInt(1))+" | قسط: "+money(c.getInt(2))+" تومان");add("اقساط پرداخت‌شده: "+c.getInt(3)+" از "+c.getInt(4)+" | سررسید بعدی: "+c.getString(5));add("مانده تقریبی اصل اقساط: "+money(Math.max(0,(c.getInt(4)-c.getInt(3))*c.getInt(2)))+" تومان");}c.close();}
    void loanForm(){EditText name=new EditText(this);name.setHint("نام بانک");EditText total=new EditText(this);total.setHint("مبلغ کل وام (تومان)");total.setInputType(2);EditText inst=new EditText(this);inst.setHint("مبلغ هر قسط (تومان)");inst.setInputType(2);EditText count=new EditText(this);count.setHint("تعداد کل اقساط");count.setInputType(2);EditText paid=new EditText(this);paid.setHint("اقساط پرداخت‌شده");paid.setInputType(2);EditText date=new EditText(this);date.setHint("تاریخ قسط بعدی");
        new AlertDialog.Builder(this).setTitle("وام بانکی").setView(form(name,total,inst,count,paid,date)).setPositiveButton("ذخیره",(d,w)->{ContentValues v=new ContentValues();v.put("name",name.getText().toString());v.put("total",num(total));v.put("installment",num(inst));v.put("total_count",num(count));v.put("paid",num(paid));v.put("next_date",date.getText().toString());db.getWritableDatabase().insert("loans",null,v);loans();}).setNegativeButton("لغو",null).show();}
    void sms(){shell("پیامک‌های بانکی");add("پیامک‌ها ابتدا در این بخش نمایش داده می‌شوند؛ هیچ تراکنشی بدون تأیید تو ثبت نمی‌شود.");
        if(checkSelfPermission(Manifest.permission.READ_SMS)!=PackageManager.PERMISSION_GRANTED){body.addView(btn("اجازه دسترسی به پیامک‌ها"));((Button)body.getChildAt(body.getChildCount()-1)).setOnClickListener(v->requestPermissions(new String[]{Manifest.permission.READ_SMS,Manifest.permission.RECEIVE_SMS},8));return;}
        Cursor c=getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,new String[]{Telephony.Sms.ADDRESS,Telephony.Sms.BODY,Telephony.Sms.DATE},"date > ?",new String[]{String.valueOf(System.currentTimeMillis()-30L*86400000)},Telephony.Sms.DATE+" DESC");
        int shown=0;if(c!=null){while(c.moveToNext()&&shown<100){String address=c.getString(0),text=c.getString(1);if(looksBank(text)){add("فرستنده: "+address);add(text);Button approve=btn("بررسی و ثبت تراکنش");body.addView(approve);final String msg=text;approve.setOnClickListener(v->reviewSms(msg));shown++;}}c.close();}
        if(shown==0)add("در ۳۰ روز اخیر پیامک بانکی قابل تشخیصی پیدا نشد.");}
    boolean looksBank(String s){String x=s.toLowerCase(Locale.ROOT);return x.contains("برداشت")||x.contains("واریز")||x.contains("خرید")||x.contains("مانده")||x.contains("انتقال")||x.contains("تراکنش");}
    void reviewSms(String msg){EditText amount=new EditText(this);amount.setHint("مبلغ به تومان (خودت بررسی کن)");amount.setInputType(2);TextView preview=txt(msg,13);new AlertDialog.Builder(this).setTitle("تأیید پیامک").setMessage("متن پیامک:\n"+msg+"\n\nنوع و مبلغ را بررسی کن. مبلغ را به تومان وارد کن.").setView(amount).setPositiveButton("تأیید برداشت",(d,w)->{db.tx(num(amount),"expense","پیامک بانکی","پیامک",System.currentTimeMillis());toast("تراکنش ثبت شد");sms();}).setNeutralButton("تأیید واریز",(d,w)->{db.tx(num(amount),"income","پیامک بانکی","پیامک",System.currentTimeMillis());toast("تراکنش ثبت شد");sms();}).setNegativeButton("رد پیامک",null).show();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);sms();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    static class DB extends SQLiteOpenHelper{
        DB(Activity a){super(a,"nivo.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE cards(id INTEGER PRIMARY KEY,bank TEXT,last4 TEXT,balance INTEGER)");d.execSQL("CREATE TABLE tx(id INTEGER PRIMARY KEY,amount INTEGER,kind TEXT,note TEXT,source TEXT,date INTEGER)");d.execSQL("CREATE TABLE loans(id INTEGER PRIMARY KEY,name TEXT,total INTEGER,installment INTEGER,paid INTEGER,total_count INTEGER,next_date TEXT)");d.execSQL("CREATE TABLE pending(id INTEGER PRIMARY KEY,sender TEXT,body TEXT,date INTEGER)");}
        public void onUpgrade(SQLiteDatabase d,int o,int n){}
        void tx(int a,String k,String note,String src,long date){ContentValues v=new ContentValues();v.put("amount",a);v.put("kind",k);v.put("note",note);v.put("source",src);v.put("date",date);getWritableDatabase().insert("tx",null,v);}
        int sum(String kind){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM tx WHERE kind=?",new String[]{kind});c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int count(String table){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+table,null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int cardBalance(){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(balance),0) FROM cards",null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
    }
}
