package fr.shardaria.nemaria.lib.gtnhcompat;

public class RGBColor {

    public int red;
    public int green;
    public int blue;

    public RGBColor(int red, int green, int blue) {
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public static RGBColor fromRGB(int rgb) {
        return new RGBColor((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
    }

    public int toIntRGB() {
        return ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
    }
}
