package xyz.n501yhappy.carryyou.models;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import java.util.UUID;

public record CarriedBlock(UUID owner, Material material, BlockState blockState) {
    public CarriedBlock(UUID player, Block block){
        this(player,block.getType(),block.getState());
    }
}