package myvisual;

public enum Module {
    AUTO_SPRINT("Авто спринт", true),
    AUTO_JUMP("Авто прыжок", false),
    FULLBRIGHT("Ночное зрение", false),
    HUD("Водяной знак", true),
    COORDS("Координаты и BPS", true),
    LIST("Список функций", true),
    ARMOR("Броня", true),
    CROSSHAIR("Свой прицел", true),
    HIT("Частицы удара", true),
    FOG("Цветной туман", false),
    HALO("Нимб", false),
    WINGS("Крылья", false),
    TRAIL("След", false),
    CIRCLE("Круги прыжка", false),
    AMBIENT("Светлячки", false),
    TARGET("Target HUD", true),
    HAT("Китайская шляпа", false),
    ESP("Target ESP", false),
    EARS("Ушки", false),
    HORNS("Рожки", false),
    CAPE("Плащ", false);

    public static float fogDist = 48;

    public final String title;
    public boolean on;

    Module(String title, boolean on) {
        this.title = title;
        this.on = on;
    }

    public static int fogIndex = 0;
    public static int hudX = 5, hudY = 5, targetX = 200, targetY = 150;

    // общий цвет темы
    public static final int[] COLORS = {0x8877FF, 0xFF55AA, 0x33DDFF, 0x55FF88, 0xFFAA22, 0xFF4444};
    public static int colorIndex = 0;
    public static int color() { return COLORS[colorIndex]; }
}
