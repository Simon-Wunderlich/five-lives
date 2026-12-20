package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.PlayerController;
import com.horse.Models.Item;
import com.mojang.brigadier.StringReader;
import com.opencsv.bean.CsvToBeanBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.io.input.BOMInputStream;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

public class IncentiveDropsController {
    private final List<Item> itemData;
    private double totalWeight = 0;

    public IncentiveDropsController() {
        itemData = readData();
        for (Item item : itemData) {
            totalWeight = totalWeight + item.weight;
        }
    }

    public void register() {
        LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
            RegistryAccess registries = context.getLevel().registryAccess();
            if (holder.is(BuiltInLootTables.TRIAL_CHAMBERS_REWARD)) {
                Entity entity = context.getOptional(LootContextParams.THIS_ENTITY);
                if (entity instanceof ServerPlayer player) {
                    ItemStack vaultKey = getVaultKey(context);
                    int tier = getTier(vaultKey);
                    System.out.println(tier);
                    if (tier == -1)
                        return;
                    drops.clear();
                    for (int i = 0; i < tier + 2; i++) {
                        Item item = determineItem();
                        if (item == null)
                            continue;
                        System.out.println(item.id);
                        int count = determineCount(item);
                        System.out.println(count);
                        ItemParser parser = new ItemParser(registries);
                        try {
                            var result = parser.parse(new StringReader(item.id));
                            ItemStack stack = new ItemStack(result.item(), count);
                            stack.applyComponents(result.components());
                            drops.add(stack);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
                    if (origin == null) return;

                    ServerLevel level = context.getLevel();
                    String resetCommand = String.format("/data remove block %d %d %d server_data.rewarded_players", (int)Math.floor(origin.x), (int)origin.y, (int)Math.floor(origin.z));
                    CommandController commandController = new CommandController();

                    Scheduler scheduler = Scheduler.getInstance();
                    scheduler.register(_ -> commandController.execute(resetCommand, level.getServer()), scheduler.getGame_tick() / 20f / 60f + 0.1);
                }
            }
        });
    }

    private static int getTier(ItemStack vaultKey) {
        ItemLore itemLore = vaultKey.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        String name = itemLore.lines().getFirst().getContents().toString();
        name = (name == null) ? null : name.replaceAll("^literal\\{|}$", "").trim();

        return switch (name) {
            case "Tier I" -> 1;
            case "Tier II" -> 2;
            case "Tier III" -> 3;
            case null, default -> -1;
        };

    }

    private static ItemStack getVaultKey(LootContext context) {
        if (context.hasParameter(LootContextParams.TOOL)) {
            ItemInstance tool = context.getOptional(LootContextParams.TOOL);
            if (tool instanceof ItemStack) {
                return (ItemStack) tool;
            }
        }
        if (context.hasParameter(LootContextParams.ORIGIN)) {
            BlockPos pos = BlockPos.containing(context.getOptional(LootContextParams.ORIGIN));
            if (context.getLevel().getBlockEntity(pos) instanceof VaultBlockEntity vaultEntity) {
                return vaultEntity.getConfig().keyItem();
            }
        }

        return ItemStack.EMPTY;
    }

    private List<Item> readData() {
        try (BOMInputStream bomInputStream = BOMInputStream.builder()
                .setInputStream(new FileInputStream("mods/data/item_data.csv"))
                .get();
             InputStreamReader reader = new InputStreamReader(bomInputStream, StandardCharsets.UTF_8)) {

            return new CsvToBeanBuilder<Item>(reader)
                    .withType(Item.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();
        }
        catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private Item determineItem() {
        Random random = new Random();
        double cutoff = random.nextDouble() * totalWeight;
        for(Item item : itemData) {
            cutoff -= item.weight;
            if (cutoff < 0)
                return item;
        }
        return null;
    }

    private int determineCount(Item item) {
        RandomGenerator random = RandomGenerator.getDefault();
        double count_raw = random.nextGaussian(item.mean, item.stDev);
        int count = Math.toIntExact(Math.round(count_raw));

        if (count > item.max)
            return item.max;
        return Math.max(count, item.min);
    }
}
