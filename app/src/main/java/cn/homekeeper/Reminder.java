package cn.homekeeper;

import android.app.*;
import android.content.*;
import android.os.*;
import org.json.*;
import java.text.*;
import java.util.*;

public class Reminder extends BroadcastReceiver {
 static final String CHANNEL="home_reminders";
 static PendingIntent alarm(Context c,int id,String title,String message){
  Intent i=new Intent(c,Reminder.class).putExtra("title",title).putExtra("message",message).putExtra("id",id);
  return PendingIntent.getBroadcast(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
 }
 static void channel(Context c){if(Build.VERSION.SDK_INT>=26){NotificationManager m=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);m.createNotificationChannel(new NotificationChannel(CHANNEL,"家庭提醒",NotificationManager.IMPORTANCE_HIGH));}}

 static void scheduleAll(Context c){
  try{
   SharedPreferences p=c.getSharedPreferences("MainActivity",0);AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
   for(int i=0;i<p.getInt("alarms",0);i++)a.cancel(alarm(c,100+i,"",""));
   JSONObject data=new JSONObject(p.getString("data","{}"));int id=0;long now=System.currentTimeMillis();
   for(String key:new String[]{"items","tasks"}){
    JSONArray arr=data.optJSONArray(key);if(arr==null)continue;
    for(int j=0;j<arr.length();j++){
     JSONObject o=arr.getJSONObject(j);boolean item=key.equals("items");
     if(o.optBoolean("demo")||(item&&o.optDouble("qty",0)<=0))continue;
     String date=o.optString("date"),time=o.optString("time","09:00"),best=o.optString("best");
     boolean suggested=item&&!best.isEmpty()&&(date.isEmpty()||best.compareTo(date)<0);if(suggested)date=best;
     SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US);f.setLenient(false);Calendar due=Calendar.getInstance();
     try{due.setTime(f.parse(date+" "+time));}catch(Exception e){continue;}
     String type=o.optString("type");boolean food=item&&!type.contains("药")&&!type.contains("杂")&&!type.contains("日用")&&!type.contains("清洁")&&!type.contains("用品");int repeat=Math.max(0,Math.min(365,p.getInt("repeat_days",3)));
     long when=ReminderTiming.next(due,o.optInt("lead",0),food?repeat:0,now);
     int request=100+id++;
     if(when>now){
      String message=o.optString("name")+(item?(suggested?" 的建议使用日期为 ":" 的记录日期为 "):" 的维护日期为 ")+date;
      a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,alarm(c,request,"家庭提醒",message));
     }
    }
   }
   p.edit().putInt("alarms",id).apply();
  }catch(Exception ignored){}
 }
 public void onReceive(Context c,Intent i){
  channel(c);Intent open=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
  b.setContentTitle(i.getStringExtra("title")).setContentText(i.getStringExtra("message")).setSmallIcon(android.R.drawable.ic_dialog_info).setContentIntent(pi).setAutoCancel(true).setDefaults(Notification.DEFAULT_ALL);
  try{((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(i.getIntExtra("id",99),b.build());}catch(SecurityException ignored){}
  if(i.getIntExtra("id",99)!=99)scheduleAll(c);
 }
 static void test(Context c){((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+15000,alarm(c,99,"家庭提醒测试","系统通知已送达。请打开应用查看家庭清单。"));}
}
