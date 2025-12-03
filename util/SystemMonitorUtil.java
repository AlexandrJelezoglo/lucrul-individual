package util;

import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;

public class SystemMonitorUtil {
    private static OperatingSystemMXBean osBean;

    static {
        try { osBean = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class); }
        catch (Exception e) { osBean = null; }
    }

    public static double getCpuUsage() {
        if (osBean == null) return 0;
        try { double load = osBean.getCpuLoad(); return load < 0 ? 0 : load * 100; }
        catch (Exception e) { return 0; }
    }

    public static long getTotalMemory() {
        if (osBean == null) return 0;
        try { return osBean.getTotalMemorySize(); } catch (Exception e) { return 0; }
    }

    public static long getFreeMemory() {
        if (osBean == null) return 0;
        try { return osBean.getFreeMemorySize(); } catch (Exception e) { return 0; }
    }

    public static int getAvailableProcessors() { return Runtime.getRuntime().availableProcessors(); }

    public static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    public static boolean isAvailable() { return osBean != null; }
}
