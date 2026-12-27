package craftville.core.recipes;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a page of the recipe viewer shows what. A machine with a window of its own is shown as a cut-out of that window;
 * one without gets tanks and slots around a picture of itself. Holds numbers only, so the server can check it too.
 */
public final class Screen {

    /** Where the contents of a slot or a tank go. */
    public static final class Area {
        public final int x, y, width, height;

        Area(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    /** From which side a moving picture fills up. */
    public enum From { LEFT, TOP, BOTTOM }

    /** An arrow or a flame that fills up while the machine works. The full picture is at u, v of the texture. */
    public static final class Moving {
        public final Area area;
        public final int u, v;
        public final From from;
        public final boolean onlyHeated;

        Moving(Area area, int u, int v, From from, boolean onlyHeated) {
            this.area = area;
            this.u = u;
            this.v = v;
            this.from = from;
            this.onlyHeated = onlyHeated;
        }
    }

    public static final int MAX_WIDTH = 160, HEIGHT = 64;
    private static final int SLOT = 18, ITEM = 16, TANK = 52, GAP = 4, MACHINE = 32, ARROW = 24, ITEM_ROWS = 3;

    /** The machine's window, or null for one that has none. */
    public final String texture;
    public final int u, v;
    /** The width of the cut-out alone. */
    public final int windowWidth;
    private final int height;
    private int width;
    public final List<Area> itemsIn = new ArrayList<>(), fluidsIn = new ArrayList<>(), itemsOut = new ArrayList<>(), fluidsOut = new ArrayList<>(), tools = new ArrayList<>();
    /** What the window does not have already and the page has to draw. */
    public final List<Area> frames = new ArrayList<>(), arrows = new ArrayList<>(), flames = new ArrayList<>();
    public final List<Moving> moving = new ArrayList<>();
    /** Where the machine itself is shown, or null. */
    public Area machine;

    private Screen(String texture, int u, int v, int width, int height) {
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.windowWidth = width;
        this.width = width;
        this.height = height;
    }

    /** A cut-out of a window. All places given afterwards are those of the machine's own window. */
    static Screen of(String texture, int u, int v, int width, int height) {
        return new Screen(texture, u, v, width, height);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean fits(MachineRecipe recipe) {
        return recipe.itemsIn.size() <= itemsIn.size() && recipe.fluidsIn.size() <= fluidsIn.size() && recipe.itemsOut.size() <= itemsOut.size()
                && recipe.fluidsOut.size() <= fluidsOut.size() && recipe.tools.size() <= tools.size() && width <= MAX_WIDTH && height <= HEIGHT;
    }

    private Area area(int x, int y, int width, int height) {
        return new Area(x - u, y - v, width, height);
    }

    Screen itemIn(int x, int y) {
        itemsIn.add(area(x, y, ITEM, ITEM));
        return this;
    }

    Screen itemOut(int x, int y) {
        itemsOut.add(area(x, y, ITEM, ITEM));
        return this;
    }

    Screen tool(int x, int y) {
        tools.add(area(x, y, ITEM, ITEM));
        return this;
    }

    Screen fluidIn(int x, int y, int width, int height) {
        fluidsIn.add(area(x, y, width, height));
        return this;
    }

    Screen fluidOut(int x, int y, int width, int height) {
        fluidsOut.add(area(x, y, width, height));
        return this;
    }

    Screen moving(int x, int y, int width, int height, int u, int v, From from) {
        moving.add(new Moving(area(x, y, width, height), u, v, from, false));
        return this;
    }

    Screen heat(int x, int y, int u, int v) {
        moving.add(new Moving(area(x, y, 14, 14), u, v, From.BOTTOM, true));
        return this;
    }

    /** An arrow to a tank beside the cut-out, for a window that shows only one drink at a time. */
    Screen thenTank() {
        arrows.add(new Area(width + 2, 21, ARROW, 17));
        tank(fluidsOut, width + ARROW + GAP, 3);
        width += ARROW + GAP + SLOT;
        return this;
    }

    private void tank(List<Area> tanks, int x, int y) {
        Area tank = new Area(x + 1, y + 1, ITEM, TANK);
        tanks.add(tank);
        frames.add(tank);
    }

    /** Tanks and slots for exactly what this recipe needs, with the machine between them. */
    static Screen around(MachineRecipe recipe) {
        Screen screen = new Screen(null, 0, 0, 0, HEIGHT);
        screen.side(screen.fluidsIn, recipe.fluidsIn.size(), screen.itemsIn, recipe.itemsIn.size());
        int x = screen.width + GAP;
        screen.machine = new Area(x, 0, MACHINE, MACHINE);
        if (recipe.isHeated()) {
            screen.flames.add(new Area(x + (MACHINE - 14) / 2, MACHINE, 14, 14));
        }
        screen.arrows.add(new Area(x + (MACHINE - ARROW) / 2, HEIGHT - 17, ARROW, 17));
        screen.width = x + MACHINE + GAP;
        screen.side(screen.fluidsOut, recipe.fluidsOut.size(), screen.itemsOut, recipe.itemsOut.size());
        return screen;
    }

    private void side(List<Area> tanks, int fluids, List<Area> slots, int items) {
        for (int i = 0; i < fluids; i++) {
            tank(tanks, width, (HEIGHT - TANK) / 2 - 1);
            width += SLOT + 1;
        }
        for (int i = 0; i < items; i++) {
            int rows = Math.min(ITEM_ROWS, items - i / ITEM_ROWS * ITEM_ROWS);
            Area slot = new Area(width + 1, (HEIGHT - rows * SLOT) / 2 + i % ITEM_ROWS * SLOT + 1, ITEM, ITEM);
            slots.add(slot);
            frames.add(slot);
            if (i % ITEM_ROWS == ITEM_ROWS - 1 || i == items - 1) {
                width += SLOT;
            }
        }
    }
}
