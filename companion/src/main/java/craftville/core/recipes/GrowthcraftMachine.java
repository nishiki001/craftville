package craftville.core.recipes;

import growthcraft.cellar.shared.CellarRegistry;
import growthcraft.cellar.shared.processing.brewing.BrewingRegistry;
import growthcraft.cellar.shared.processing.brewing.IBrewingRecipe;
import growthcraft.cellar.shared.processing.common.Residue;
import growthcraft.cellar.shared.processing.culturing.CulturingRegistry;
import growthcraft.cellar.shared.processing.culturing.ICultureRecipe;
import growthcraft.cellar.shared.processing.fermenting.FermentingRegistry;
import growthcraft.cellar.shared.processing.fermenting.IFermentationRecipe;
import growthcraft.cellar.shared.processing.pressing.IPressingRecipe;
import growthcraft.cellar.shared.processing.pressing.PressingRegistry;
import growthcraft.core.shared.CoreRegistry;
import growthcraft.core.shared.definition.IMultiFluidStacks;
import growthcraft.core.shared.definition.IMultiItemStacks;
import growthcraft.core.shared.fluids.FluidTag;
import growthcraft.milk.shared.MilkRegistry;
import growthcraft.milk.shared.fluids.MilkFluidTags;
import growthcraft.milk.shared.init.GrowthcraftMilkFluids;
import growthcraft.milk.shared.init.GrowthcraftMilkItems;
import growthcraft.milk.shared.processing.cheesepress.CheesePressRegistry;
import growthcraft.milk.shared.processing.cheesepress.ICheesePressRecipe;
import growthcraft.milk.shared.processing.cheesevat.CheeseVatRegistry;
import growthcraft.milk.shared.processing.cheesevat.ICheeseVatRecipe;
import growthcraft.milk.shared.processing.churn.ChurnRegistry;
import growthcraft.milk.shared.processing.churn.IChurnRecipe;
import growthcraft.milk.shared.processing.pancheon.IPancheonRecipe;
import growthcraft.milk.shared.processing.pancheon.PancheonRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Growthcraft's machines, their windows and their recipes, read from its own registries. Growthcraft must be installed. */
public enum GrowthcraftMachine implements Machine {

    FRUIT_PRESS("growthcraft_cellar", "fruit_press", GrowthcraftMachine::pressing, Screen.of("growthcraft_cellar:textures/guis/fruitpress_gui.png", 40, 14, 100, 58)
            .itemIn(45, 35).fluidOut(89, 17, 16, 52).itemOut(116, 17).moving(63, 34, 25, 16, 176, 0, Screen.From.LEFT)),
    BREW_KETTLE("growthcraft_cellar", "brew_kettle", GrowthcraftMachine::brewing, Screen.of("growthcraft_cellar:textures/guis/brew_kettle_gui.png", 14, 14, 148, 58)
            .tool(19, 17).fluidIn(46, 17, 16, 52).itemIn(80, 35).fluidOut(114, 17, 16, 52).itemOut(141, 17)
            .moving(98, 30, 9, 28, 176, 0, Screen.From.TOP).heat(67, 53, 176, 28)),
    CULTURE_JAR("growthcraft_cellar", "culture_jar", GrowthcraftMachine::culturing, Screen.of("growthcraft_cellar:textures/guis/gui_ferment_jar.png", 32, 11, 72, 64)
            .fluidIn(36, 14, 16, 58).itemOut(80, 35).moving(55, 35, 22, 17, 176, 0, Screen.From.LEFT).heat(82, 56, 176, 17)),
    FERMENT_BARREL("growthcraft_cellar", "ferment_barrel", GrowthcraftMachine::fermenting, Screen.of("growthcraft_cellar:textures/guis/fermentbarrel_gui.png", 12, 14, 102, 58)
            .itemIn(43, 53).fluidIn(63, 17, 50, 52).moving(49, 20, 12, 29, 176, 0, Screen.From.BOTTOM).moving(39, 21, 9, 29, 188, 0, Screen.From.BOTTOM).thenTank()),
    PANCHEON("growthcraft_milk", "pancheon", GrowthcraftMachine::separating),
    CHURN("growthcraft_milk", "churn", GrowthcraftMachine::churning),
    CHEESE_VAT("growthcraft_milk", "cheese_vat", GrowthcraftMachine::cheeseMaking),
    CHEESE_PRESS("growthcraft_milk", "cheese_press", GrowthcraftMachine::cheesePressing);

