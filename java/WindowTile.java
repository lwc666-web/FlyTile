package app.flytile.window;
import android.app.*;
import android.os.*;
import android.content.*;
import android.service.quicksettings.*;
import android.widget.Toast;
public class WindowTile extends TileService{
 final Handler main=new Handler(Looper.getMainLooper());
 static final java.util.concurrent.atomic.AtomicBoolean busy=new java.util.concurrent.atomic.AtomicBoolean();
 public void onStartListening(){
  Tile t=getQsTile();
  if(t!=null){t.setState(Tile.STATE_INACTIVE);t.setSubtitle("全屏转小窗");t.updateTile();}
 }
 public void onClick(){
  if(isLocked()||!busy.compareAndSet(false,true))return;
  new Thread(()->{
   try{
    String task=Tasks.read();
    
    if(task==null){message("未找到全屏应用");return;}
    String pkg=task.split(":")[1];
    if(pkg.equals(getPackageName())||pkg.equals("com.android.systemui")||pkg.equals("com.meizu.flyme.launcher")){message("请在全屏应用中使用");return;}
    Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
    if(i==null){message("此应用不支持小窗");return;}
    i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
    Bundle options=new Bundle();
    options.putBoolean("start_windowmode",true);
    options.putInt("android.activity.windowingMode",getSharedPreferences("ui",0).getInt("mode",11));
    PendingIntent pi=PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_CANCEL_CURRENT,options);
    if(!task.equals(Tasks.read())){message("全屏应用已变化");return;}
    main.post(()->{
     try{if(!isLocked())startActivityAndCollapse(pi);}
     catch(Exception e){message("系统未允许切换");}
    });
   }catch(Exception e){message("无法查询任务");}
   finally{main.postDelayed(()->busy.set(false),650);}
  }).start();
 }
 void message(String s){main.post(()->Toast.makeText(this,s,Toast.LENGTH_SHORT).show());}
}

