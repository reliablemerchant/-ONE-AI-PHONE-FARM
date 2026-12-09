package com.oneai.farm;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
public class FarmQueue extends SQLiteOpenHelper {
 public FarmQueue(Context c){super(c,"farm_queue.db",null,1);getWritableDatabase();}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE jobs(id INTEGER PRIMARY KEY AUTOINCREMENT, prompt TEXT NOT NULL, worker INTEGER NOT NULL)");d.execSQL("CREATE TABLE workers(id INTEGER PRIMARY KEY)");d.execSQL("CREATE TABLE state(id INTEGER PRIMARY KEY, next_worker INTEGER NOT NULL)");d.execSQL("INSERT INTO state VALUES(1,1)");for(int i=1;i<=1000;i++)d.execSQL("INSERT INTO workers VALUES(?)",new Object[]{i});}
 public void onUpgrade(SQLiteDatabase d,int a,int b){}
 public int length(){return (int)android.database.DatabaseUtils.queryNumEntries(getReadableDatabase(),"jobs");}
 public boolean put(String p){if(p==null||p.trim().isEmpty()||p.length()>16000)return false;SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{if(android.database.DatabaseUtils.queryNumEntries(d,"jobs")>=100000)return false;int w;try(Cursor c=d.rawQuery("SELECT next_worker FROM state WHERE id=1",null)){c.moveToFirst();w=c.getInt(0);}ContentValues v=new ContentValues();v.put("prompt",p);v.put("worker",w);d.insertOrThrow("jobs",null,v);d.execSQL("UPDATE state SET next_worker=? WHERE id=1",new Object[]{w%1000+1});d.setTransactionSuccessful();return true;}finally{d.endTransaction();}}
 public String optString(int ignored){try(Cursor c=getReadableDatabase().rawQuery("SELECT prompt FROM jobs ORDER BY id LIMIT 1",null)){return c.moveToFirst()?c.getString(0):"";}}
 public String activeWorker(){try(Cursor c=getReadableDatabase().rawQuery("SELECT worker FROM jobs ORDER BY id LIMIT 1",null)){return c.moveToFirst()?String.valueOf(c.getInt(0)):"Idle";}}
 public void remove(int ignored){getWritableDatabase().execSQL("DELETE FROM jobs WHERE id=(SELECT MIN(id) FROM jobs)");}
}