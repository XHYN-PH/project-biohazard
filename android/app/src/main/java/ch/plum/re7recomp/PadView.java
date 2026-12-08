package ch.plum.re7recomp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.util.SparseArray;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;

/**
 * RE Engine (2017) touch gamepad overlay driving XInput pad 0 (Left Stick + Right Stick + D-Pad +
 * A/B/X/Y/LB/RB/LT/RT/LS/RS/Map/Start) + empty-screen drag look + Android Pointer Capture for hardware mice.
 */
public class PadView extends View {
    static final int DPAD_UP = 0x1, DPAD_DOWN = 0x2, DPAD_LEFT = 0x4, DPAD_RIGHT = 0x8;
    static final int START = 0x10, BACK = 0x20, LS = 0x40, RS = 0x80, LB = 0x100, RB = 0x200;
    static final int A = 0x1000, B = 0x2000, X = 0x4000, Y = 0x8000;
    static final int LT = 1 << 16, RT = 1 << 17;

    private static final class Btn {
        final String label; final int bits; final RectF r = new RectF(); final boolean round;
        Btn(String label, int bits, boolean round) { this.label = label; this.bits = bits; this.round = round; }
    }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG),
            text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Btn[] btns = {
        new Btn("A", A, true), new Btn("B", B, true), new Btn("X", X, true), new Btn("Y", Y, true),
        new Btn("LB", LB, false), new Btn("RB", RB, false), new Btn("LT", LT, false), new Btn("RT", RT, false),
        new Btn("Map", BACK, false), new Btn("Start", START, false),
        new Btn("LS", LS, true), new Btn("RS", RS, true),
        new Btn("↑", DPAD_UP, false), new Btn("↓", DPAD_DOWN, false),
        new Btn("←", DPAD_LEFT, false), new Btn("→", DPAD_RIGHT, false),
    };
    private final RectF toggle = new RectF();
    private boolean shown;
    private View gameSurface;
    private float lookX, lookY;
    private int lastMouseBtns;

    void setGameSurface(View v) { this.gameSurface = v; }
    static final float LOOK_GAIN = 1.0f;
    private final SparseArray<Integer> owner = new SparseArray<>();
    private float stickCx, stickCy, stickR;
    private float rStickCx, rStickCy, rStickR;
    private float lx, ly, rx, ry, rsX0, rsY0;
    private long rsT0;
    private boolean rsMoved;
    private int held;

    private static boolean hasHardwareGamepad() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null) continue;
            int src = d.getSources();
            if ((src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasHardwareMouse() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null) continue;
            int src = d.getSources();
            if ((src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK)
                continue;
            if ((src & InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
                    || (src & InputDevice.SOURCE_MOUSE_RELATIVE) == InputDevice.SOURCE_MOUSE_RELATIVE) {
                return true;
            }
        }
        return false;
    }

    public void hideForGamepad() {
        if (shown) {
            shown = false;
            release();
            invalidate();
        }
    }

    public void ensureMouseCapture() {
        if (Build.VERSION.SDK_INT >= 26 && gameSurface != null) {
            if (!gameSurface.hasFocus()) gameSurface.requestFocus();
            if (!gameSurface.hasPointerCapture()) gameSurface.requestPointerCapture();
        }
    }

    public PadView(Context c, String touchMode) {
        super(c);
        /* Keep PadView non-focusable so SDLSurface always retains Android focus for external gamepads & keyboards. */
        setFocusable(false);
        setFocusableInTouchMode(false);
        if ("on".equals(touchMode)) shown = true;
        else if ("off".equals(touchMode)) shown = false;
        else shown = !hasHardwareGamepad();
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(3f);
        stroke.setColor(Color.argb(170, 255, 255, 255));
        text.setColor(Color.argb(225, 255, 255, 255));
        text.setTextAlign(Paint.Align.CENTER);
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        float u = Math.min(w, h) / 12f;
        /* Left analog stick */
        stickR = u * 1.55f; stickCx = u * 2.3f; stickCy = h - u * 2.5f;
        /* Right analog stick (camera / aiming) positioned cleanly left of A/B/X/Y with no overlap */
        rStickR = u * 1.45f; rStickCx = w - u * 5.9f; rStickCy = h - u * 2.35f;
        /* Face buttons (A/B/X/Y) shifted slightly up so Right Stick has generous thumb clearance */
        float cx = w - u * 2.4f, cy = h - u * 4.1f, b = u * 0.68f, d = u * 1.15f;
        btns[0].r.set(cx - b, cy + d - b, cx + b, cy + d + b);   // A bottom
        btns[1].r.set(cx + d - b, cy - b, cx + d + b, cy + b);   // B right
        btns[2].r.set(cx - d - b, cy - b, cx - d + b, cy + b);   // X left
        btns[3].r.set(cx - b, cy - d - b, cx + b, cy - d + b);   // Y top
        float sw = u * 2.1f, sh = u * 0.9f;
        btns[4].r.set(u * 0.5f, h - u * 7.5f, u * 0.5f + sw, h - u * 7.5f + sh);         // LB
        btns[6].r.set(u * 0.5f, h - u * 8.7f, u * 0.5f + sw, h - u * 8.7f + sh);         // LT (Aim)
        btns[5].r.set(w - u * 0.5f - sw, h - u * 7.5f, w - u * 0.5f, h - u * 7.5f + sh); // RB
        btns[7].r.set(w - u * 0.5f - sw, h - u * 8.7f, w - u * 0.5f, h - u * 8.7f + sh); // RT (Fire)
        btns[8].r.set(w / 2f - u * 2.5f, u * 0.4f, w / 2f - u * 0.35f, u * 1.2f);        // Back (Map)
        btns[9].r.set(w / 2f + u * 0.35f, u * 0.4f, w / 2f + u * 2.5f, u * 1.2f);        // Start
        float sb = u * 0.50f;
        btns[10].r.set(stickCx + stickR * 1.25f - sb, stickCy + stickR * 0.85f - sb,
                       stickCx + stickR * 1.25f + sb, stickCy + stickR * 0.85f + sb);     // LS
        btns[11].r.set(rStickCx - rStickR * 1.25f - sb, rStickCy + rStickR * 0.85f - sb,
                       rStickCx - rStickR * 1.25f + sb, rStickCy + rStickR * 0.85f + sb); // RS
        /* D-Pad (Quick Weapon Slots) right of Left Stick */
        float dcx = stickCx + u * 3.1f, dcy = h - u * 4.7f, db = u * 0.46f, dd = u * 1.02f;
        btns[12].r.set(dcx - db, dcy - dd - db, dcx + db, dcy - dd + db); // Up
        btns[13].r.set(dcx - db, dcy + dd - db, dcx + db, dcy + dd + db); // Down
        btns[14].r.set(dcx - dd - db, dcy - db, dcx - dd + db, dcy + db); // Left
        btns[15].r.set(dcx + dd - db, dcy - db, dcx + dd + db, dcy + db); // Right
        toggle.set(w - u * 2.0f, u * 0.4f, w - u * 0.4f, u * 1.2f);
        text.setTextSize(u * 0.40f);
    }

    @Override protected void onDraw(Canvas cv) {
        fill.setColor(Color.argb(95, 0, 0, 0));
        cv.drawRoundRect(toggle, 12, 12, fill);
        cv.drawRoundRect(toggle, 12, 12, stroke);
        cv.drawText(shown ? "Pad ✕" : "Pad", toggle.centerX(), toggle.centerY() + text.getTextSize() / 3, text);
        if (!shown) return;

        /* Left Stick */
        fill.setColor(Color.argb(58, 255, 255, 255));
        cv.drawCircle(stickCx, stickCy, stickR, fill);
        cv.drawCircle(stickCx, stickCy, stickR, stroke);
        float lkx = stickCx + lx * stickR, lky = stickCy - ly * stickR;
        fill.setColor(Color.argb(145, 255, 255, 255));
        cv.drawCircle(lkx, lky, stickR * 0.4f, fill);
        cv.drawText("L", lkx, lky + text.getTextSize() / 3, text);

        /* Right Stick */
        fill.setColor(Color.argb(58, 255, 255, 255));
        cv.drawCircle(rStickCx, rStickCy, rStickR, fill);
        cv.drawCircle(rStickCx, rStickCy, rStickR, stroke);
        float rkx = rStickCx + rx * rStickR, rky = rStickCy - ry * rStickR;
        fill.setColor(Color.argb(145, 255, 255, 255));
        cv.drawCircle(rkx, rky, rStickR * 0.4f, fill);
        cv.drawText("R", rkx, rky + text.getTextSize() / 3, text);

        for (Btn b : btns) {
            boolean down = (held & b.bits) != 0;
            fill.setColor(down ? Color.argb(175, 218, 56, 58) : Color.argb(75, 0, 0, 0));
            if (b.round) { cv.drawOval(b.r, fill); cv.drawOval(b.r, stroke); }
            else { cv.drawRoundRect(b.r, 14, 14, fill); cv.drawRoundRect(b.r, 14, 14, stroke); }
            cv.drawText(b.label, b.r.centerX(), b.r.centerY() + text.getTextSize() / 3, text);
        }
    }

    private int hit(float x, float y) {
        if (toggle.contains(x, y)) return -3;
        if (!shown) return -2;
        float dx = x - stickCx, dy = y - stickCy;
        if (dx * dx + dy * dy < stickR * stickR * 1.9f) return -1;
        float rdx = x - rStickCx, rdy = y - rStickCy;
        if (rdx * rdx + rdy * rdy < rStickR * rStickR * 1.9f) return -4;
        for (int i = 0; i < btns.length; i++) {
            RectF r = new RectF(btns[i].r);
            r.inset(-r.width() * 0.14f, -r.height() * 0.14f);
            if (r.contains(x, y)) return i;
        }
        return -2;
    }

    private static boolean isMouseEvent(MotionEvent e) {
        int src = e.getSource();
        if ((src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK)
            return false;
        if ((src & InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
                || (src & InputDevice.SOURCE_MOUSE_RELATIVE) == InputDevice.SOURCE_MOUSE_RELATIVE)
            return true;
        return e.getPointerCount() > 0 && e.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE;
    }

    private void syncMouseButtons(int cur) {
        int diff = cur ^ lastMouseBtns;
        if (diff == 0) return;
        lastMouseBtns = cur;
        if ((diff & MotionEvent.BUTTON_PRIMARY) != 0)
            Re7Activity.nativeMouseButton(1, (cur & MotionEvent.BUTTON_PRIMARY) != 0);
        if ((diff & MotionEvent.BUTTON_SECONDARY) != 0)
            Re7Activity.nativeMouseButton(2, (cur & MotionEvent.BUTTON_SECONDARY) != 0);
        if ((diff & MotionEvent.BUTTON_TERTIARY) != 0)
            Re7Activity.nativeMouseButton(3, (cur & MotionEvent.BUTTON_TERTIARY) != 0);
        if ((diff & MotionEvent.BUTTON_BACK) != 0)
            Re7Activity.nativeMouseButton(4, (cur & MotionEvent.BUTTON_BACK) != 0);
        if ((diff & MotionEvent.BUTTON_FORWARD) != 0)
            Re7Activity.nativeMouseButton(5, (cur & MotionEvent.BUTTON_FORWARD) != 0);
    }

    public boolean handleCapturedPointerEvent(MotionEvent e) {
        int a = e.getActionMasked();
        switch (a) {
        case MotionEvent.ACTION_MOVE:
        case MotionEvent.ACTION_HOVER_MOVE: {
            float dx = e.getX(), dy = e.getY();
            if (dx != 0f || dy != 0f) Re7Activity.nativeMouseMove(dx, dy, true);
            syncMouseButtons(e.getButtonState());
            return true;
        }
        case MotionEvent.ACTION_BUTTON_PRESS:
        case MotionEvent.ACTION_BUTTON_RELEASE:
        case MotionEvent.ACTION_DOWN:
        case MotionEvent.ACTION_UP: {
            syncMouseButtons(e.getButtonState());
            return true;
        }
        case MotionEvent.ACTION_SCROLL: {
            float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);
            if (v != 0f) Re7Activity.nativeMouseWheel(Math.round(v * 120f));
            return true;
        }
        default:
            syncMouseButtons(e.getButtonState());
            return true;
        }
    }

    @Override public boolean onGenericMotionEvent(MotionEvent e) {
        if (isMouseEvent(e)) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_HOVER_MOVE) {
                float nx, ny;
                if (gameSurface != null && gameSurface.getWidth() > 0 && gameSurface.getHeight() > 0) {
                    nx = Math.max(0f, Math.min(1f, (e.getX() - gameSurface.getX()) / gameSurface.getWidth()));
                    ny = Math.max(0f, Math.min(1f, (e.getY() - gameSurface.getY()) / gameSurface.getHeight()));
                } else {
                    nx = e.getX() / Math.max(1, getWidth());
                    ny = e.getY() / Math.max(1, getHeight());
                }
                Re7Activity.nativeMouseMove(nx, ny, false);
                return true;
            }
            if (a == MotionEvent.ACTION_SCROLL) {
                float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);
                if (v != 0f) Re7Activity.nativeMouseWheel(Math.round(v * 120f));
                return true;
            }
            if (a == MotionEvent.ACTION_BUTTON_PRESS || a == MotionEvent.ACTION_BUTTON_RELEASE) {
                if (a == MotionEvent.ACTION_BUTTON_PRESS) ensureMouseCapture();
                syncMouseButtons(e.getButtonState());
                return true;
            }
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (isMouseEvent(e)) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                if (toggle.contains(e.getX(), e.getY())) {
                    shown = !shown; release(); invalidate(); return true;
                }
                ensureMouseCapture();
            }
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_UP
                    || a == MotionEvent.ACTION_BUTTON_PRESS || a == MotionEvent.ACTION_BUTTON_RELEASE) {
                int bs = e.getButtonState();
                if (a == MotionEvent.ACTION_DOWN && bs == 0) bs = MotionEvent.BUTTON_PRIMARY;
                syncMouseButtons(bs);
            } else if (a == MotionEvent.ACTION_MOVE) {
                float nx = e.getX() / Math.max(1, getWidth());
                float ny = e.getY() / Math.max(1, getHeight());
                Re7Activity.nativeMouseMove(nx, ny, false);
                syncMouseButtons(e.getButtonState());
            } else if (a == MotionEvent.ACTION_CANCEL) {
                syncMouseButtons(0);
            }
            return true;
        }

        int a = e.getActionMasked(), idx = e.getActionIndex(), id = e.getPointerId(idx);
        switch (a) {
        case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_POINTER_DOWN: {
            int h = hit(e.getX(idx), e.getY(idx));
            if (h == -3) { shown = !shown; release(); invalidate(); return true; }
            owner.put(id, h);
            if (h == -2) { rsX0 = lookX = e.getX(idx); rsY0 = lookY = e.getY(idx); rsT0 = e.getEventTime(); rsMoved = false; }
            if (h >= 0) { held |= btns[h].bits; send(); }
            move(e);
            return true;
        }
        case MotionEvent.ACTION_MOVE:
            move(e);
            return true;
        case MotionEvent.ACTION_UP: case MotionEvent.ACTION_POINTER_UP: case MotionEvent.ACTION_CANCEL: {
            Integer h = owner.get(id);
            owner.remove(id);
            if (a == MotionEvent.ACTION_CANCEL || a == MotionEvent.ACTION_UP) owner.clear();
            if (h != null) {
                if (h == -1) { lx = 0; ly = 0; }
                if (h == -4) { rx = 0; ry = 0; }
                if (h == -2) {
                    if (!rsMoved && e.getEventTime() - rsT0 < 300) {
                        float tx = e.getX(idx), ty = e.getY(idx);
                        float nx, ny;
                        if (gameSurface != null && gameSurface.getWidth() > 0 && gameSurface.getHeight() > 0) {
                            nx = Math.max(0f, Math.min(1f, (tx - gameSurface.getX()) / gameSurface.getWidth()));
                            ny = Math.max(0f, Math.min(1f, (ty - gameSurface.getY()) / gameSurface.getHeight()));
                        } else {
                            nx = tx / Math.max(1, getWidth());
                            ny = ty / Math.max(1, getHeight());
                        }
                        Re7Activity.nativeTap(nx, ny);
                    }
                }
                if (h >= 0) held &= ~btns[h].bits;
            }
            if (owner.size() == 0) { held = 0; lx = ly = rx = ry = 0; }
            send();
            return true;
        }
        }
        return true;
    }

    private void move(MotionEvent e) {
        boolean padChanged = false;
        for (int i = 0; i < e.getPointerCount(); i++) {
            Integer h = owner.get(e.getPointerId(i));
            if (h == null) continue;
            float x = e.getX(i), y = e.getY(i);
            if (h == -1) {
                float dx = (x - stickCx) / stickR, dy = (y - stickCy) / stickR, m = (float) Math.hypot(dx, dy);
                if (m > 1) { dx /= m; dy /= m; }
                if (dx != lx || -dy != ly) { lx = dx; ly = -dy; padChanged = true; }
            } else if (h == -4) {
                float dx = (x - rStickCx) / rStickR, dy = (y - rStickCy) / rStickR, m = (float) Math.hypot(dx, dy);
                if (m > 1) { dx /= m; dy /= m; }
                if (dx != rx || -dy != ry) { rx = dx; ry = -dy; padChanged = true; }
            } else if (h == -2) {
                if (Math.hypot(x - rsX0, y - rsY0) > Math.max(stickR * 0.15f, 12f)) rsMoved = true;
                if (rsMoved) Re7Activity.nativeLook((x - lookX) * LOOK_GAIN / getWidth(), (y - lookY) * LOOK_GAIN / getHeight());
                lookX = x; lookY = y;
            }
        }
        if (padChanged) send();
    }

    private void release() { owner.clear(); held = 0; lx = ly = rx = ry = 0; send(); }

    private void send() {
        Re7Activity.nativeSetPad(held & 0xFFFF, (held & LT) != 0 ? 255 : 0, (held & RT) != 0 ? 255 : 0,
                (int) (lx * 32767), (int) (ly * 32767), (int) (rx * 32767), (int) (ry * 32767));
        invalidate();
    }
}
