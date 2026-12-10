package xyz.n501yhappy.carryyou.utils;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public class ThrowVector {
    public static Vector calcVector(Vector speed, Location loc, double power){
        double phi = Math.toRadians(90 + loc.getPitch()); // 90 - (-pitch)
        double theta = Math.toRadians(-loc.getYaw());
        Vector result = new Vector();
        double x = Math.cos(theta)*Math.sin(phi);
        double z = Math.cos(phi);
        double y = Math.sin(theta)*Math.sin(phi);

        result.setX(y);
        result.setY(z);
        result.setZ(x);
        result.multiply(power);
        if(speed != null) result.add(speed);
        return result;
    }
}
