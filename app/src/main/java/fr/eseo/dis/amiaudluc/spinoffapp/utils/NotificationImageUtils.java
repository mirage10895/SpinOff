package fr.eseo.dis.amiaudluc.spinoffapp.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Prepares a serie poster for the notification surfaces.
 * <p>
 * A TMDB poster is portrait (2:3) while a notification big picture is roughly 2:1: posting the
 * raw poster makes the system crop it heavily. This helper draws the poster <em>entire</em> and
 * centred on a blurred, darkened copy of itself, so the notification keeps the whole artwork
 * whatever the target aspect ratio.
 * <p>
 * Single responsibility: bitmap composition for notifications. Downloading the poster and
 * posting the notification stay in {@link NotificationUtils}.
 */
public final class NotificationImageUtils {

    /**
     * Android renders the expanded big picture at roughly 2:1; a wider image gets cropped.
     */
    private static final int BIG_PICTURE_WIDTH = 1024;
    private static final int BIG_PICTURE_HEIGHT = 512;
    /**
     * Large icon of the collapsed notification; the system rounds it to a square.
     */
    private static final int LARGE_ICON_SIZE = 256;
    /**
     * Small gap kept around the poster so a slight system crop never clips the artwork.
     */
    private static final float FIT_MARGIN_RATIO = 0.04f;
    /**
     * The backdrop is downscaled to this ratio then stretched back: a cheap blur that needs no
     * RenderScript (deprecated) nor extra dependency.
     */
    private static final float BLUR_DOWNSCALE = 0.05f;
    /**
     * Darkens the backdrop so the poster stands out.
     */
    private static final int SCRIM_ALPHA = 110;

    private NotificationImageUtils() {
    }

    /**
     * Wide banner shown when the notification is expanded.
     */
    public static Bitmap buildBigPicture(Bitmap poster) {
        return fitOnBlurredBackdrop(poster, BIG_PICTURE_WIDTH, BIG_PICTURE_HEIGHT);
    }

    /**
     * Square thumbnail shown next to the title, collapsed or expanded.
     */
    public static Bitmap buildLargeIcon(Bitmap poster) {
        return fitOnBlurredBackdrop(poster, LARGE_ICON_SIZE, LARGE_ICON_SIZE);
    }

    private static Bitmap fitOnBlurredBackdrop(Bitmap poster, int width, int height) {
        Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        canvas.drawBitmap(blurredBackdrop(poster, width, height),
                null, new RectF(0, 0, width, height), filteringPaint());
        canvas.drawRect(0, 0, width, height, scrimPaint());
        canvas.drawBitmap(poster, null, fitInside(poster, width, height), filteringPaint());
        return output;
    }

    private static Bitmap blurredBackdrop(Bitmap poster, int width, int height) {
        int smallWidth = Math.max(1, Math.round(width * BLUR_DOWNSCALE));
        int smallHeight = Math.max(1, Math.round(height * BLUR_DOWNSCALE));
        Bitmap small = Bitmap.createBitmap(smallWidth, smallHeight, Bitmap.Config.ARGB_8888);
        new Canvas(small).drawBitmap(poster, null, cover(poster, smallWidth, smallHeight),
                filteringPaint());
        return small;
    }

    /**
     * Destination rect filling the whole surface: the poster is cropped here on purpose, it is
     * only the blurred backdrop.
     */
    private static RectF cover(Bitmap poster, int width, int height) {
        float scale = Math.max((float) width / poster.getWidth(),
                (float) height / poster.getHeight());
        return centredRect(poster.getWidth() * scale, poster.getHeight() * scale, width, height);
    }

    /**
     * Destination rect keeping the whole poster inside the surface, margins included.
     */
    private static RectF fitInside(Bitmap poster, int width, int height) {
        float maxWidth = width * (1f - 2f * FIT_MARGIN_RATIO);
        float maxHeight = height * (1f - 2f * FIT_MARGIN_RATIO);
        float scale = Math.min(maxWidth / poster.getWidth(), maxHeight / poster.getHeight());
        return centredRect(poster.getWidth() * scale, poster.getHeight() * scale, width, height);
    }

    private static RectF centredRect(float scaledWidth, float scaledHeight, int width, int height) {
        float left = (width - scaledWidth) / 2f;
        float top = (height - scaledHeight) / 2f;
        return new RectF(left, top, left + scaledWidth, top + scaledHeight);
    }

    private static Paint filteringPaint() {
        return new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    }

    private static Paint scrimPaint() {
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setAlpha(SCRIM_ALPHA);
        return paint;
    }
}