    private static final int BUCKET = 1000;
    /** The vat's own steps, which it has in its code and not in a registry. */
    private static final int VAT_TIME = 2400, VAT_MILK = 5000, VAT_RENNET = 250, VAT_WHEY = 1000;

    private final String modId;
    private final String block;
    private final Consumer<List<MachineRecipe>> reader;
    /** Null for a machine without a window. */
    private final Screen window;

    GrowthcraftMachine(String modId, String block, Consumer<List<MachineRecipe>> reader) {
        this(modId, block, reader, null);
    }

    GrowthcraftMachine(String modId, String block, Consumer<List<MachineRecipe>> reader, Screen window) {
        this.window = window;
        this.modId = modId;
        this.block = block;
        this.reader = reader;
    }

    @Override
    public String id() {
        return block;
    }

    @Override
    public String modName() {
        return "Growthcraft";
    }

    @Override
    public boolean isLoaded() {
        return Loader.isModLoaded(modId);
    }

    @Override
    public ItemStack stack() {
        return new ItemStack(Item.getByNameOrId(modId + ":" + block));
    }

    @Override
    public Screen screen(MachineRecipe recipe) {
        return window == null ? Machine.super.screen(recipe) : window;
    }

    /**
     * The recipes that can be made. Growthcraft registers one for every name an ingredient may have in some mod,
     * so many ask for something nobody has and others are the same once the names are resolved.
     */
    @Override
    public List<MachineRecipe> recipes() {
        Map<String, MachineRecipe> pages = new LinkedHashMap<>();
        for (MachineRecipe recipe : allRecipes()) {
            if (recipe.hasIngredients()) {
                pages.putIfAbsent(recipe.toString(), recipe);
            }
        }
        return new ArrayList<>(pages.values());
    }

    public List<MachineRecipe> allRecipes() {
        List<MachineRecipe> pages = new ArrayList<>();
        reader.accept(pages);
        return pages;
    }

    private static void pressing(List<MachineRecipe> pages) {
        List<IPressingRecipe> recipes = list(PressingRegistry.class, CellarRegistry.instance().pressing());
        for (IPressingRecipe recipe : recipes) {
            MachineRecipe page = new MachineRecipe().in(recipe.getInput().getItemStacks()).out(recipe.getFluidStack()).time(recipe.getTime());
            residue(page, recipe.getResidue());
            pages.add(page);
        }
    }

    private static void brewing(List<MachineRecipe> pages) {
        BrewingRegistry registry = CellarRegistry.instance().brewing();
        List<IBrewingRecipe> recipes = list(BrewingRegistry.class, registry);
        for (IBrewingRecipe recipe : recipes) {
            if (registry.isFallbackRecipe(recipe)) {
                continue;
            }
            List<ItemStack> items = recipe.getInputItemStack().getItemStacks();
            MachineRecipe page = new MachineRecipe().in(recipe.getInputFluidStack()).in(items).out(recipe.getFluidStack()).time(recipe.getTime());
            boolean lid = !items.isEmpty() && recipe.matchesRecipe(recipe.getInputFluidStack(), items.get(0), true);
            page.heated(lid ? "heat_lid" : "heat_no_lid");
            if (lid) {
                page.with(new ItemStack(Item.getByNameOrId("growthcraft_cellar:brew_kettle_lid")));
            }
            residue(page, recipe.getResidue());
            pages.add(page);
        }
    }

    private static void culturing(List<MachineRecipe> pages) {
        List<ICultureRecipe> recipes = list(CulturingRegistry.class, CellarRegistry.instance().culturing());
        for (ICultureRecipe recipe : recipes) {
            MachineRecipe page = new MachineRecipe().in(recipe.getInputFluidStack()).out(recipe.getOutputItemStack()).time(recipe.getTime());
            pages.add(recipe.getRequiredHeat() > 0 ? page.heated("heat") : page);
        }
    }

