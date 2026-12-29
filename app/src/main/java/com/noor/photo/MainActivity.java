package com.noor.photo;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int PICK=101;
    private ImageView preview;
    private Bitmap original, edited;
    private TextView status;
    private final int BG=Color.rgb(13,16,25), PANEL=Color.rgb(25,30,43), ACC=Color.rgb(151,116,255);
    private final String[] filters={"أصلي","نقي","الجودة","شروق الشمس","متجر كتب","هاواي","ساطع","ليلي","بورتريه"};
    @Override public void onCreate(Bundle b){super.onCreate(b); buildUI();}
    private void buildUI(){
        LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(18,20,18,12); page.setBackgroundColor(BG);
        TextView title=new TextView(this); title.setText("NOOR  |  استوديو الصور"); title.setTextColor(Color.WHITE); title.setTextSize(23); title.setGravity(Gravity.CENTER); title.setTypeface(null,1); page.addView(title);
        TextView sub=new TextView(this); sub.setText("تحرير احترافي يعمل دون إنترنت"); sub.setTextColor(0xffaeb5c7); sub.setGravity(Gravity.CENTER); sub.setPadding(0,5,0,14); page.addView(sub);
        preview=new ImageView(this); preview.setBackgroundColor(PANEL); preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,0,1); ip.bottomMargin=12; page.addView(preview,ip);
        status=new TextView(this); status.setText("اختر صورة للبدء — المعالجة محلية على الهاتف"); status.setTextColor(0xffc7cce0); status.setGravity(Gravity.CENTER); status.setPadding(4,8,4,8); page.addView(status);
        Button pick=button("＋  اختيار صورة"); pick.setOnClickListener(v->pickImage()); page.addView(pick);
        TextView fl=new TextView(this); fl.setText("الفلاتر والتأثيرات"); fl.setTextColor(Color.WHITE); fl.setTextSize(16); fl.setTypeface(null,1); fl.setPadding(0,12,0,6); page.addView(fl);
        HorizontalScrollView hsv=new HorizontalScrollView(this); LinearLayout row=new LinearLayout(this);
        for(String f:filters){Button x=button(f); x.setOnClickListener(v->apply(f)); row.addView(x);}
        hsv.addView(row); page.addView(hsv);
        LinearLayout tools=new LinearLayout(this);
        String[] names={"تحسين تلقائي","تنقية البشرة","إضاءة","حفظ في المعرض"};
        for(int i=0;i<names.length;i++){final int n=i; Button x=button(names[i]); x.setTextSize(11); x.setOnClickListener(v->{if(n==0)auto();else if(n==1)skin();else if(n==2)light();else save();}); tools.addView(x,new LinearLayout.LayoutParams(0,-2,1));}
        page.addView(tools); setContentView(page);
    }
    private Button button(String s){Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setTextSize(12); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL)); return b;}
    private void pickImage(){Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(Intent.createChooser(i,"اختر صورة"),PICK);}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK&&c==RESULT_OK&&d!=null){try(InputStream in=getContentResolver().openInputStream(d.getData())){BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(InputStream q=getContentResolver().openInputStream(d.getData())){BitmapFactory.decodeStream(q,null,o);}o.inSampleSize=Math.max(1,Math.min(o.outWidth/1800,o.outHeight/1800));o.inJustDecodeBounds=false;original=BitmapFactory.decodeStream(in,null,o);edited=original.copy(Bitmap.Config.ARGB_8888,true);show();status.setText("تم تحميل الصورة — اختر أداة أو فلتر");}catch(Exception e){status.setText("تعذر فتح الصورة: "+e.getMessage());}}}
    private void show(){if(edited!=null)preview.setImageBitmap(edited);}
    private void apply(String f){if(original==null){hint();return;} if(f.equals("أصلي")){edited=original.copy(Bitmap.Config.ARGB_8888,true);}else{float sat=1,con=1,bright=0,warm=0;switch(f){case "نقي":sat=0.92f;con=1.12f;bright=5;break;case "الجودة":sat=1.08f;con=1.18f;bright=3;break;case "شروق الشمس":sat=1.18f;warm=18;bright=8;break;case "متجر كتب":sat=.72f;warm=9;con=1.08f;break;case "هاواي":sat=1.3f;warm=-7;bright=7;break;case "ساطع":sat=1.12f;bright=22;con=1.05f;break;case "ليلي":sat=1.12f;bright=17;con=1.12f;break;case "بورتريه":sat=1.04f;con=1.08f;bright=4;break;}edited=grade(original,sat,con,bright,warm);}show();status.setText("تم تطبيق فلتر "+f+" — يمكنك الحفظ");}
    private Bitmap grade(Bitmap src,float sat,float con,float bright,float warm){Bitmap out=Bitmap.createBitmap(src.getWidth(),src.getHeight(),Bitmap.Config.ARGB_8888);float[] m={.213f+.787f*sat,.715f-.715f*sat,.072f-.072f*sat,0,bright+warm,.213f-.213f*sat,.715f+.285f*sat,.072f-.072f*sat,0,bright,.213f-.213f*sat,.715f-.715f*sat,.072f+.928f*sat,0,bright-warm,0,0,0,1,0};ColorMatrix cm=new ColorMatrix(m);ColorMatrix c=new ColorMatrix();c.setScale(con,con,con,1);cm.postConcat(c);Canvas cv=new Canvas(out);Paint p=new Paint(3);p.setColorFilter(new ColorMatrixColorFilter(cm));cv.drawBitmap(src,0,0,p);return out;}
    private void auto(){if(original==null){hint();return;}edited=grade(original,1.08f,1.12f,8,0);show();status.setText("اكتمل التحسين التلقائي المحلي");}
    private void light(){if(original==null){hint();return;}edited=grade(original,1.04f,1.05f,18,0);show();status.setText("تم ضبط الإضاءة والتباين");}
    private void skin(){if(original==null){hint();return;} edited=soften(original);show();status.setText("تم تطبيق تنعيم خفيف للصورة؛ راجع النتيجة قبل الحفظ");}
    // Offline gentle smoothing approximation; not a face-aware AI model.
    private Bitmap soften(Bitmap src){int w=src.getWidth(),h=src.getHeight();Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);int[] px=new int[w*h];src.getPixels(px,0,w,0,0,w,h);int[] dst=px.clone();for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){int i=y*w+x, a=px[i];int r=Color.red(a)*4,g=Color.green(a)*4,b=Color.blue(a)*4;int[] ns={px[i-1],px[i+1],px[i-w],px[i+w]};for(int z:ns){r+=Color.red(z);g+=Color.green(z);b+=Color.blue(z);}dst[i]=Color.argb(Color.alpha(a),r/8,g/8,b/8);}out.setPixels(dst,0,w,0,0,w,h);return out;}
    private void save(){if(edited==null){hint();return;}try{String name="NOOR_"+System.currentTimeMillis()+".jpg";android.content.ContentValues v=new android.content.ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,name);v.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");if(Build.VERSION.SDK_INT>=29)v.put(MediaStore.Images.Media.RELATIVE_PATH,Environment.DIRECTORY_PICTURES+"/NoorStudio");Uri u=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);try(OutputStream o=getContentResolver().openOutputStream(u)){edited.compress(Bitmap.CompressFormat.JPEG,96,o);}status.setText("تم الحفظ في المعرض: Pictures/NoorStudio");}catch(Exception e){status.setText("فشل الحفظ: "+e.getMessage());}}
    private void hint(){Toast.makeText(this,"اختر صورة أولاً",Toast.LENGTH_SHORT).show();}
}
