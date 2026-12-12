package com.example.clashoffline;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** A self-contained, offline-first strategy village. */
public class MainActivity extends Activity {
    private GameState state;
    private GameView gameView;
    private TextView resourcesText, statusText, armyText;
    private long lastUiTick;
    private final String[] buildNames = {"Town Hall", "Gold Mine", "Elixir Collector", "Dark Drill", "Storage", "Camp", "Cannon", "Tower", "Wall"};
    private final String[] buildKeys = {"hall", "mine", "collector", "drill", "storage", "camp", "cannon", "tower", "wall"};
    private final int[] buildGold = {0, 700, 700, 1200, 850, 600, 1000, 1200, 80};
    private final int[] buildElixir = {0, 0, 250, 500, 250, 400, 250, 500, 0};

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        state = GameState.load(this);
        state.applyOfflineProduction();
        state.save(this);
        SoundManager.init();
        buildUi();
        refreshUi();
    }

    private void buildUi() {
        getWindow().setStatusBarColor(Color.rgb(21, 42, 57));
        getWindow().setNavigationBarColor(Color.rgb(18, 36, 50));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(22, 42, 53));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setPadding(dp(12), dp(8), dp(12), dp(8));
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackgroundColor(Color.rgb(25, 51, 64));
        TextView title = new TextView(this);
        title.setText("MYTHVALE  •  OUTPOST"); title.setTextColor(Color.WHITE); title.setTextSize(17); title.setTypeface(null, Typeface.BOLD);
        TextView identity = new TextView(this);
        identity.setText("PLAYER ID  " + state.playerId + "     •     Offline village"); identity.setTextColor(Color.rgb(192, 214, 219)); identity.setTextSize(12);
        identity.setOnClickListener(v -> profileDialog());
        resourcesText = new TextView(this); resourcesText.setTextColor(Color.rgb(255, 226, 153)); resourcesText.setTextSize(12); resourcesText.setPadding(0, dp(6), 0, 0);
        header.addView(title); header.addView(identity); header.addView(resourcesText);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        gameView = new GameView(this);
        root.addView(gameView, new LinearLayout.LayoutParams(-1, 0, 1f));

        statusText = new TextView(this);
        statusText.setText("Tap a structure to inspect. Drag to pan; pinch to zoom.");
        statusText.setTextColor(Color.WHITE); statusText.setTextSize(12); statusText.setPadding(dp(12), dp(6), dp(12), dp(6));
        statusText.setBackgroundColor(Color.rgb(28, 55, 66));
        root.addView(statusText, new LinearLayout.LayoutParams(-1, -2));

        HorizontalScrollView buildScroll = new HorizontalScrollView(this); buildScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout buildRow = new LinearLayout(this); buildRow.setPadding(dp(5), dp(5), dp(5), dp(5)); buildRow.setBackgroundColor(Color.rgb(33, 61, 71));
        for (int i = 0; i < buildNames.length; i++) {
            final int idx = i;
            Button b = button("＋ " + buildNames[i]);
            b.setOnClickListener(v -> { gameView.setBuildMode(buildKeys[idx], buildNames[idx], buildGold[idx], buildElixir[idx]); status("Place " + buildNames[idx] + " on an empty tile (" + buildGold[idx] + " gold, " + buildElixir[idx] + " elixir). Tap Cancel to exit."); });
            buildRow.addView(b, buttonParams());
        }
        buildScroll.addView(buildRow); root.addView(buildScroll, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout actions = new LinearLayout(this); actions.setPadding(dp(5), dp(2), dp(5), dp(5)); actions.setBackgroundColor(Color.rgb(22, 42, 53));
        Button recruit = button("Recruit"); recruit.setOnClickListener(v -> recruitDialog()); actions.addView(recruit, weightParams());
        Button raid = button("Offline Raid"); raid.setOnClickListener(v -> raid()); actions.addView(raid, weightParams());
        Button shop = button("Shop"); shop.setOnClickListener(v -> shopDialog()); actions.addView(shop, weightParams());
        Button cancel = button("Cancel"); cancel.setOnClickListener(v -> { gameView.clearBuildMode(); status("Placement cancelled. Tap a structure to inspect."); }); actions.addView(cancel, weightParams());
        root.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        armyText = new TextView(this); armyText.setTextColor(Color.rgb(186, 217, 212)); armyText.setTextSize(12); armyText.setGravity(Gravity.CENTER); armyText.setPadding(0, 0, 0, dp(5)); root.addView(armyText, new LinearLayout.LayoutParams(-1, -2));
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(11); b.setAllCaps(false); b.setMinHeight(dp(42)); b.setPadding(dp(8), 0, dp(8), 0); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(54, 91, 99))); return b;
    }
    private LinearLayout.LayoutParams buttonParams() { return new LinearLayout.LayoutParams(-2, dp(43)); }
    private LinearLayout.LayoutParams weightParams() { return new LinearLayout.LayoutParams(0, dp(48), 1f); }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private void status(String s) { statusText.setText(s); }

    private void refreshUi() {
        if (resourcesText != null) resourcesText.setText(String.format(Locale.US, "🪙 %s   ✨ %s   ◆ %s   💎 %s   🎟 UC %s", fmt(state.gold), fmt(state.elixir), fmt(state.dark), fmt(state.gems), fmt(state.shaddat)));
        if (armyText != null) armyText.setText("Garrison    ⚔ Warrior " + state.warriors + "    🏹 Archer " + state.archers + "    🪨 Giant " + state.giants);
        if (gameView != null) gameView.invalidate();
    }
    private String fmt(long n) { return String.format(Locale.US, "%,d", n); }

    private void profileDialog() {
        new AlertDialog.Builder(this).setTitle("Player profile · " + state.playerId)
                .setMessage(CloudIntegration.statusText() + " No account data leaves this device. Your 8-digit player ID is saved locally.")
                .setPositiveButton("Copy Player ID", (d,w) -> copyId())
                .setNeutralButton("Google Sign-In (disabled)", (d,w) -> toast("Google Sign-In is not configured. Offline guest play remains available."))
                .setNegativeButton("Close", null).show();
    }

    private void recruitDialog() {
        String[] options = {"Warrior  •  100 elixir", "Archer  •  150 elixir", "Giant  •  500 elixir"};
        new AlertDialog.Builder(this).setTitle("Recruit for your garrison").setItems(options, (d, which) -> {
            int cost = which == 0 ? 100 : which == 1 ? 150 : 500;
            if (state.elixir < cost) { toast("Not enough elixir."); return; }
            state.elixir -= cost;
            if (which == 0) state.warriors++; else if (which == 1) state.archers++; else state.giants++;
            state.save(this); refreshUi(); status("Troop recruited and ready for a local raid."); SoundManager.play();
        }).setNegativeButton("Close", null).show();
    }

    private void raid() {
        int troops = state.warriors + state.archers + state.giants;
        if (troops == 0) { new AlertDialog.Builder(this).setTitle("Scout the frontier").setMessage("Your garrison is empty. Recruit a Warrior, Archer, or Giant first. Raids are simulated locally; no network is used.").setPositiveButton("Recruit", (d,w) -> recruitDialog()).setNegativeButton("Later", null).show(); return; }
        JSONObject foe = pickOpponent();
        int baseStrength = 25 * state.warriors + 32 * state.archers + 80 * state.giants;
        int defense = foe.optInt("defense", 90);
        int damage = Math.max(8, Math.min(100, (int)(baseStrength * 100.0 / (baseStrength + defense)) + new Random().nextInt(16)));
        int goldReward = damage * (100 + new Random().nextInt(21));
        int elixirReward = damage * (70 + new Random().nextInt(16));
        int darkReward = damage >= 55 ? Math.max(0, damage - 45) * 4 : 0;
        int lost = Math.max(0, troops / 5 + (damage < 45 ? 1 : 0));
        int remain = lost;
        int take = Math.min(remain, state.warriors); state.warriors -= take; remain -= take;
        take = Math.min(remain, state.archers); state.archers -= take; remain -= take;
        take = Math.min(remain, state.giants); state.giants -= take;
        int shaddatReward = damage >= 50 ? 1 : 0;
        state.gold += goldReward; state.elixir += elixirReward; state.dark += darkReward; state.shaddat += shaddatReward;
        state.save(this); refreshUi(); SoundManager.play();
        String report = "Local battle against " + foe.optString("name", "Frontier Hamlet") + ".\n\nDamage dealt: " + damage + "%\nLoot: " + fmt(goldReward) + " gold, " + fmt(elixirReward) + " elixir" + (darkReward > 0 ? ", " + fmt(darkReward) + " dark essence" : "") + "\nShaddat bonus: " + shaddatReward + "\nTroops lost: " + lost + "\n\nThis is an offline simulation; no real opponent or payment was contacted.";
        new AlertDialog.Builder(this).setTitle("Raid report").setMessage(report).setPositiveButton("Continue", null).show();
        status("Raid complete — " + damage + "% damage. Rewards saved to this device.");
    }

    private JSONObject pickOpponent() {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(getAssets().open("opponents.json")))) {
            StringBuilder s = new StringBuilder(); String line; while ((line = r.readLine()) != null) s.append(line);
            JSONArray a = new JSONObject(s.toString()).optJSONArray("opponents");
            if (a != null && a.length() > 0) return a.getJSONObject(new Random().nextInt(a.length()));
        } catch (Exception ignored) { }
        JSONObject fallback = new JSONObject(); try { fallback.put("name", "Frontier Hamlet"); fallback.put("defense", 90); } catch (Exception ignored) {} return fallback;
    }

    private void shopDialog() {
        String[] amounts = {"$1 Shaddat bundle", "$2 Shaddat bundle", "$5 Shaddat bundle", "$10 Shaddat bundle"};
        new AlertDialog.Builder(this).setTitle("Support the Outpost").setMessage("Player ID: " + state.playerId + "\n\nThese are example price points only. Payments are not enabled in this offline project. Copy your ID to share it with a configured payment provider.")
                .setItems(amounts, (d, which) -> showPurchaseInfo(which)).setNeutralButton("Copy Player ID", (d,w) -> copyId())
                .setNegativeButton("Close", null).show();
    }
    private void showPurchaseInfo(int which) {
        final String[] labels = {"$1 Shaddat bundle", "$2 Shaddat bundle", "$5 Shaddat bundle", "$10 Shaddat bundle"};
        new AlertDialog.Builder(this).setTitle("Purchase handoff — " + labels[which]).setMessage("Player ID: " + state.playerId + "\n\nNo payment has been made. Configure the Jaib URL in res/values/strings.xml after receiving its official integration details. The app will only open the configured link; it cannot confirm or complete a payment.")
                .setPositiveButton("Copy ID", (d,w) -> copyId()).setNeutralButton("Open configured Jaib", (d,w) -> openJaib()).setNegativeButton("Cancel", null).show();
    }
    private void copyId() {
        ClipboardManager cm = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Player ID", state.playerId)); toast("Player ID copied: " + state.playerId);
    }
    private void openJaib() {
        String configured = getString(R.string.jaib_uri_template).trim();
        if (configured.isEmpty()) { jaibFallback("Jaib is not configured in this build."); return; }
        try {
            String url = configured.replace("{player_id}", Uri.encode(state.playerId));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            String pkg = getString(R.string.jaib_package).trim(); if (!pkg.isEmpty()) intent.setPackage(pkg);
            if (intent.resolveActivity(getPackageManager()) != null) startActivity(intent); else jaibFallback("No installed app can open the configured Jaib link.");
        } catch (Exception e) { jaibFallback("The configured Jaib link could not be opened."); }
    }
    private void jaibFallback(String reason) {
        copyId();
        new AlertDialog.Builder(this).setTitle("Manual Jaib handoff")
                .setMessage(reason + "\n\nYour Player ID " + state.playerId + " has been copied. If you choose to pay outside the game, enter the amount and put this ID in the transfer description. This app cannot verify a transfer or credit a purchase.")
                .setPositiveButton("Copy ID again", (d,w) -> copyId()).setNegativeButton("Close", null).show();
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override protected void onResume() { super.onResume(); if (state != null) { state.applyOfflineProduction(); refreshUi(); } }
    @Override protected void onPause() { if (state != null) state.save(this); super.onPause(); }

    private static final class Building {
        String type; int x, y;
        Building(String t, int px, int py) { type = t; x = px; y = py; }
    }

    private static final class GameState {
        long gold=5000, elixir=5000, dark=5000, gems=5000, shaddat=5000;
        int warriors=2, archers=2, giants=0;
        String playerId;
        long savedAt;
        final List<Building> buildings = new ArrayList<>();
        static GameState load(Context c) {
            android.content.SharedPreferences p = c.getSharedPreferences("village", MODE_PRIVATE);
            GameState s = new GameState();
            s.gold=p.getLong("gold",5000); s.elixir=p.getLong("elixir",5000); s.dark=p.getLong("dark",5000); s.gems=p.getLong("gems",5000); s.shaddat=p.getLong("shaddat",5000);
            s.warriors=p.getInt("warriors",2); s.archers=p.getInt("archers",2); s.giants=p.getInt("giants",0); s.playerId=p.getString("playerId", null);
            if (s.playerId == null) s.playerId=String.format(Locale.US,"%08d",10000000 + new Random().nextInt(90000000));
            try {
                JSONArray a = new JSONArray(p.getString("buildings", "[]"));
                for (int i=0;i<a.length();i++) { JSONObject o=a.getJSONObject(i); s.buildings.add(new Building(o.getString("type"),o.getInt("x"),o.getInt("y"))); }
            } catch (Exception ignored) { s.buildings.clear(); }
            if (s.buildings.isEmpty()) {
                s.buildings.add(new Building("hall",12,12)); s.buildings.add(new Building("mine",9,11)); s.buildings.add(new Building("collector",14,9)); s.buildings.add(new Building("camp",15,14)); s.buildings.add(new Building("cannon",10,15)); s.buildings.add(new Building("tower",17,12));
            }
            s.savedAt=p.getLong("savedAt",System.currentTimeMillis()); s.save(c); return s;
        }
        void applyOfflineProduction() {
            long now=System.currentTimeMillis(), elapsed=Math.max(0,Math.min(12*60*60*1000L,now-savedAt));
            int mines=0, collectors=0, drills=0;
            for (Building b:buildings) { if (b.type.equals("mine")) mines++; else if (b.type.equals("collector")) collectors++; else if (b.type.equals("drill")) drills++; }
            gold += Math.min(2000, elapsed/1000*mines); elixir += Math.min(2000, elapsed/1000*collectors); dark += Math.min(800, elapsed/1000*drills); savedAt=now;
        }
        void save(Context c) {
            JSONArray a=new JSONArray(); for(Building b:buildings) { JSONObject o=new JSONObject(); try{o.put("type",b.type);o.put("x",b.x);o.put("y",b.y);a.put(o);}catch(Exception ignored){} }
            c.getSharedPreferences("village",MODE_PRIVATE).edit().putLong("gold",gold).putLong("elixir",elixir).putLong("dark",dark).putLong("gems",gems).putLong("shaddat",shaddat).putInt("warriors",warriors).putInt("archers",archers).putInt("giants",giants).putString("playerId",playerId).putString("buildings",a.toString()).putLong("savedAt",savedAt == 0 ? System.currentTimeMillis() : savedAt).apply();
        }
    }

    private final class GameView extends View {
        private final Paint p = new Paint(3); private final ScaleGestureDetector scaler;
        private float zoom=.58f, panX=0, panY=0, downX,downY,lastX,lastY; private boolean moved;
        private String placingType="", placingName=""; private int placingGold,placingElixir;
        GameView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null); scaler=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){zoom=Math.max(.28f,Math.min(1.15f,zoom*d.getScaleFactor()));invalidate();return true;}}); setBackgroundColor(Color.rgb(32,57,61)); }
        void setBuildMode(String t,String n,int g,int e){placingType=t;placingName=n;placingGold=g;placingElixir=e;invalidate();}
        void clearBuildMode(){placingType="";invalidate();}
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float tw=36*zoom, th=19*zoom, ox=getWidth()/2f+panX, oy=getHeight()/2f-25*zoom+panY;
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(40,68,68)); c.drawRect(0,0,getWidth(),getHeight(),p);
            // Soft sunset sky / distant ridge.
            p.setColor(Color.rgb(49,78,78)); c.drawOval(-getWidth()*.2f,-getHeight()*.35f,getWidth()*1.2f,getHeight()*.5f,p);
            // 24x24 diamond tile field.
            for(int x=0;x<24;x++) for(int y=0;y<24;y++) {
                float sx=ox+(x-y)*tw/2f, sy=oy+(x+y-24)*th/2f;
                Path tile=new Path(); tile.moveTo(sx,sy-th/2);tile.lineTo(sx+tw/2,sy);tile.lineTo(sx,sy+th/2);tile.lineTo(sx-tw/2,sy);tile.close();
                p.setColor(((x+y)&1)==0?Color.rgb(108,156,92):Color.rgb(101,149,88)); c.drawPath(tile,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.7f);p.setColor(Color.argb(65,39,74,59));c.drawPath(tile,p);p.setStyle(Paint.Style.FILL);
                if ((x*7+y*13)%67==0) {p.setColor(Color.rgb(236,213,133));c.drawCircle(sx,sy,1.3f*zoom,p);}
            }
            // perimeter fence hints
            p.setColor(Color.argb(80,230,216,160)); p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2*zoom);
            Path border=new Path();float bx=ox,by=oy; border.moveTo(bx,by-12*th);border.lineTo(bx+12*tw,by);border.lineTo(bx,by+12*th);border.lineTo(bx-12*tw,by);border.close();c.drawPath(border,p);p.setStyle(Paint.Style.FILL);
            for (Building b:state.buildings) drawBuilding(c,b.x,b.y,b.type,ox,oy,tw,th,true);
            if (!placingType.isEmpty()) {p.setColor(Color.WHITE);p.setTextSize(12*getResources().getDisplayMetrics().density);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("PLACEMENT MODE · tap empty ground",dp(12),dp(22),p);}
        }
        private void drawBuilding(Canvas c,int x,int y,String type,float ox,float oy,float tw,float th,boolean label) {
            float sx=ox+(x-y)*tw/2f, sy=oy+(x+y-24)*th/2f; float unit=Math.max(.7f,zoom);
            p.setColor(Color.argb(65,15,27,26));c.drawOval(sx-16*unit,sy-3*unit,sx+17*unit,sy+7*unit,p);
            if(type.equals("wall")) {
                p.setColor(Color.rgb(184,173,137));Path w=new Path();w.moveTo(sx-9*unit,sy-9*unit);w.lineTo(sx,sy-14*unit);w.lineTo(sx+10*unit,sy-8*unit);w.lineTo(sx,sy-3*unit);w.close();c.drawPath(w,p);
            } else {
                int roof=type.equals("hall")?Color.rgb(199,83,73):type.equals("mine")?Color.rgb(220,164,63):type.equals("collector")?Color.rgb(86,178,205):type.equals("drill")?Color.rgb(133,82,160):type.equals("camp")?Color.rgb(207,115,76):type.equals("cannon")?Color.rgb(94,105,115):type.equals("tower")?Color.rgb(104,133,188):Color.rgb(116,142,98);
                p.setColor(Color.rgb(222,203,155));c.drawRoundRect(new RectF(sx-11*unit,sy-18*unit,sx+11*unit,sy+1*unit),3*unit,3*unit,p);
                p.setColor(roof);Path roofPath=new Path();roofPath.moveTo(sx-14*unit,sy-16*unit);roofPath.lineTo(sx,sy-27*unit);roofPath.lineTo(sx+14*unit,sy-16*unit);roofPath.close();c.drawPath(roofPath,p);
                p.setColor(Color.argb(170,37,54,54));c.drawRect(sx-2*unit,sy-10*unit,sx+3*unit,sy+1*unit,p);
                if(type.equals("tower")){p.setColor(Color.rgb(235,207,124));c.drawCircle(sx,sy-28*unit,3*unit,p);}
                if(type.equals("cannon")){p.setColor(Color.rgb(66,77,83));c.drawCircle(sx+8*unit,sy-11*unit,5*unit,p);}
                if(type.equals("mine")||type.equals("collector")||type.equals("drill")){p.setColor(Color.rgb(240,222,174));c.drawRect(sx-5*unit,sy-8*unit,sx+5*unit,sy-5*unit,p);}
            }
            if(label){String name=shortName(type);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(8.5f*getResources().getDisplayMetrics().density);p.setTextAlign(Paint.Align.CENTER);p.setColor(Color.WHITE);p.setShadowLayer(2,0,1,Color.BLACK);c.drawText(name,sx,sy+14*unit,p);p.clearShadowLayer();}
        }
        private String shortName(String t){if(t.equals("collector"))return "ELIXIR";if(t.equals("storage"))return "STORE";return t.toUpperCase(Locale.US);}
        @Override public boolean onTouchEvent(MotionEvent e) {
            scaler.onTouchEvent(e);
            switch(e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: downX=lastX=e.getX();downY=lastY=e.getY();moved=false;return true;
                case MotionEvent.ACTION_POINTER_DOWN: moved=true;return true;
                case MotionEvent.ACTION_MOVE:
                    if(e.getPointerCount()==1){float dx=e.getX()-lastX,dy=e.getY()-lastY;if(Math.abs(e.getX()-downX)+Math.abs(e.getY()-downY)>12)moved=true;if(moved){panX+=dx;panY+=dy;invalidate();}lastX=e.getX();lastY=e.getY();}return true;
                case MotionEvent.ACTION_UP:
                    if(!moved && e.getPointerCount()==1){int[] cell=cellAt(e.getX(),e.getY());handleTap(cell[0],cell[1]);}performClick();return true;
                default:return true;
            }
        }
        @Override public boolean performClick(){super.performClick();return true;}
        private int[] cellAt(float sx,float sy){float tw=36*zoom,th=19*zoom,ox=getWidth()/2f+panX,oy=getHeight()/2f-25*zoom+panY;float dX=(sx-ox)*2/tw,dY=(sy-oy)*2/th+24;return new int[]{Math.round((dX+dY)/2),Math.round((dY-dX)/2)};}
        private void handleTap(int x,int y){if(x<0||y<0||x>=24||y>=24){status("That tile is outside the village boundary.");return;}
            for(Building b:state.buildings)if(Math.abs(b.x-x)<=1&&Math.abs(b.y-y)<=1){status("Selected " + b.type.toUpperCase(Locale.US) + " at tile " + x + ", " + y + ". Production and defenses are local to this village.");SoundManager.play();return;}
            if(!placingType.isEmpty()){
                if(state.gold<placingGold||state.elixir<placingElixir){status("Not enough resources to place " + placingName + ".");return;}
                state.gold-=placingGold;state.elixir-=placingElixir;state.buildings.add(new Building(placingType,x,y));state.save(MainActivity.this);clearBuildMode();refreshUi();status(placingName+" placed at tile "+x+", "+y+".");SoundManager.play();return;
            }
            status("Empty tile " + x + ", " + y + ". Choose a structure above to place it here.");
        }
    }

    private static final class SoundManager {
        private static android.media.ToneGenerator tone;
        static void init(){try{tone=new android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,35);}catch(Exception ignored){tone=null;}}
        static void play(){try{if(tone!=null)tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP2,75);}catch(Exception ignored){}}
    }
}