    private static void fermenting(List<MachineRecipe> pages) {
        FermentingRegistry registry = CellarRegistry.instance().fermenting();
        List<IFermentationRecipe> recipes = list(FermentingRegistry.class, registry);
        for (IFermentationRecipe recipe : recipes) {
            if (!registry.isFallbackRecipe(recipe)) {
                List<FluidStack> drinks = new ArrayList<>();
                recipe.getInputFluidStack().getFluidStacks().forEach(drink -> drinks.add(new FluidStack(drink, BUCKET)));
                pages.add(new MachineRecipe().inFluid(drinks).in(recipe.getFermentingItemStack().getItemStacks())
                        .out(new FluidStack(recipe.getOutputFluidStack(), BUCKET)).time(recipe.getTime()).note("whole_barrel"));
            }
        }
    }

    private static void separating(List<MachineRecipe> pages) {
        Map<?, IPancheonRecipe> recipes = ReflectionHelper.getPrivateValue(PancheonRegistry.class, MilkRegistry.instance().pancheon(), "recipes");
        for (IPancheonRecipe recipe : recipes.values()) {
            pages.add(new MachineRecipe().in(recipe.getInputFluid()).out(recipe.getTopOutputFluid()).out(recipe.getBottomOutputFluid()).time(recipe.getTime()));
        }
    }

    private static void churning(List<MachineRecipe> pages) {
        Map<?, IChurnRecipe> recipes = ReflectionHelper.getPrivateValue(ChurnRegistry.class, MilkRegistry.instance().churn(), "recipes");
        for (IChurnRecipe recipe : recipes.values()) {
            pages.add(new MachineRecipe().in(recipe.getInputFluidStack()).out(recipe.getOutputFluidStack()).out(recipe.getOutputItemStack())
                    .note("churns", recipe.getChurns()));
        }
    }

    private static void cheeseMaking(List<MachineRecipe> pages) {
        FluidStack whey = GrowthcraftMilkFluids.whey.asFluidStack(VAT_WHEY);
        pages.add(new MachineRecipe().inFluid(tagged(MilkFluidTags.MILK, VAT_MILK)).in(GrowthcraftMilkFluids.rennet.asFluidStack(VAT_RENNET))
                .in(GrowthcraftMilkItems.starterCulture.asStack()).out(GrowthcraftMilkFluids.curds.asFluidStack(VAT_MILK)).out(whey)
                .time(VAT_TIME).heated("heat_sword"));
        pages.add(new MachineRecipe().inFluid(tagged(MilkFluidTags.WHEY, VAT_MILK))
                .out(GrowthcraftMilkItems.SimpleCheeseTypes.RICOTTA.getFluids().asFluidStack(VAT_MILK)).out(whey)
                .time(VAT_TIME).heated("heat_sword"));
        List<ICheeseVatRecipe> recipes = list(CheeseVatRegistry.class, MilkRegistry.instance().cheeseVat());
        for (ICheeseVatRecipe recipe : recipes) {
            MachineRecipe page = new MachineRecipe();
            for (IMultiFluidStacks fluid : recipe.getInputFluidStacks()) {
                page.inFluid(fluid.getFluidStacks());
            }
            for (IMultiItemStacks item : recipe.getInputItemStacks()) {
                page.in(item.getItemStacks());
            }
            recipe.getOutputFluidStacks().forEach(page::out);
            recipe.getOutputItemStacks().forEach(page::out);
            pages.add(page.time(VAT_TIME).heated("heat"));
        }
    }

    private static void cheesePressing(List<MachineRecipe> pages) {
        List<ICheesePressRecipe> recipes = list(CheesePressRegistry.class, MilkRegistry.instance().cheesePress());
        for (ICheesePressRecipe recipe : recipes) {
            pages.add(new MachineRecipe().in(recipe.getInputItemStack()).out(recipe.getOutputItemStack()).time(recipe.getTime()).note("dried"));
        }
    }

    private static List<FluidStack> tagged(FluidTag tag, int amount) {
        Collection<Fluid> fluids = CoreRegistry.instance().fluidDictionary().getFluidsByTags(tag);
        List<FluidStack> stacks = new ArrayList<>();
        fluids.forEach(fluid -> stacks.add(new FluidStack(fluid, amount)));
        return stacks;
    }

    private static void residue(MachineRecipe page, Residue residue) {
        if (residue != null && residue.pomaceRate > 0) {
            page.out(residue.residueItem).note("residue", (int) Math.ceil(1 / residue.pomaceRate));
        }
    }

    private static <R, T> List<R> list(Class<T> type, T registry) {
        return ReflectionHelper.getPrivateValue(type, registry, "recipes");
    }
}
