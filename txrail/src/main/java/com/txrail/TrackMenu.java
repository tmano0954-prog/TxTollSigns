package com.txrail;

import java.util.List;

/** The menu of the track item. */
public class TrackMenu implements Menu {

    private final TrackSpec spec;
    private final String[] texts;

    public TrackMenu(TrackSpec spec) {
        this.spec = spec;
        texts = new String[] { String.valueOf(spec.length), String.valueOf(spec.radius), String.valueOf(spec.angle) };
    }

    public String title() {
        return "Track: crouch + right-click to reopen";
    }

    public String[] textLabels() {
        return new String[] { "Length 2-64", "Curve radius", "Curve degrees" };
    }

    public String[] texts() {
        return texts;
    }

    public Menu editCopy() {
        return new TrackMenu(TrackSpec.read(spec.write()));
    }

    public void done(Menu edited) {
        TrackMenu m = (TrackMenu) edited;
        m.spec.length = number(m.texts[0], m.spec.length);
        m.spec.radius = number(m.texts[1], m.spec.radius);
        m.spec.angle = number(m.texts[2], m.spec.angle);
        TxRail.network.sendToServer(new MessageTrack(m.spec));
    }

    private static int number(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public void options(List<Option> list) {
        list.add(new Option() {

            public String label() {
                return TrackSpec.TYPES[spec.type];
            }

            public void next() {
                spec.type = (spec.type + 1) % TrackSpec.TYPES.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Gauge: " + TrackSpec.GAUGE_NAMES[spec.gauge];
            }

            public void next() {
                spec.gauge = (spec.gauge + 1) % TrackSpec.GAUGES.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return TrackSpec.TIES[spec.tie];
            }

            public void next() {
                spec.tie = (spec.tie + 1) % TrackSpec.TIES.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Bed: " + TrackSpec.BEDS[spec.bed].replace('_', ' ');
            }

            public void next() {
                spec.bed = (spec.bed + 1) % TrackSpec.BEDS.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Bed width: " + spec.bedWidth;
            }

            public void next() {
                spec.bedWidth = spec.bedWidth >= 6 ? 2 : spec.bedWidth + 1;
            }
        });
        list.add(new Option() {

            public String label() {
                return TrackSpec.CROSSINGS[spec.crossing];
            }

            public void next() {
                spec.crossing = (spec.crossing + 1) % TrackSpec.CROSSINGS.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Grid snap (45 deg): " + Option.onOff(spec.snap);
            }

            public void next() {
                spec.snap = !spec.snap;
            }
        });
    }
}
