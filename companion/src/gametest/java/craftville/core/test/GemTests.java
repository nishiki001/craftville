package craftville.core.test;

import craftville.core.gems.BlockWorldGemOre;
import craftville.core.gems.Realm;
import craftville.core.gems.WorldGem;
import craftville.core.gems.WorldGems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.silentchaos512.gems.tile.TileChaosAltar;
import zmaster587.advancedRocketry.api.ARConfiguration;

import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** The gems of the other worlds: they are there, they come out of their ore, and tools of them get better from world to world. And who may light a portal. */
@Mod(modid = "craftvillegemtest", name = "Craftville Gem Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class GemTests {

    private static final int CHUNKS = 5, FAR = 40, ENOUGH_ROCK = 100000;
    private int failed;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (!Loader.isModLoaded("silentgems")) {
            return;
        }
        int plain = pickaxe(TestFarm.stack("silentgems:gem:0", 1), "minecraft:stick").getMaxDamage(), charged = pickaxe(TestFarm.stack("silentgems:gemsuper:0", 1), "silentgems:craftingmaterial:8").getMaxDamage();
        for (Map.Entry<Realm, BlockWorldGemOre> entry : WorldGems.ORES.entrySet()) {
            Realm realm = entry.getKey();
            int plainSum = 0, chargedSum = 0;
            for (int number = 0; number < 6; number++) {
                WorldGem gem = WorldGem.of(realm, number);
                ItemStack tool = pickaxe(WorldGems.GEM.stack(gem, 1), "minecraft:stick"), superTool = pickaxe(WorldGems.SUPER_GEM.stack(gem, 1), "silentgems:craftingmaterial:8");
                check(harvest(tool) == entry.getValue().getHarvestLevel(entry.getValue().getDefaultState()), "a plain pickaxe of " + gem + " digs level " + harvest(tool));
                check(harvest(superTool) == 4, "a supercharged pickaxe of " + gem + " digs level " + harvest(superTool));
                plainSum += tool.getMaxDamage();
                chargedSum += superTool.getMaxDamage();
                IBlockState ore = entry.getValue().getStateFromMeta(number);
                check(entry.getValue().getItemDropped(ore, new Random(), 0) == WorldGems.GEM && entry.getValue().damageDropped(ore) == gem.ordinal(), "the ore of " + gem + " drops something else");
            }
            check(plainSum / 6 > plain && chargedSum / 6 > charged, "tools from " + realm + " last no longer than those before");
            plain = plainSum / 6;
            charged = chargedSum / 6;
            dig(realm, entry.getValue());
        }
        portal();
        altar();
        FarmTests.LOGGER.info("Gems: {} worlds, {} problems", WorldGems.ORES.size(), failed);
    }

    /** Every gem of a world lies in a few chunks of it. */
    private void dig(Realm realm, BlockWorldGemOre ore) {
        int id = realm == Realm.SPACE ? ARConfiguration.getCurrentConfig().MoonId : findWorld(realm);
        boolean open = DimensionManager.getWorld(id) != null;
        if (!open) {
            DimensionManager.initDimension(id);
        }
        WorldServer world = DimensionManager.getWorld(id);
        check(world != null && realm.isHere(world), realm + " is not world " + id);
        Set<Integer> found = new HashSet<>();
        int count = 0, rock = 0;
        // The Aether is mostly sky, so go on until there is an island.
        for (int area = 0; area < 20 && rock < ENOUGH_ROCK; area++) {
            int west = FAR + area * (CHUNKS + 1);
            for (int x = 0; x <= CHUNKS; x++) {
                for (int z = 0; z <= CHUNKS; z++) {
                    world.getChunk(west + x, FAR + z);
                }
            }
            for (int x = 0; x < CHUNKS; x++) {
                for (int z = 0; z < CHUNKS; z++) {
                    Chunk chunk = world.getChunk(west + x, FAR + z);
                    for (BlockPos pos : BlockPos.getAllInBoxMutable(0, 0, 0, 15, 127, 15)) {
                        IBlockState state = chunk.getBlockState(pos.getX(), pos.getY(), pos.getZ());
                        if (state.getBlock() == realm.getRock()) {
                            rock++;
                        } else if (state.getBlock() == ore) {
                            found.add(state.getValue(BlockWorldGemOre.GEM));
                            count++;
                        }
                    }
                }
            }
        }
        FarmTests.LOGGER.info("Gems: {} blocks of {} kinds in {} blocks of rock of {}", count, found.size(), rock, realm);
        check(found.size() == 6, "only " + found + " of the gems lie in " + realm);
        if (!open) {
            DimensionManager.unloadWorld(id);
        }
    }

    private static int findWorld(Realm realm) {
        for (int id : DimensionManager.getStaticDimensionIDs()) {
            if (DimensionManager.getProviderType(id).getName().equals(realm == Realm.AETHER ? "AetherI" : realm == Realm.TROPICS ? "Tropics" : realm.getName().replace("aurorian", "theaurorian"))) {
                return id;
            }
        }
        return 0;
    }

    /** A flint and steel only makes a fire in the frame; the striker opens it. */
    private void portal() {
        WorldServer world = DimensionManager.getWorld(0);
        BlockPos corner = new BlockPos(500, 200, 500);
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 5; y++) {
                boolean frame = x == 0 || x == 3 || y == 0 || y == 4;
                world.setBlockState(corner.add(x, y, 0), (frame ? Blocks.OBSIDIAN : Blocks.AIR).getDefaultState());
            }
        }
        BlockPos inside = corner.add(1, 1, 0);
        strike(world, inside, Items.FLINT_AND_STEEL);
        check(world.getBlockState(inside).getBlock() == Blocks.FIRE, "a flint and steel makes " + world.getBlockState(inside) + " in a frame");
        world.setBlockToAir(inside);
        strike(world, inside, WorldGems.STRIKER);
        check(world.getBlockState(inside).getBlock() == Blocks.PORTAL, "the striker makes " + world.getBlockState(inside) + " in a frame");
        world.setBlockToAir(inside);
        strike(world, inside, Items.FLINT_AND_STEEL);
        check(world.getBlockState(inside).getBlock() != Blocks.PORTAL, "a flint and steel lights portals after the striker was used");
        check(ItemStack.EMPTY != craft(TestFarm.stack("silentgems:craftingmaterial:0", 1), ItemStack.EMPTY, TestFarm.stack("silentgems:craftingmaterial:0", 1), ItemStack.EMPTY,
                new ItemStack(Items.FLINT_AND_STEEL, 1, 5), ItemStack.EMPTY, TestFarm.stack("silentgems:craftingmaterial:0", 1), ItemStack.EMPTY, TestFarm.stack("silentgems:craftingmaterial:0", 1)), "nobody can make a striker");
    }

    /** The altar charges dilithium with chaos and a hibonite, keeps the gem, and does nothing without one. */
    private void altar() {
        ItemStack dilithium = TestFarm.stack("libvulpes:productgem:0", 1), lens = WorldGems.SUPER_GEM.stack(WorldGem.HIBONITE, 1);
        for (boolean charged : new boolean[]{true, false}) {
            for (ItemStack catalyst : new ItemStack[]{lens, WorldGems.SUPER_GEM.stack(WorldGem.PALLASITE, 1), ItemStack.EMPTY}) {
                TileChaosAltar altar = new TileChaosAltar();
                altar.setWorld(DimensionManager.getWorld(0));
                altar.setInventorySlotContents(0, dilithium.copy());
                altar.setInventorySlotContents(2, catalyst.copy());
                if (charged) {
                    altar.receiveCharge(altar.getMaxCharge(), false);
                }
                for (int tick = 0; tick < 2000; tick++) {
                    altar.update();
                }
                boolean made = altar.getStackInSlot(1).getItem() == WorldGems.CHARGED_DILITHIUM;
                check(made == (charged && catalyst == lens), "an altar with " + catalyst + (charged ? "" : " and no chaos") + " made " + altar.getStackInSlot(1));
                check(ItemStack.areItemStacksEqual(altar.getStackInSlot(2), catalyst), "the altar used up " + catalyst);
            }
        }
    }

    private static void strike(WorldServer world, BlockPos inside, Item lighter) {
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(lighter));
        lighter.onItemUse(player, world, inside.down(), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1, 0.5F);
        player.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static int harvest(ItemStack tool) {
        return tool.isEmpty() ? -1 : tool.getItem().getHarvestLevel(tool, "pickaxe", null, null);
    }

    static ItemStack pickaxe(ItemStack head, String rodName) {
        ItemStack none = ItemStack.EMPTY, rod = TestFarm.stack(rodName, 1);
        return craft(head, head, head, none, rod, none, none, rod, none);
    }

    static ItemStack craft(ItemStack... parts) {
        InventoryCrafting grid = grid();
        for (int slot = 0; slot < parts.length; slot++) {
            grid.setInventorySlotContents(slot, parts[slot].copy());
        }
        return CraftingManager.findMatchingResult(grid, DimensionManager.getWorld(0));
    }

    static InventoryCrafting grid() {
        return new InventoryCrafting(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        }, 3, 3);
    }

    private void check(boolean right, String problem) {
        if (!right) {
            failed++;
            FarmTests.LOGGER.error("Gems FAILED: {}", problem);
        }
    }
}
