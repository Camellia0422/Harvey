package cn.homekeeper;

import java.util.Calendar;

/** Calculates the next occurrence in local calendar days, including daylight-saving changes. */
final class ReminderTiming {
 static long next(Calendar due, int lead, int repeat, long now) {
  Calendar next=(Calendar)due.clone();
  next.add(Calendar.DATE,-Math.max(0,lead));
  if(next.getTimeInMillis()>now)return next.getTimeInMillis();
  if(repeat<=0)return -1;
  next=(Calendar)due.clone();
  while(next.getTimeInMillis()<=now)next.add(Calendar.DATE,repeat);
  return next.getTimeInMillis();
 }
 private ReminderTiming(){}
}
