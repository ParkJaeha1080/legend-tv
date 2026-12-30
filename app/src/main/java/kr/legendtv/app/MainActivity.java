package kr.legendtv.app;

import android.app.*;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import java.util.*;

public class MainActivity extends AppCompatActivity {
    private final int bg = Color.rgb(16,16,26), panel = Color.rgb(29,27,43), accent = Color.rgb(182,156,255);
    private LinearLayout root, list;
    private PlayerView playerView;
    private ExoPlayer player;
    private final ArrayList<Channel> channels = new ArrayList<>();
    private static class Channel {
        String name, url;
        Channel(String n, String u) { name=n; url=u; }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        seed();
        buildUi();
    }
    private void seed() {
        channels.add(new Channel("KBS 1TV · 공식 홈페이지", "https://onair.kbs.co.kr/"));
        channels.add(new Channel("KBS 2TV · 공식 홈페이지", "https://onair.kbs.co.kr/"));
        channels.add(new Channel("MBC · 공식 홈페이지", "https://www.imbc.com/"));
        channels.add(new Channel("SBS · 공식 홈페이지", "https://www.sbs.co.kr/"));
        channels.add(new Channel("EBS · 공식 홈페이지", "https://www.ebs.co.kr/"));
        channels.add(new Channel("YTN · 공식 홈페이지", "https://www.ytn.co.kr/"));
    }
    private TextView text(String s, int size, int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private void buildUi() {
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,20,28,18); root.setBackgroundColor(bg); setContentView(root);
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand=text("ㄹㅈㄷ  TV",28,Color.WHITE); brand.setTypeface(null,1); top.addView(brand,new LinearLayout.LayoutParams(0,60,1));
        TextView tag=text("LIVE · YOUR SCREEN",12,accent); top.addView(tag); root.addView(top);
        LinearLayout body=new LinearLayout(this); body.setOrientation(LinearLayout.HORIZONTAL); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1); bp.topMargin=14; root.addView(body,bp);
        LinearLayout left=new LinearLayout(this); left.setOrientation(LinearLayout.VERTICAL); left.setPadding(16,14,16,14); left.setBackgroundColor(panel);
        body.addView(left,new LinearLayout.LayoutParams(290,-1));
        TextView heading=text("채널",20,Color.WHITE); heading.setTypeface(null,1); left.addView(heading);
        list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); left.addView(list);
        ScrollView scroll=new ScrollView(this); scroll.addView(list); left.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Button add=new Button(this); add.setText("＋  재생목록 추가"); add.setOnClickListener(v->addPlaylist()); left.addView(add);
        LinearLayout right=new LinearLayout(this); right.setOrientation(LinearLayout.VERTICAL); right.setPadding(22,18,22,18); right.setBackgroundColor(Color.rgb(23,22,34));
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,-1,1); rp.leftMargin=14; body.addView(right,rp);
        TextView title=text("시청할 채널을 선택하세요",24,Color.WHITE); title.setTypeface(null,1); right.addView(title);
        TextView info=text("공식 홈페이지 또는 사용 권한이 있는 M3U/M3U8 주소를 재생할 수 있어요.",14,Color.LTGRAY); right.addView(info);
        playerView=new PlayerView(this); playerView.setUseController(true); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,0,1); pp.topMargin=14; right.addView(playerView,pp);
        renderChannels();
    }
    private void renderChannels() {
        list.removeAllViews();
        for (int i=0;i<channels.size();i++) {
            final Channel c=channels.get(i);
            TextView item=text("▶   "+c.name,15,Color.WHITE); item.setPadding(10,14,8,14); item.setFocusable(true); item.setBackgroundColor(Color.TRANSPARENT);
            item.setOnClickListener(v->play(c)); list.addView(item,new LinearLayout.LayoutParams(-1,-2));
        }
    }
    private void play(Channel c) {
        if (c.url.startsWith("http") && (c.url.endsWith(".m3u8") || c.url.endsWith(".mp4"))) {
            try {
                if (player!=null) player.release();
                player=new ExoPlayer.Builder(this).build(); playerView.setPlayer(player);
                player.setMediaItem(MediaItem.fromUri(c.url)); player.prepare(); player.play();
            } catch(Exception e) { toast("재생할 수 없는 주소입니다."); }
        } else {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(c.url))); }
            catch(Exception e) { toast("브라우저를 열 수 없습니다."); }
        }
    }
    private void addPlaylist() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("https://example.com/playlist.m3u");
        new AlertDialog.Builder(this).setTitle("재생목록 URL").setView(input)
            .setNegativeButton("취소",null).setPositiveButton("추가",(d,w)->loadPlaylist(input.getText().toString().trim())).show();
    }
    private void loadPlaylist(String url) {
        if (!url.startsWith("https://")) { toast("HTTPS 주소만 지원합니다."); return; }
        new Thread(()->{
            try {
                java.net.HttpURLConnection con=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
                con.setConnectTimeout(8000); con.setReadTimeout(8000);
                Scanner sc=new Scanner(con.getInputStream(),"UTF-8"); String name="채널"; ArrayList<Channel> found=new ArrayList<>();
                while(sc.hasNextLine()) {
                    String line=sc.nextLine().trim();
                    if(line.startsWith("#EXTINF")) { int comma=line.indexOf(','); name=comma>=0?line.substring(comma+1).trim():"채널"; }
                    else if(!line.isEmpty() && !line.startsWith("#")) { found.add(new Channel(name,line)); }
                }
                sc.close(); con.disconnect();
                runOnUiThread(()->{ channels.addAll(found); renderChannels(); toast(found.size()+"개 채널을 추가했어요."); });
            } catch(Exception e) { runOnUiThread(()->toast("재생목록을 불러오지 못했습니다.")); }
        }).start();
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    @Override public boolean onKeyDown(int key, android.view.KeyEvent event) {
        if(key==android.view.KeyEvent.KEYCODE_BACK) { if(player!=null) player.pause(); return true; }
        return super.onKeyDown(key,event);
    }
    @Override protected void onDestroy() { if(player!=null) player.release(); super.onDestroy(); }
}
