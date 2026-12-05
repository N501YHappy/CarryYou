package neko.nms.v26_3;

import neko.nms.entitys.BlockEntityImpl;
import net.minecraft.core.Rotations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class BlockEntity extends ArmorStand implements BlockEntityImpl {
    private Player player;
    private ItemStack itemStack;

    private boolean summoned = false;


    public BlockEntity(Player player, ItemStack block) {
        super(EntityTypes.ARMOR_STAND, ((CraftWorld) player.getLocation().getWorld()).getHandle());
        this.player = player;
        this.itemStack = block;
        Location location = player.getLocation();
        setPos(location.getX(), location.getY(), location.getZ());

        // 26.3 移除了 ItemStack.fromBukkitCopy，改用 CraftItemStack.asNMSCopy
        setItemSlot(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(this.itemStack));


        for (int i = 0; i <= 16; i += 8){  // https://minecraft.wiki/w/Armor_Stand
            disabledSlots |= (1 << EquipmentSlot.HEAD.getFilterBit(i));
            disabledSlots |= (1 << EquipmentSlot.FEET.getFilterBit(i));
            disabledSlots |= (1 << EquipmentSlot.CHEST.getFilterBit(i));
            disabledSlots |= (1 << EquipmentSlot.LEGS.getFilterBit(i));
            disabledSlots |= (1 << EquipmentSlot.SADDLE.getFilterBit(i));
        }

        // 26.3 把 setInvulnerable 改名为 setPermanentlyInvulnerable
        setPermanentlyInvulnerable(true);
        setInvisible(true);
        setSilent(true);
        setNoGravity(false);
        setSmall(true);
        setHeadPose(new Rotations(180, 0, 0));
        persist = false;
    }

    public BlockEntity(EntityType<? extends ArmorStand> entitytypes, Level world) {
        super(entitytypes, world);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        return false;
    }

    // 26.3 移除了 kill(ServerLevel)，改为这两个重载。
    // Paper 的 2 参重载会委托给 3 参重载，所以两个都覆盖。
    @Override
    public void kill(ServerLevel level, DamageSource damageSource) {
    }

    @Override
    public void kill(ServerLevel level, DamageSource damageSource, boolean dropExperience) {
    }


    @Override
    public UUID getUniqueId() {
        // 用 Entity 的静态类型调用,避免绑定到 Paper 26.3 中 LivingEntity
        return ((net.minecraft.world.entity.Entity) this).getBukkitEntity().getUniqueId();
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public Entity get(Location location) {
        if (!summoned) summon(location);
        return ((net.minecraft.world.entity.Entity) this).getBukkitEntity();
    }

    private boolean summon(Location location) {
        return summoned = ((CraftWorld) location.getWorld()).getHandle().addFreshEntity(this);
    }
}
