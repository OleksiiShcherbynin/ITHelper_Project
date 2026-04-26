package sk.fiit.ithelper.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/**
 * Utility class for creating UI elements.
 */
public class UiUtils {
    private UiUtils() {
    }

    /**
     * Creates a text button style with a solid color background.
     *
     * @param font  the font
     * @param color the background color
     * @return the text button style
     */
    public static TextButton.TextButtonStyle createButtonStyle(BitmapFont font, Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.up = new TextureRegionDrawable(texture);
        style.fontColor = Color.BLACK;
        style.overFontColor = Color.DARK_GRAY;
        
        return style;
    }

    /**
     * Formats time from seconds to MM:SS string.
     *
     * @param totalSeconds the total seconds
     * @return the string
     */
    public static String formatTime(float totalSeconds) {
        int minutes = (int) (totalSeconds / 60);
        int seconds = (int) (totalSeconds % 60);
        return String.format("%02d:%02d", minutes, seconds);
    }
}
