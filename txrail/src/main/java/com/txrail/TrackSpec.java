package com.txrail;

import net.minecraft.nbt.NBTTagCompound;

/** One laid piece of track, or the choices held on the track item. */
public class TrackSpec {

    public static final String[] TYPES = { "Straight", "Curve left", "Curve right", "S-curve left", "S-curve right",
        "Switch left", "Switch right", "Wye", "Diamond crossing", "Dead end with bumper" };
    public static final String[] GAUGE_NAMES = { "Standard", "Narrow (3 ft)", "Wide", "Miniature" };
    public static final double[] GAUGES = { 1.435, 0.914, 1.676, 0.632 };
    public static final String[] TIES = { "Wood ties", "Concrete ties", "Steel ties" };
    public static final String[] CROSSINGS = { "No road crossing", "Rubber crossing", "Concrete crossing",
        "Plank crossing" };

    public int type, gauge, tie, crossing, bedWidth = 3, length = 16, radius = 24, angle = 45;
    public boolean snap = true, diverge;
    /** Sunk into the ground so the rail tops are level with the road, with no hump. */
    public boolean flush = true;
    /** The bed: a block's registry name with its metadata, or "ground" (what it was laid on), or "none". */
    public String bed = "minecraft:gravel";
    public int bedMeta;
    /** Where it starts, and the block that draws it. */
    public double x, y, z, heading;
    public int[] master = new int[3];
    /** The block used when the bed copies the ground it was laid on. */
    public String groundBlock = "gravel";
    public int groundMeta;

    public TrackPath[] paths() {
        double h = Math.toRadians(heading), k = 1.0 / radius, arc = radius * Math.toRadians(angle);
        double[] straight = { length, 0 }, left = { arc, k }, right = { arc, -k };
        TrackPath main = new TrackPath(x, z, h, straight);
        switch (type) {
            case 1:
                return new TrackPath[] { new TrackPath(x, z, h, left) };
            case 2:
                return new TrackPath[] { new TrackPath(x, z, h, right) };
            case 3:
                return new TrackPath[] { new TrackPath(x, z, h, left, right) };
            case 4:
                return new TrackPath[] { new TrackPath(x, z, h, right, left) };
            case 5:
                return new TrackPath[] { main, new TrackPath(x, z, h, left) };
            case 6:
                return new TrackPath[] { main, new TrackPath(x, z, h, right) };
            case 7:
                return new TrackPath[] { new TrackPath(x, z, h, left), new TrackPath(x, z, h, right) };
            case 8:
                double[] mid = main.at(length / 2.0);
                double cross = h + Math.toRadians(Math.max(15, Math.min(90, angle)));
                return new TrackPath[] { main, new TrackPath(mid[0] - Math.sin(cross) * length / 2.0,
                    mid[1] - Math.cos(cross) * length / 2.0, cross, straight) };
            default:
                return new TrackPath[] { main };
        }
    }

    /** How far the rails and bed are raised within their block. */
    public double lift() {
        return flush ? 0.649D : 0D;
    }

    /** The height of the rail tops, which is where a train rides. */
    public double railTop() {
        return y + 0.33D + lift();
    }

    /** Half the width of ground the piece takes over: the road surface of a crossing, else the bed. */
    public double halfWidth() {
        double gauge = GAUGES[this.gauge];
        return crossing > 0 ? gauge / 2D + 0.62D : bedWidth * gauge / 1.435D / 2D;
    }

    /** Whether a spot on the ground is within the strip the piece takes over. */
    public boolean covers(TrackPath[] paths, double px, double pz) {
        for (TrackPath path : paths) {
            double[] near = path.nearest(px, pz);
            if (near[1] > halfWidth()) continue;
            double[] p = path.at(near[0]);
            // Square ends: nothing past the first or last tie.
            double along = (px - p[0]) * Math.sin(p[2]) + (pz - p[1]) * Math.cos(p[2]);
            if (near[0] <= 0.001D && along < -0.01D || near[0] >= path.length - 0.001D && along > 0.01D) continue;
            return true;
        }
        return false;
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("type", type);
        t.setInteger("gauge", gauge);
        t.setInteger("tie", tie);
        t.setString("bedName", bed);
        t.setInteger("bedMeta", bedMeta);
        t.setBoolean("flush", flush);
        t.setInteger("crossing", crossing);
        t.setInteger("bedWidth", bedWidth);
        t.setInteger("length", length);
        t.setInteger("radius", radius);
        t.setInteger("angle", angle);
        t.setBoolean("snap", snap);
        t.setBoolean("diverge", diverge);
        t.setDouble("x", x);
        t.setDouble("y", y);
        t.setDouble("z", z);
        t.setDouble("heading", heading);
        t.setIntArray("master", master.clone());
        t.setString("ground", groundBlock);
        t.setInteger("groundMeta", groundMeta);
        return t;
    }

    /** Everything is clamped, because this also reads what a client sends. */
    public static TrackSpec read(NBTTagCompound t) {
        TrackSpec s = new TrackSpec();
        if (t == null || !t.hasKey("type")) return s;
        s.type = clamp(t.getInteger("type"), 0, TYPES.length - 1);
        s.gauge = clamp(t.getInteger("gauge"), 0, GAUGES.length - 1);
        s.tie = clamp(t.getInteger("tie"), 0, TIES.length - 1);
        if (t.hasKey("bedName")) s.bed = t.getString("bedName");
        s.bedMeta = clamp(t.getInteger("bedMeta"), 0, 15);
        s.flush = t.getBoolean("flush");
        s.crossing = clamp(t.getInteger("crossing"), 0, CROSSINGS.length - 1);
        s.bedWidth = clamp(t.getInteger("bedWidth"), 2, 6);
        s.length = clamp(t.getInteger("length"), 2, 64);
        s.radius = clamp(t.getInteger("radius"), 6, 200);
        s.angle = clamp(t.getInteger("angle"), 5, 180);
        // Keep any one piece to a sensible size.
        s.angle = Math.min(s.angle, Math.max(5, (int) Math.toDegrees(96.0 / s.radius)));
        s.snap = t.getBoolean("snap");
        s.diverge = t.getBoolean("diverge");
        s.x = t.getDouble("x");
        s.y = t.getDouble("y");
        s.z = t.getDouble("z");
        s.heading = t.getDouble("heading");
        int[] m = t.getIntArray("master");
        if (m.length == 3) s.master = m.clone();
        s.groundBlock = t.getString("ground");
        s.groundMeta = t.getInteger("groundMeta");
        return s;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
