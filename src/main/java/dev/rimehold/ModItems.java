package dev.rimehold;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModItems {
	public static final Tier RIMESTEEL = new Tier() {
		@Override public int getUses() { return 900; }
		@Override public float getSpeed() { return 7f; }
		@Override public float getAttackDamageBonus() { return 2.5f; }
		@Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_IRON_TOOL; }
		@Override public int getEnchantmentValue() { return 14; }
		@Override public Ingredient getRepairIngredient() { return Ingredient.of(RIMESTEEL_INGOT); }
	};

	public static final Block RIMESTEEL_ORE = Registry.register(BuiltInRegistries.BLOCK, Rimehold.id("rimesteel_ore"),
		new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)));

	public static final Item RIMESTEEL_ORE_ITEM = item("rimesteel_ore", new BlockItem(RIMESTEEL_ORE, new Item.Properties()));
	public static final Item RAW_RIMESTEEL = item("raw_rimesteel", new Item(new Item.Properties()));
	public static final Item RIMESTEEL_INGOT = item("rimesteel_ingot", new Item(new Item.Properties()));
	public static final Item SWORD = item("rimesteel_sword", new SwordItem(RIMESTEEL,
		new Item.Properties().attributes(SwordItem.createAttributes(RIMESTEEL, 3, -2.4f))));
	public static final Item GREATSWORD = item("rimesteel_greatsword", new SwordItem(RIMESTEEL,
		new Item.Properties().attributes(SwordItem.createAttributes(RIMESTEEL, 7, -3.1f))));
	public static final Item WAR_AXE = item("rimesteel_war_axe", new AxeItem(RIMESTEEL,
		new Item.Properties().attributes(AxeItem.createAttributes(RIMESTEEL, 5.5f, -3f))));
	public static final Item BARROW_BLADE = item("barrow_blade", new SwordItem(RIMESTEEL,
		new Item.Properties().rarity(Rarity.UNCOMMON).attributes(SwordItem.createAttributes(RIMESTEEL, 2, -2.2f))));
	public static final Item QUIET_KINGS_OATH = item("quiet_kings_oath", new SwordItem(RIMESTEEL,
		new Item.Properties().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(RIMESTEEL, 6, -2.5f))));

	private ModItems() {}

	private static Item item(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, Rimehold.id(name), item);
	}

	public static boolean isRimesteel(ItemStack stack) {
		return stack.getItem() instanceof TieredItem t && t.getTier() == RIMESTEEL;
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> {
			e.accept(SWORD);
			e.accept(GREATSWORD);
			e.accept(WAR_AXE);
			e.accept(BARROW_BLADE);
			e.accept(QUIET_KINGS_OATH);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e -> {
			e.accept(RIMESTEEL_ORE_ITEM);
			e.accept(RAW_RIMESTEEL);
			e.accept(RIMESTEEL_INGOT);
		});
	}
}
