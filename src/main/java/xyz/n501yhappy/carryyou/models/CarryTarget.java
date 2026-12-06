package xyz.n501yhappy.carryyou.models;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

public sealed interface CarryTarget {
    record BlockTarget(Block block) implements CarryTarget {}

    record EntityTarget(Entity entity) implements CarryTarget {}
}
