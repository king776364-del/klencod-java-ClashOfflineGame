package com.example.clashofflinegame;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

public class ResourceManager {
    private Context context;
    private Bitmap treeBitmap;
    private Bitmap rockBitmap;

    public ResourceManager(Context context) {
        this.context = context;
        // تحميل الصور (تأكد من وضع صور tree.png و rock.png في مجلد drawable)
        treeBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.tree);
        rockBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.rock);
    }

    public Bitmap getTreeBitmap() { return treeBitmap; }
    public Bitmap getRockBitmap() { return rockBitmap; }
}
