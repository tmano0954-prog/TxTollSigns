package com.txrail;

/** One line of track on the ground: up to two arcs or straights in a row. Heading 0 is south, left turns add. */
public final class TrackPath {

    public final double x, z, heading;
    /** Length and curvature (1 / radius, positive to the left) of each part. */
    private final double[][] parts;
    public final double length;

    public TrackPath(double x, double z, double heading, double[]... parts) {
        this.x = x;
        this.z = z;
        this.heading = heading;
        this.parts = parts;
        double total = 0;
        for (double[] p : parts) {
            total += p[0];
        }
        length = total;
    }

    /** { x, z, heading } at a distance along the path; past either end it carries straight on. */
    public double[] at(double s) {
        double px = x, pz = z, h = heading;
        double left = Math.max(0, s);
        for (int i = 0; i < parts.length && left > 0; i++) {
            double d = Math.min(left, parts[i][0]), k = parts[i][1];
            if (k == 0) {
                px += d * Math.sin(h);
                pz += d * Math.cos(h);
            } else {
                double n = h + k * d;
                px += (Math.cos(h) - Math.cos(n)) / k;
                pz += (Math.sin(n) - Math.sin(h)) / k;
                h = n;
            }
            left -= d;
        }
        double over = s < 0 ? s : left;
        return new double[] { px + over * Math.sin(h), pz + over * Math.cos(h), h };
    }

    /** { distance along, distance away } of the closest point. */
    public double[] nearest(double qx, double qz) {
        double best = 0, away = Double.MAX_VALUE;
        for (double step = 0.5, lo = 0, hi = length; step > 0.0005; step /= 10) {
            for (double s = lo; s <= hi + step / 2; s += step) {
                double[] p = at(Math.min(s, length));
                double d = Math.hypot(p[0] - qx, p[1] - qz);
                if (d < away) {
                    away = d;
                    best = Math.min(s, length);
                }
            }
            lo = Math.max(0, best - step);
            hi = Math.min(length, best + step);
        }
        return new double[] { best, away };
    }

    /**
     * Where something at (qx, qz) moving by (mx, mz) ends up if it stays on these paths. `favored` wins where paths
     * run together, as at a switch; otherwise the one best lined up with the movement. Returns { x, z }.
     */
    public static double[] move(TrackPath[] paths, int favored, double qx, double qz, double mx, double mz) {
        double speed = Math.hypot(mx, mz);
        double[][] near = new double[paths.length][];
        double closest = Double.MAX_VALUE;
        for (int i = 0; i < paths.length; i++) {
            near[i] = paths[i].nearest(qx, qz);
            closest = Math.min(closest, near[i][1]);
        }
        int pick = -1;
        double score = -1;
        for (int i = 0; i < paths.length; i++) {
            if (near[i][1] > closest + 0.12) continue;
            double h = paths[i].at(near[i][0])[2];
            double align = speed == 0 ? 1 : Math.abs(mx * Math.sin(h) + mz * Math.cos(h)) / speed;
            if (i == favored) align += 0.6;
            if (align > score) {
                score = align;
                pick = i;
            }
        }
        double s = near[pick][0], h = paths[pick].at(s)[2];
        double sign = mx * Math.sin(h) + mz * Math.cos(h) >= 0 ? 1 : -1;
        double[] p = paths[pick].at(s + sign * speed);
        return new double[] { p[0], p[1] };
    }
}
