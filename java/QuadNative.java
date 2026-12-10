package quad_native;

import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;

// Java force the MainActivity class to belong to a specially named package
// this package name is forced to be different for each app
// and Java do not have any way to specify a native symbol lookup name..
// To workaround this - all native callbakcks lives in QuadNative class
public class QuadNative {
    // belongs to MainActivity class
    public native static void activityOnCreate(Object activity);
    public native static void activityOnResume();
    public native static void activityOnPause();
    public native static void activityOnDestroy();

    // belongs to QuadSurface class
    public native static void surfaceOnSurfaceCreated(Surface surface);
    public native static void surfaceOnSurfaceDestroyed(Surface surface);
    public native static void surfaceOnTouch(int id, int phase, double time, float x, float y);
    public native static void surfaceOnSurfaceChanged(Surface surface, int width, int height);
    private native static void surfaceOnSurfaceSized(int viewWidth, int viewHeight, int bufferWidth, int bufferHeight);

    /** Sizes the producer buffers independently of SurfaceView layout and input. */
    public static final class SurfaceSizing {
        private final SurfaceView view;
        private float scale = 1f;
        private int fixedWidth, fixedHeight, bufferWidth, bufferHeight;

        public SurfaceSizing(SurfaceView view) {
            this.view = view;
            view.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b,
                        int oldL, int oldT, int oldR, int oldB) {
                    if (r - l != oldR - oldL || b - t != oldB - oldT) {
                        apply();
                        reportSize();
                    }
                }
            });
        }

        /** May be called from the rendering thread. SurfaceHolder sizing runs on the view thread. */
        public void requestScale(final float scale) {
            if (!(scale > 0f && scale <= 1f)) return;
            view.post(new Runnable() {
                @Override
                public void run() {
                    SurfaceSizing.this.scale = scale;
                    apply();
                }
            });
        }

        private void apply() {
            if (view.getWidth() <= 0 || view.getHeight() <= 0) return;
            SurfaceHolder holder = view.getHolder();
            if (scale == 1f) {
                if (fixedWidth != 0) {
                    fixedWidth = fixedHeight = 0;
                    holder.setSizeFromLayout();
                }
            } else {
                int w = Math.max(1, Math.round(view.getWidth() * scale));
                int h = Math.max(1, Math.round(view.getHeight() * scale));
                if (fixedWidth != w || fixedHeight != h) {
                    fixedWidth = w;
                    fixedHeight = h;
                    holder.setFixedSize(w, h);
                }
            }
        }

        public void surfaceChanged(int width, int height) {
            bufferWidth = width;
            bufferHeight = height;
            apply();
            reportSize();
        }

        private void reportSize() {
            if (bufferWidth > 0 && bufferHeight > 0 && view.getWidth() > 0 && view.getHeight() > 0) {
                surfaceOnSurfaceSized(view.getWidth(), view.getHeight(), bufferWidth, bufferHeight);
            }
        }

        public void surfaceDestroyed() {
            bufferWidth = bufferHeight = 0;
        }
    }

    public native static void surfaceOnKeyDown(int keycode);
    public native static void surfaceOnKeyUp(int keycode);
    public native static void surfaceOnCharacter(int character);
    public native static void surfaceOnImePreedit(String text, int cursor);
    public native static void surfaceOnImeCommit(String text);
    public native static void surfaceOnImeEnd();
}
