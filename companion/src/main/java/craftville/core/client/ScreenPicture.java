package craftville.core.client;

import craftville.core.recipes.Screen;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IDrawableStatic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Draws a screen of the recipe viewer, everything but the items and fluids in it. */
class ScreenPicture {

    private static final ResourceLocation FURNACE = new ResourceLocation("textures/gui/container/furnace.png");
    /** Its tank is as high as all of them are here, but wider, so only its two sides are used. */
    private static final ResourceLocation BARREL = new ResourceLocation("growthcraft_cellar", "textures/guis/fermentbarrel_gui.png");
    private static final int WORK_TICKS = 80, HEAT_TICKS = 40;

    /** A drawable and its place on the screen. */
    private static final class Part {
        final IDrawable picture;
        final int x, y;

        Part(IDrawable picture, int x, int y) {
            this.picture = picture;
            this.x = x;
            this.y = y;
        }
    }

    private final List<Part> parts = new ArrayList<>(), whenHeated = new ArrayList<>();
    private final Screen.Area machine;
    private final IDrawable machineIcon;

    ScreenPicture(Screen screen, IDrawable machineIcon, IGuiHelper gui) {
        this.machine = screen.machine;
        this.machineIcon = machineIcon;
        if (screen.texture != null) {
            ResourceLocation window = new ResourceLocation(screen.texture);
            parts.add(new Part(gui.createDrawable(window, screen.u, screen.v, screen.windowWidth, screen.height()), 0, 0));
            for (Screen.Moving moving : screen.moving) {
                IDrawableStatic full = gui.createDrawable(window, moving.u, moving.v, moving.area.width, moving.area.height);
                add(moving.onlyHeated ? whenHeated : parts, filling(gui, full, moving.onlyHeated ? HEAT_TICKS : WORK_TICKS, moving.from), moving.area, 0);
            }
        }
        for (Screen.Area frame : screen.frames) {
            if (frame.height == frame.width) {
                add(parts, gui.getSlotDrawable(), frame, 1);
            } else {
                add(parts, gui.createDrawable(BARREL, 62, 16, 17, 54), frame, 1);
                parts.add(new Part(gui.createDrawable(BARREL, 113, 16, 1, 54), frame.x + frame.width, frame.y - 1));
            }
        }
        for (Screen.Area arrow : screen.arrows) {
            add(parts, gui.createDrawable(FURNACE, 79, 35, 24, 17), arrow, 0);
            add(parts, filling(gui, gui.createDrawable(FURNACE, 176, 14, 24, 17), WORK_TICKS, Screen.From.LEFT), arrow, 0);
        }
        for (Screen.Area flame : screen.flames) {
            add(parts, filling(gui, gui.createDrawable(FURNACE, 176, 0, 14, 14), HEAT_TICKS, Screen.From.BOTTOM), flame, 0);
        }
    }

    private static void add(List<Part> list, IDrawable picture, Screen.Area area, int border) {
        list.add(new Part(picture, area.x - border, area.y - border));
    }

    private static IDrawable filling(IGuiHelper gui, IDrawableStatic full, int ticks, Screen.From from) {
        return gui.createAnimatedDrawable(full, ticks, IDrawableAnimated.StartDirection.valueOf(from.name()), false);
    }

    void draw(Minecraft minecraft, int left, boolean heated) {
        parts.forEach(part -> part.picture.draw(minecraft, left + part.x, part.y));
        if (heated) {
            whenHeated.forEach(part -> part.picture.draw(minecraft, left + part.x, part.y));
        }
        if (machine != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(left + machine.x, machine.y, 0);
            float scale = machine.width / (float) machineIcon.getWidth();
            GlStateManager.scale(scale, scale, 1);
            machineIcon.draw(minecraft);
            GlStateManager.popMatrix();
        }
    }
}
