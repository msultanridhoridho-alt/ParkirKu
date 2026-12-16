
package ui;

import model.Kendaraan;
import model.SlotParkir;
import model.TransaksiParkir;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Denah 2D. Seluruh perubahan data dan animasi dipanggil pada Swing EDT. */
public class ParkingMapPanel extends JPanel {
    private static final int W = 1000, H = 345;
    private static final double ROAD = 175;
    private static final long DURATION = 2200;
    private static final Color TEXT = Color.decode("#E2E8F0");
    private static final Color MUTED = Color.decode("#94A3B8");
    private static final Color GREEN = Color.decode("#34D399");
    private static final Color ORANGE = Color.decode("#FBBF24");
    private static final Color BLUE = Color.decode("#60A5FA");

    private record Bay(int id, String code, boolean motor, double x, double y) {}
    private record Occupant(int transactionId, String plate, boolean motor) {}
    private record Motion(Bay bay, Occupant occupant, boolean entering, long start) {}
    private record Pose(double x, double y, double angle) {}

    private List<Bay> bays = List.of();
    private Map<Integer, Occupant> occupied = new HashMap<>();
    private final List<Motion> motions = new ArrayList<>();
    private boolean initialized;
    private final Timer timer;

    public ParkingMapPanel() {
        setOpaque(true);
        setBackground(Color.decode("#151E30"));
        setPreferredSize(new Dimension(850, 330));
        setMinimumSize(new Dimension(500, 220));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 370));
        timer = new Timer(16, e -> {
            long now = System.currentTimeMillis();
            motions.removeIf(m -> now - m.start() >= DURATION);
            repaint();
            if (motions.isEmpty()) ((Timer) e.getSource()).stop();
        });
        timer.setCoalesce(true);
    }

    /** Snapshot pertama langsung tampil. Snapshot berikutnya dianimasikan jika berubah. */
    public void setData(List<SlotParkir> slots, List<TransaksiParkir> transactions,
                        Map<Integer, Kendaraan> vehicles) {
        List<Bay> nextBays = new ArrayList<>();
        List<SlotParkir> sorted = new ArrayList<>(slots);
        sorted.sort(java.util.Comparator.comparing(SlotParkir::getNomorSlot));
        int a = 0, b = 0;
        for (SlotParkir s : sorted) {
            boolean motor = s.getNomorSlot().startsWith("A");
            int index = motor ? a++ : b++;
            // Rancangan aplikasi: maksimum 10 slot per zona.
            if (index < 10) nextBays.add(new Bay(s.getIdSlot(), s.getNomorSlot(),
                    motor, 95 + index * 90, motor ? 45 : 220));
        }
        Map<Integer, Occupant> next = new HashMap<>();
        for (TransaksiParkir t : transactions) {
            if (!t.isAktif()) continue;
            Kendaraan k = vehicles.get(t.getIdKendaraan());
            if (k != null) next.put(t.getIdSlot(), new Occupant(t.getIdTransaksi(),
                    k.getNomorPlat(), "Motor".equalsIgnoreCase(k.getNamaJenis())));
        }
        long now = System.currentTimeMillis();
        if (initialized) {
            for (Bay bay : nextBays) {
                Occupant old = occupied.get(bay.id());
                Occupant current = next.get(bay.id());
                if (Objects.equals(old, current)) continue;
                // Jika slot berubah saat animasi masih berjalan, gambar keadaan terbaru.
                motions.removeIf(m -> m.bay().id() == bay.id());
                if (old != null && current == null)
                    motions.add(new Motion(bay, old, false, now));
                if (old == null && current != null)
                    motions.add(new Motion(bay, current, true, now));
            }
        }
        bays = nextBays;
        occupied = next;
        initialized = true;
        if (!motions.isEmpty()) timer.start();
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            double scale = Math.min(getWidth() / (double) W, getHeight() / (double) H);
            if (scale <= 0) return;
            g.translate((getWidth() - W * scale) / 2, (getHeight() - H * scale) / 2);
            g.scale(scale, scale);
            round(g, 0, 0, W, H, 18, Color.decode("#0B1424"));
            text(g, "ZONE A  /  MOTOR", 95, 28, ORANGE, 14, true, false);
            text(g, "ZONE B  /  MOBIL", 95, 333, BLUE, 14, true, false);
            drawRoad(g);
            if (!initialized) text(g, "Memuat data parkir...", W / 2.0, 100, MUTED, 16, false, true);
            for (Bay bay : bays) drawBay(g, bay);
            long now = System.currentTimeMillis();
            for (Motion m : motions) {
                double progress = Math.max(0, Math.min(1, (now - m.start()) / (double) DURATION));
                Pose p = pose(m, progress);
                drawVehicle(g, p.x(), p.y(), p.angle(), m.occupant().motor());
                text(g, m.occupant().plate(), p.x(), p.y() - 27, TEXT, 10, true, true);
            }
        } finally { g.dispose(); }
    }

    private void drawRoad(Graphics2D g) {
        round(g, 12, 142, 976, 66, 12, Color.decode("#243247"));
        g.setColor(Color.decode("#64748B"));
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{12, 10}, 0));
        g.draw(new Line2D.Double(18, ROAD, 982, ROAD));
        g.setStroke(new BasicStroke(1));
        round(g, 420, 163, 160, 24, 8, Color.decode("#243247"));
        text(g, "JALUR PARKIR", 500, 179, MUTED, 12, true, true);
        text(g, "MASUK  >", 52, 133, GREEN, 11, true, true);
        text(g, "KELUAR  >", 950, 133, BLUE, 11, true, true);
    }

    private void drawBay(Graphics2D g, Bay bay) {
        Occupant o = occupied.get(bay.id());
        boolean movingIn = motions.stream().anyMatch(m -> m.bay().id() == bay.id() && m.entering());
        Color accent = o == null ? GREEN : bay.motor() ? ORANGE : BLUE;
        Color fill = Color.decode(o == null ? "#102B2B" : bay.motor() ? "#493318" : "#183D68");
        round(g, bay.x() - 40, bay.y(), 80, 88, 9, fill);
        g.setColor(accent);
        g.draw(new RoundRectangle2D.Double(bay.x() - 40, bay.y(), 80, 88, 9, 9));
        text(g, bay.code(), bay.x(), bay.y() + 15, TEXT, 12, true, true);
        if (o == null) {
            text(g, "+", bay.x(), bay.y() + 46, GREEN, 21, false, true);
            text(g, "Kosong", bay.x(), bay.y() + 74, MUTED, 11, false, true);
        } else if (movingIn) {
            text(g, "Menuju slot", bay.x(), bay.y() + 50, accent, 10, false, true);
        } else {
            drawVehicle(g, bay.x(), bay.y() + 43, bay.motor() ? -Math.PI / 2 : Math.PI / 2, o.motor());
            text(g, o.plate(), bay.x(), bay.y() + 78, TEXT, 10, true, true);
        }
    }

    // Arah gambar dasar menghadap kanan. Kendaraan berbelok di tengah jalur.
    private Pose pose(Motion m, double p) {
        double x = m.bay().x(), y = m.bay().y() + 43;
        double turn = m.bay().motor() ? -Math.PI / 2 : Math.PI / 2;
        if (m.entering()) {
            if (p < .62) return new Pose(15 + (x - 15) * p / .62, ROAD, 0);
            if (p < .73) return new Pose(x, ROAD, turn * (p - .62) / .11);
            return new Pose(x, ROAD + (y - ROAD) * (p - .73) / .27, turn);
        }
        // Mundur dari slot, kemudian berbelok dan menuju gerbang keluar.
        if (p < .27) return new Pose(x, y + (ROAD - y) * p / .27, turn);
        if (p < .38) return new Pose(x, ROAD, turn * (1 - (p - .27) / .11));
        return new Pose(x + (985 - x) * (p - .38) / .62, ROAD, 0);
    }

    private void drawVehicle(Graphics2D g, double x, double y, double angle, boolean motor) {
        Graphics2D v = (Graphics2D) g.create();
        try {
            v.translate(x, y); v.rotate(angle);
            if (motor) {
                round(v, -20, -4, 40, 8, 5, Color.decode("#0A0F19"));
                round(v, -14, -7, 28, 14, 7, ORANGE);
                round(v, -9, -5, 13, 10, 4, Color.decode("#78350F"));
                v.setColor(TEXT); v.fill(new RoundRectangle2D.Double(12, -4, 5, 8, 2, 2));
                v.setColor(ORANGE); v.setStroke(new BasicStroke(2));
                v.draw(new Line2D.Double(11, -10, 11, 10));
            } else {
                for (int a : new int[]{-15, 10}) {
                    round(v, a, -14, 8, 5, 2, Color.decode("#050A12"));
                    round(v, a, 9, 8, 5, 2, Color.decode("#050A12"));
                }
                round(v, -23, -11, 46, 22, 8, BLUE);
                round(v, -15, -7, 10, 14, 3, Color.decode("#1E3A5F"));
                round(v, 6, -7, 10, 14, 3, Color.decode("#1E3A5F"));
                round(v, -3, -7, 8, 14, 3, Color.decode("#93C5FD"));
                round(v, 18, -8, 4, 5, 2, TEXT);
                round(v, 18, 3, 4, 5, 2, TEXT);
                round(v, -22, -8, 3, 5, 2, Color.decode("#F87171"));
                round(v, -22, 3, 3, 5, 2, Color.decode("#F87171"));
            }
        } finally { v.dispose(); }
    }

    private static void round(Graphics2D g, double x, double y, double w, double h, double arc, Color color) {
        g.setColor(color); g.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
    }

    private static void text(Graphics2D g, String value, double x, double y, Color color, int size, boolean bold, boolean center) {
        g.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        float px = (float) (center ? x - g.getFontMetrics().stringWidth(value) / 2.0 : x);
        g.drawString(value, px, (float) y);
    }

    @Override public void removeNotify() {
        timer.stop(); motions.clear(); super.removeNotify();
    }
    public void resetVisual() {
        timer.stop();
        motions.clear();
        occupied.clear();
        initialized = false;
        repaint();
    }
}
