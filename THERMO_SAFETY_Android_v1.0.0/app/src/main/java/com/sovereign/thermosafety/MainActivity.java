package com.sovereign.thermosafety;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.text.method.DigitsKeyListener;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PAPER=0xFFF3F6F9, INK=0xFF163247, BLUE=0xFF005486, GRAY=0xFF64748B, LINE=0xFFDCE3EA, WHITE=0xFFFFFFFF;
    private FrameLayout root, intro;
    private LinearLayout content, results;
    private EditText ta,rh;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private ValueAnimator animator;
    private int d(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius,int stroke){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));if(stroke!=0)g.setStroke(d(1),stroke);return g;}
    private TextView text(String value,float size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("tnum");if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(d(2),1);return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int n){v.setPadding(d(n),d(n),d(n),d(n));}
    private void add(LinearLayout l,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=d(top);l.addView(v,p);}
    private void card(LinearLayout l,int color,int radius,int stroke,int padding){l.setBackground(bg(color,radius,stroke));pad(l,padding);}
    private void line(LinearLayout l,int top){View v=new View(this);v.setBackgroundColor(LINE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,d(1));p.topMargin=d(top);l.addView(v,p);}
    private void center(TextView t){t.setGravity(Gravity.CENTER);}
    @Override public void onCreate(Bundle saved){super.onCreate(saved);
        getWindow().setStatusBarColor(Color.TRANSPARENT);getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        root=new FrameLayout(this);root.setBackgroundColor(PAPER);setContentView(root);
        if(Build.VERSION.SDK_INT>=30){root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});root.requestApplyInsets();}
        buildCalculator();
        if(saved!=null){ta.setText(saved.getString("ta",""));rh.setText(saved.getString("rh",""));if(saved.getBoolean("result"))compute();}
        else if(ValueAnimator.areAnimatorsEnabled())showIntro();
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("ta",ta.getText().toString());out.putString("rh",rh.getText().toString());out.putBoolean("result",results.getTag()!=null);}
    private void buildCalculator(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);root.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout outer=col();outer.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);scroll.addView(outer,new ScrollView.LayoutParams(-1,-2));
        content=col();content.setFocusableInTouchMode(true);content.setPadding(d(16),d(24),d(16),d(24));
        int max=Math.min(getResources().getDisplayMetrics().widthPixels,d(640));outer.addView(content,new LinearLayout.LayoutParams(max,-2));content.requestFocus();
        LinearLayout header=row();ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.brand);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);header.addView(logo,new LinearLayout.LayoutParams(d(54),d(54)));
        LinearLayout ht=col();LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,-2,1);hp.leftMargin=d(12);header.addView(ht,hp);
        TextView name=text("THERMO SAFETY",21,BLUE,true);name.setLetterSpacing(.024f);name.setMaxLines(1);name.setAutoSizeTextTypeUniformWithConfiguration(14,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(ht,name,0);add(ht,text("체감온도 계산기 · v1.0.1-Android",13,GRAY,false),3);add(content,header,0);
        LinearLayout status=row();TextView st=text("온열환경 관리 · 체감온도 안내",13,GRAY,false);status.addView(st,new LinearLayout.LayoutParams(0,-2,1));TextView offline=text("오프라인 준비 완료",13,BLUE,true);offline.setGravity(Gravity.END);status.addView(offline,new LinearLayout.LayoutParams(-2,-2));add(content,status,14);
        LinearLayout inputs=row();inputs.setGravity(Gravity.TOP);ta=field(inputs,"기온 (℃)","기온 입력",0);rh=field(inputs,"습도 (%)","습도 입력",10);add(content,inputs,10);
        TextView calc=text("체감온도 계산",16,WHITE,true);center(calc);calc.setMinHeight(d(48));calc.setBackground(bg(BLUE,10,0));calc.setClickable(true);calc.setFocusable(true);calc.setOnClickListener(v->compute());add(content,calc,10);
        results=col();add(content,results,0);
        TextWatcher watcher=new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){results.removeAllViews();results.setTag(null);}public void afterTextChanged(Editable e){}};ta.addTextChangedListener(watcher);rh.addTextChangedListener(watcher);
        add(content,text("복사열·작업강도·보호구 미반영. 작업 허용시간 산정 및 WBGT 측정을 대체하지 않습니다. 작업 허가 판단에는 사용하지 마세요.",13,GRAY,false),13);
        LinearLayout guide=col();for(HeatCalculator.Level level:new HeatCalculator.Level[]{HeatCalculator.Level.INTEREST,HeatCalculator.Level.CAUTION,HeatCalculator.Level.WARNING,HeatCalculator.Level.DANGER}){
            LinearLayout item=row();TextView label=levelLabel(level,15);item.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView range=text(level.range,13,INK,false);range.setGravity(Gravity.END);item.addView(range,new LinearLayout.LayoutParams(-2,-2));item.setPadding(0,d(10),0,d(10));add(guide,item,0);line(guide,0);
        }add(guide,text("참고 분류이며 공식 기상특보와는 별개입니다.",13,GRAY,false),10);section("체감온도 단계별 기준",guide);
        section("오프라인 사용 방법",text("이 앱은 기기 내에서 직접 계산합니다. 인터넷 연결 없이 실행하고 계산할 수 있으며, 출처 링크는 인터넷 연결이 필요합니다.",13,GRAY,false));
        line(content,20);TextView source=text("산출식 출처: 기상청 기상자료개방포털 (온라인 링크)",13,BLUE,false);source.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://data.kma.go.kr/climate/windChill/selectWindChillChart.do")));}catch(Exception e){Toast.makeText(this,"브라우저를 열 수 없습니다.",Toast.LENGTH_SHORT).show();}});add(content,source,10);
        add(content,text("Stull(2011) 습구온도 추정식 · 단계 기준 참고: 한국산업안전보건공단",13,GRAY,false),6);
        add(content,text("기온 50℃ 초과 또는 습도 99% 초과는 외삽 추정값이며 위험 단계 판정을 제공하지 않습니다.",13,GRAY,false),6);
        TextView footer=text("Developed by 심재훈\nTHERMO SAFETY · v1.0.1-Android",13,GRAY,false);center(footer);add(content,footer,16);
    }
    private EditText field(LinearLayout parent,String label,String hint,int margin){LinearLayout group=col();LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(0,-2,1);gp.leftMargin=d(margin);parent.addView(group,gp);TextView title=text(label,14,INK,true);add(group,title,0);EditText e=new EditText(this);e.setId(View.generateViewId());title.setLabelFor(e.getId());e.setSingleLine(true);e.setHint(hint);e.setTextSize(18);e.setTextColor(INK);e.setHintTextColor(GRAY);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);e.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);e.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_DONE){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(e.getWindowToken(),0);content.requestFocus();return true;}return false;});e.setBackground(bg(WHITE,9,LINE));pad(e,12);e.setMinHeight(d(48));e.setOnFocusChangeListener((v,f)->e.setBackground(bg(WHITE,9,f?BLUE:LINE)));add(group,e,6);return e;}
    private void section(String name,View body){LinearLayout box=col();card(box,WHITE,12,LINE,15);TextView title=text("›  "+name,15,INK,true);title.setMinHeight(d(24));add(box,title,0);add(box,body,12);body.setVisibility(View.GONE);title.setContentDescription(name+", 접힘");title.setOnClickListener(v->{boolean open=body.getVisibility()!=View.VISIBLE;body.setVisibility(open?View.VISIBLE:View.GONE);title.setText((open?"⌄  ":"›  ")+name);title.setContentDescription(name+(open?", 펼쳐짐":", 접힘"));});add(content,box,10);}
    private String fmt(double x){return String.format(Locale.US,"%.1f",x);}
    private void compute(){
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(ta.getWindowToken(),0);content.requestFocus();results.removeAllViews();results.setTag(null);
        String t=ta.getText().toString().trim(),h=rh.getText().toString().trim();if(t.isEmpty()||h.isEmpty()){error("기온과 습도를 모두 입력하세요.");return;}
        HeatCalculator.Result r;try{r=HeatCalculator.calculate(Double.parseDouble(t.replace(',','.')),Double.parseDouble(h.replace(',','.')));}catch(NumberFormatException e){r=null;}
        if(r==null){error("기온 20℃ 이상, 상대습도 5~100% 범위의 측정값을 입력하세요.");return;}
        HeatCalculator.Level level=r.level;LinearLayout box=col();card(box,level.surface,14,level.tint,22);TextView title=text(level==HeatCalculator.Level.OUTSIDE?"외삽 추정 체감온도":"추정 체감온도",14,level.tint,false);center(title);add(box,title,0);TextView number=text(fmt(r.apparent)+" ℃",43,level.tint,true);center(number);number.setSingleLine(true);number.setAutoSizeTextTypeUniformWithConfiguration(17,43,1,android.util.TypedValue.COMPLEX_UNIT_SP);number.setMinHeight(d(58));add(box,number,5);LinearLayout stateRow=row();stateRow.setGravity(Gravity.CENTER);TextView state=levelLabel(level,19);stateRow.addView(state,new LinearLayout.LayoutParams(-2,-2));add(box,stateRow,5);add(results,box,14);
        add(results,text("계산에 사용한 값: "+fmt(r.temperature)+"℃ · "+fmt(r.humidity)+"% / "+(level==HeatCalculator.Level.OUTSIDE?"검증되지 않은 추정값 · 안전 판정 불가":"소수점 첫째 자리 반올림값 기준 · 참고 분류"),13,GRAY,false),10);
        LinearLayout action=col();card(action,WHITE,12,LINE,15);add(action,text("예방조치 안내",14,BLUE,true),0);add(action,text(level.action,15,INK,false),8);add(results,action,10);results.setTag(Boolean.TRUE);results.announceForAccessibility(fmt(r.apparent)+"도, "+level.label);results.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }
    private void error(String message){TextView e=text(message,14,0xFF9B2424,false);e.setBackground(bg(0xFFFFF1F2,10,0));pad(e,12);add(results,e,10);e.announceForAccessibility(message);}
    // Draw our own outline symbols; never depend on OS emoji or font glyphs.
    private TextView levelLabel(HeatCalculator.Level level,float size){
        TextView label=text(level.label,size,level.tint,true);
        LevelIcon icon=new LevelIcon(level);
        int side=Math.max(d(17),Math.round(label.getTextSize()*1.12f));
        icon.setBounds(0,0,side,side);
        label.setCompoundDrawablesRelative(icon,null,null,null);
        label.setCompoundDrawablePadding(d(6));
        return label;
    }
    private static final class LevelIcon extends android.graphics.drawable.Drawable {
        private final HeatCalculator.Level level;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        LevelIcon(HeatCalculator.Level level){this.level=level;paint.setColor(level.tint);}
        @Override public void draw(Canvas canvas){
            Rect b=getBounds();float side=Math.min(b.width(),b.height());
            if(side<=0)return;
            int save=canvas.save();
            canvas.translate(b.exactCenterX()-side/2f,b.exactCenterY()-side/2f);
            canvas.scale(side/24f,side/24f);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.9f);
            paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
            Path path=new Path();
            switch(level){
                case WARNING: case OUTSIDE:
                    path.moveTo(12,2.8f);path.lineTo(22,20.5f);path.lineTo(2,20.5f);path.close();canvas.drawPath(path,paint);break;
                case DANGER:
                    path.moveTo(8,2);path.lineTo(16,2);path.lineTo(22,8);path.lineTo(22,16);path.lineTo(16,22);path.lineTo(8,22);path.lineTo(2,16);path.lineTo(2,8);path.close();canvas.drawPath(path,paint);break;
                default:canvas.drawCircle(12,12,9.7f,paint);break;
            }
            if(level==HeatCalculator.Level.BELOW||level==HeatCalculator.Level.INTEREST){
                canvas.drawLine(12,11,12,16.5f,paint);paint.setStyle(Paint.Style.FILL);canvas.drawCircle(12,7.5f,1.05f,paint);
            }else{
                float offset=(level==HeatCalculator.Level.WARNING||level==HeatCalculator.Level.OUTSIDE)?2f:0f;
                canvas.drawLine(12,6.8f+offset,12,13.2f+offset,paint);paint.setStyle(Paint.Style.FILL);canvas.drawCircle(12,16.6f+offset,1.05f,paint);
            }
            canvas.restoreToCount(save);
        }
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private void showIntro(){
        intro=new FrameLayout(this);GradientDrawable splashBg=new GradientDrawable();splashBg.setColors(new int[]{WHITE,PAPER});splashBg.setGradientType(GradientDrawable.RADIAL_GRADIENT);splashBg.setGradientRadius(d(280));intro.setBackground(splashBg);root.addView(intro,new FrameLayout.LayoutParams(-1,-1));intro.setClickable(true);intro.setContentDescription("THERMO SAFETY 시작 화면, 건너뛰기");intro.setOnClickListener(v->dismissIntro());
        LinearLayout stack=col();stack.setGravity(Gravity.CENTER_HORIZONTAL);stack.setPadding(d(20),0,d(20),0);FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);intro.addView(stack,sp);
        FrameLayout emblem=new FrameLayout(this);Ring ring=new Ring();emblem.addView(ring,new FrameLayout.LayoutParams(-1,-1));ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.brand);brand.setScaleType(ImageView.ScaleType.FIT_CENTER);brand.setBackground(bg(WHITE,29,0));brand.setClipToOutline(true);emblem.addView(brand,new FrameLayout.LayoutParams(d(126),d(126),Gravity.CENTER));stack.addView(emblem,new LinearLayout.LayoutParams(d(208),d(208)));
        TextView title=text("THERMO SAFETY",28,BLUE,true);title.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);title.setLetterSpacing(.11f);title.setMaxLines(1);title.setAutoSizeTextTypeUniformWithConfiguration(17,28,1,android.util.TypedValue.COMPLEX_UNIT_SP);center(title);title.setMinHeight(d(40));add(stack,title,26);
        TextView sub=text("HEAT STRESS  /  FIELD TOOLS",10,BLUE,true);sub.setTypeface(Typeface.MONOSPACE,Typeface.NORMAL);sub.setLetterSpacing(.18f);center(sub);add(stack,sub,10);
        View bar=new View(this);GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0x605484A0,BLUE});gradient.setCornerRadius(d(2));bar.setBackground(gradient);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(d(128),d(3));bp.topMargin=d(19);stack.addView(bar,bp);
        LinearLayout footer=col();TextView f1=text("SOVEREIGN  /  FIELD & LIFE",10,GRAY,false);f1.setTypeface(Typeface.MONOSPACE);f1.setLetterSpacing(.18f);center(f1);add(footer,f1,0);TextView f2=text("Developed by 심재훈",12,GRAY,false);center(f2);add(footer,f2,3);FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);fp.bottomMargin=d(24);intro.addView(footer,fp);
        animator=ValueAnimator.ofFloat(0,1);animator.setDuration(850);animator.setInterpolator(new DecelerateInterpolator());animator.addUpdateListener(a->{float v=(float)a.getAnimatedValue();ring.progress=v;ring.invalidate();brand.setScaleX(.87f+.13f*v);brand.setScaleY(.87f+.13f*v);title.setAlpha(.2f+.8f*v);sub.setAlpha(.2f+.8f*v);bar.setScaleX(.07f+.93f*v);});animator.start();handler.postDelayed(this::dismissIntro,1250);
    }
    private void dismissIntro(){if(intro==null)return;FrameLayout view=intro;intro=null;if(animator!=null)animator.cancel();view.animate().alpha(0).setDuration(200).withEndAction(()->root.removeView(view)).start();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(animator!=null)animator.cancel();super.onDestroy();}
    private final class Ring extends View {float progress;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Ring(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-d(1);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));p.setColor(LINE);c.drawCircle(x,y,r,p);p.setColor(0x33005486);p.setPathEffect(new DashPathEffect(new float[]{d(3),d(7)},0));c.drawCircle(x,y,r-d(19),p);p.setPathEffect(null);p.setStrokeWidth(d(2));p.setStrokeCap(Paint.Cap.ROUND);float ar=r-d(10);SweepGradient g=new SweepGradient(x,y,new int[]{0x20005486,BLUE,0x88005486,0x20005486},null);Matrix m=new Matrix();m.setRotate(-90+180*progress,x,y);g.setLocalMatrix(m);p.setShader(g);c.drawArc(x-ar,y-ar,x+ar,y+ar,-90+180*progress,220,false,p);p.setShader(null);}
    }
}
