package cn.homekeeper;

import java.util.Calendar;
import java.util.TimeZone;

public class ReminderTimingTest {
 static Calendar date(int day){Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai"));c.clear();c.set(2026,10,day,9,0);return c;}
 static void check(long actual,long expected){if(actual!=expected)throw new AssertionError("Expected "+expected+", got "+actual);}
 public static void main(String[] args){
  Calendar due=date(10);
  check(ReminderTiming.next(due,2,3,date(1).getTimeInMillis()),date(8).getTimeInMillis());
  check(ReminderTiming.next(due,2,3,date(9).getTimeInMillis()),date(10).getTimeInMillis());
  check(ReminderTiming.next(due,0,3,date(10).getTimeInMillis()),date(13).getTimeInMillis());
  check(ReminderTiming.next(due,0,3,date(17).getTimeInMillis()),date(19).getTimeInMillis());
  check(ReminderTiming.next(due,0,0,date(10).getTimeInMillis()),-1);
  System.out.println("Reminder timing: 5 scenarios passed");
 }
}
