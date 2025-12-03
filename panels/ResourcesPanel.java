package panels;

import managers.Server;
import model.MemoryBlock;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ResourcesPanel extends JPanel {
    private final Server server;
    private final MemoryVis memoryVis;
    private JLabel algoLabel, statsLabel;

    public ResourcesPanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Memory Pool Visualization"), BorderLayout.WEST);
        header.add(algoLabel = new JLabel("Algorithm: First Fit", JLabel.RIGHT), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        memoryVis = new MemoryVis();
        add(new JScrollPane(memoryVis), BorderLayout.CENTER);
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legend.add(legendItem(new Color(100, 200, 100), "Free"));
        legend.add(legendItem(new Color(200, 100, 100), "Allocated"));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(legend, BorderLayout.NORTH);
        bottom.add(statsLabel = new JLabel(""), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel legendItem(Color c, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JPanel box = new JPanel();
        box.setBackground(c);
        box.setPreferredSize(new Dimension(20, 15));
        box.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        p.add(box);
        p.add(new JLabel(label));
        return p;
    }

    public void refresh() {
        List<MemoryBlock> blocks = server.getMemoryPool().getBlocks();
        int total = server.getMemoryPool().getTotalSize();
        memoryVis.setBlocks(blocks, total);
        algoLabel.setText("Algorithm: " + server.getAllocationAlgorithm().getDisplayName());
        int alloc = server.getMemoryPool().getAllocatedSize();
        int free = server.getMemoryPool().getFreeSize();
        double frag = server.getMemoryPool().getFragmentationRatio() * 100;
        statsLabel.setText(String.format("Allocated: %s | Free: %s | Fragmentation: %.1f%%",
            formatBytes(alloc), formatBytes(free), frag));
    }

    private String formatBytes(int b) {
        if (b < 1024) return b + " B";
        if (b < 1024 * 1024) return String.format("%.1f KB", b / 1024.0);
        return String.format("%.1f MB", b / (1024.0 * 1024));
    }

    private static class MemoryVis extends JPanel {
        private List<MemoryBlock> blocks;
        private int totalSize;
        private int hovered = -1;

        MemoryVis() {
            setPreferredSize(new Dimension(800, 150));
            setBackground(Color.WHITE);
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override public void mouseMoved(java.awt.event.MouseEvent e) { updateHover(e.getX()); }
            });
        }

        void setBlocks(List<MemoryBlock> b, int total) { blocks = b; totalSize = total; repaint(); }

        private void updateHover(int x) {
            if (blocks == null || totalSize == 0) return;
            int w = getWidth() - 40, newHover = -1;
            for (int i = 0; i < blocks.size(); i++) {
                MemoryBlock b = blocks.get(i);
                int bx = 20 + (int) ((long) b.getStartAddress() * w / totalSize);
                int bw = Math.max(2, (int) ((long) b.getSize() * w / totalSize));
                if (x >= bx && x < bx + bw) { newHover = i; break; }
            }
            if (newHover != hovered) { hovered = newHover; repaint(); }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blocks == null || blocks.isEmpty() || totalSize == 0) {
                g.setColor(Color.GRAY);
                g.drawString("No memory data", getWidth() / 2 - 40, getHeight() / 2);
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 40, h = 80, y = 30;
            for (int i = 0; i < blocks.size(); i++) {
                MemoryBlock b = blocks.get(i);
                int bx = 20 + (int) ((long) b.getStartAddress() * w / totalSize);
                int bw = Math.max(2, (int) ((long) b.getSize() * w / totalSize));
                Color fill = i == hovered ? new Color(150, 150, 200) : (b.isAllocated() ? new Color(200, 100, 100) : new Color(100, 200, 100));
                g2.setColor(fill);
                g2.fillRect(bx, y, bw, h);
                g2.setColor(Color.BLACK);
                g2.drawRect(bx, y, bw, h);
                if (bw > 40) {
                    String s = formatSize(b.getSize());
                    int tw = g2.getFontMetrics().stringWidth(s);
                    if (tw < bw - 4) g2.drawString(s, bx + (bw - tw) / 2, y + h / 2 + 5);
                }
            }
            if (hovered >= 0 && hovered < blocks.size()) {
                MemoryBlock b = blocks.get(hovered);
                String tip = String.format("%s - %s @ %d", b.isAllocated() ? "ALLOCATED" : "FREE", formatSize(b.getSize()), b.getStartAddress());
                if (b.isAllocated() && b.getAllocatedTo() != null) tip += " (Request #" + b.getAllocatedTo().getId() + ")";
                g2.setColor(new Color(255, 255, 200));
                int tw = g2.getFontMetrics().stringWidth(tip) + 10;
                g2.fillRect(20, y + h + 10, tw, 20);
                g2.setColor(Color.BLACK);
                g2.drawRect(20, y + h + 10, tw, 20);
                g2.drawString(tip, 25, y + h + 25);
            }
        }

        private String formatSize(int b) {
            if (b < 1024) return b + "B";
            if (b < 1024 * 1024) return String.format("%.0fK", b / 1024.0);
            return String.format("%.1fM", b / (1024.0 * 1024));
        }
    }
}
