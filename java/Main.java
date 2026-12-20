package app.flytile.window;
import android.app.*;
import android.app.StatusBarManager;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
 int ink=0xff142e30, dim=0xff586e70, accent=0xff086956, paper=0xfff2f6f5, card=Color.WHITE;
 int mode;
 LinearLayout body;
 TextView status;
 Preview art;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 GradientDrawable box(int color,int r){
  GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(r));bg.setColor(color);return bg;
 }
 LinearLayout group(boolean horizontal){
  LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?0:1);l.setGravity(Gravity.CENTER_VERTICAL);return l;
 }
 TextView label(String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);
  if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;
 }
 void add(View v,int gap,int height){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,height==0?-2:dp(height));
  p.topMargin=dp(gap);body.addView(v,p);
 }
 void styleRow(View v){
  v.setPadding(dp(18),dp(16),dp(18),dp(16));v.setBackground(box(card,20));
  v.setForeground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x24049784),null,box(Color.WHITE,20)));
 }
 void detail(String title,String s){
  new AlertDialog.Builder(this).setTitle(title).setMessage(s).setPositiveButton("知道了",null).show();
 }
 void row(String name,String info,View.OnClickListener action){
  LinearLayout line=group(true);styleRow(line);LinearLayout col=group(false);
  col.addView(label(name,16,ink,true));TextView sub=label(info,13,dim,false);sub.setPadding(0,dp(5),dp(8),0);col.addView(sub);
  line.addView(col,new LinearLayout.LayoutParams(0,-2,1));line.addView(label("›",25,dim,false));line.setOnClickListener(action);add(line,10,0);
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  boolean night=(getResources().getConfiguration().uiMode & 48)==32;
  if(night){ink=0xffedfaf6;dim=0xffafc5c1;accent=0xff8aedcd;paper=0xff101919;card=0xff1d2d2c;}
  ScrollView page=new ScrollView(this);page.setBackgroundColor(paper);body=group(false);page.addView(body);
  page.setOnApplyWindowInsetsListener((v,w)->{
   Insets s=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   int pad=Math.max(dp(20),(v.getWidth()-dp(490))/2);
   body.setPadding(pad+s.left,s.top+dp(21),pad+s.right,s.bottom+dp(28));return w;
  });
  setContentView(page);
  getWindow().getInsetsController().setSystemBarsAppearance(night?0:24,24);
  mode=getSharedPreferences("ui",0).getInt("mode",11);
  LinearLayout head=group(true);head.addView(label("小窗磁贴",29,ink,true),new LinearLayout.LayoutParams(0,-2,1));
  status=label("",12,accent,true);status.setPadding(dp(11),dp(7),dp(11),dp(7));head.addView(status);add(head,0,0);
  art=new Preview();add(art,20,174);
  add(label("小窗样式",17,ink,true),24,0);
  LinearLayout choices=group(true);choices.setBackground(box(card,18));choices.setPadding(dp(5),dp(5),dp(5),dp(5));
  String[] names={"迷你小窗","贴边迷你","自由小窗"};
  int[] modes={11,12,1035};
  for(int j=0;j<3;j++){
   TextView choice=label(names[j],14,ink,true);choice.setGravity(Gravity.CENTER);int m=modes[j];choice.setTag(m);
   choices.addView(choice,new LinearLayout.LayoutParams(0,dp(46),1));
   choice.setOnClickListener(v->{mode=m;getSharedPreferences("ui",0).edit().putInt("mode",m).apply();update(choices);});
  }
  update(choices);add(choices,12,0);
  add(label("使用与权限",17,ink,true),24,0);
  row("添加到控制中心","在全屏应用中下拉，轻点「小窗」",v->{
   try{getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this,WindowTile.class),"小窗",Icon.createWithResource(this,R.drawable.tile),getMainExecutor(),r->Toast.makeText(this,r==1?"磁贴已添加":r==2?"已在控制中心":"请在控制中心编辑磁贴",Toast.LENGTH_SHORT).show());}
   catch(Exception e){detail("添加磁贴","下拉控制中心，点编辑，再添加「小窗」。");}
  });
  row("任务识别权限","仅在点击磁贴时读取系统任务状态",v->detail("任务识别权限",
   "系统诊断   "+(has("DUMP")?"已授权":"未授权")+"\n使用情况   "+(usage()?"已授权":"未授权")+"\n\nFlyme 需要这两项权限才能查询窗口模式。磁贴不读取使用历史，不保存任务列表，也不联网。\n\n若权限缺失，请参考安装说明重新通过 ADB 授权。"));
  row("使用说明","全屏应用与小窗同时显示时如何选择",v->detail("使用说明","磁贴只选择当前可见的全屏应用。找不到唯一目标时，会停止切换。\n\n部分应用可能重载页面或不支持所选样式。请先保存进度，再尝试切换。\n\n长按控制中心的磁贴可返回设置。"));
  TextView foot=label("小窗磁贴   ·   3.0",12,dim,false);foot.setGravity(Gravity.CENTER);add(foot,26,0);
 }
 boolean has(String p){return checkSelfPermission("android.permission."+p)==0;}
 boolean usage(){return has("PACKAGE_USAGE_STATS")&&getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow("android:get_usage_stats",android.os.Process.myUid(),getPackageName())==0;}
 public void onResume(){super.onResume();boolean ok=has("DUMP")&&usage();status.setText(ok?"●  已就绪":"待授权");status.setBackground(box(ok?0x281bbf95:0x40ffa228,24));}
 void update(LinearLayout g){
  for(int j=0;j<g.getChildCount();j++){
   TextView v=(TextView)g.getChildAt(j);boolean on=(Integer)v.getTag()==mode;
   v.setSelected(on);v.setBackground(box(on?0xff106856:0,14));v.setTextColor(on?Color.WHITE:dim);
  }
  art.invalidate();
 }
 class Preview extends View{
  Paint p=new Paint(3);
  Preview(){super(Main.this);}
  void rect(Canvas c,float x,float y,float w,float h,float r,int color){
   p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,r,r,p);
  }
  protected void onDraw(Canvas c){
   float w=getWidth(),h=getHeight();Path path=new Path();path.addRoundRect(0,0,w,h,dp(24),dp(24),Path.Direction.CW);c.clipPath(path);
   p.setShader(new LinearGradient(0,0,w,h,0xff102f37,0xff137a68,Shader.TileMode.CLAMP));c.drawPaint(p);p.setShader(null);
   c.scale(h/174,h/174);float width=w*174/h;
   c.save();c.translate(width-135,0);
   for(int j=0;j<4;j++){p.setColor(0x14bafde7);p.setStyle(Paint.Style.STROKE);c.drawCircle(91,91,53+j*23,p);}
   p.setStyle(Paint.Style.FILL);
   rect(c,14,23,76,129,13,0x80baf5dd);rect(c,16,25,72,125,12,0xff15524e);
   rect(c,24,36,26,5,2,0xace2fff8);rect(c,24,49,56,32,5,0x4096e9dc);
   for(int j=0;j<3;j++)rect(c,24,90+j*10,44-j*7,4,2,0x5096e9dc);
   float x=mode==12?106:mode==11?58:32,y=mode==12?65:mode==11?66:83,a=mode==1035?87:56,b=mode==1035?61:mode==12?48:91;
   rect(c,x-3,y+4,a,b,10,0x42243536);rect(c,x,y,a,b,10,0xff97f3cc);
   rect(c,x+8,y+9,a-16,5,2,0xff147c69);rect(c,x+8,y+20,a-16,b-31,5,0xffd8fff0);c.restore();
   float f=Math.min(1,(width-144)/155);
   c.translate(21,86);c.scale(f,f);p.setColor(0xffa0f6d9);p.setTextSize(11);p.setLetterSpacing(.13f);c.drawText("FLYME",0,-36,p);p.setLetterSpacing(0);
   p.setColor(Color.WHITE);p.setTextSize(22);p.setFakeBoldText(true);c.drawText("全屏转小窗",0,0,p);
   p.setFakeBoldText(false);p.setColor(0xffc8eae3);p.setTextSize(13);c.drawText("自动跳过已有小窗",0,29,p);
  }
 }
}
