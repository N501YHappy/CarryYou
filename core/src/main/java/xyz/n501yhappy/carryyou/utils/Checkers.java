package xyz.n501yhappy.carryyou.utils;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import xyz.n501yhappy.carryyou.depends.dominion.DominionService;
import xyz.n501yhappy.carryyou.depends.residence.ResidenceService;
import xyz.n501yhappy.carryyou.depends.worldguard.WorldguardService;

public class Checkers {

    public static boolean worldguard_check(Entity target, Player player) {
        return WorldguardService.getInstance().check(target, player);
    }

    public static boolean residence_check(Entity target, Player player) {
        return ResidenceService.getInstance().check(target, player);
    }

    public static boolean dominion_check(Entity target, Player player) {
        return DominionService.getInstance().check(target, player);
    }

    public static boolean hasMountCircle(Entity bottom,Entity test){
        if (bottom.equals(test)) return true;
        if (bottom.getPassengers().isEmpty()) return false;
        for (Entity entity : bottom.getPassengers()){
            if(hasMountCircle(entity,test)) return true;
        }
        return false;
    }
}
