package net.tiew.operationWild.entity.misc;

import net.tiew.operationWild.networking.packets.to_client.WhaleChartCellsPacket;
import net.tiew.operationWild.networking.packets.to_client.WhaleChartPacket;
import net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket;

public final class WhaleChartCache {

    private static int whaleId = -1;
    private static int stamp = -1;
    private static int revision = -1;
    private static WhaleVoyageChart chart;

    private WhaleChartCache() {}

    public static WhaleVoyagePacket openRequest(int id) {
        boolean cached = chart != null && whaleId == id;
        return new WhaleVoyagePacket(id, WhaleVoyagePacket.ACTION_OPEN_CHART, cached ? stamp : -1, cached ? revision : -1);
    }

    public static WhaleVoyageChart accept(WhaleChartPacket packet) {
        boolean same = chart != null && whaleId == packet.whaleId() && stamp == packet.stamp()
                && chart.originX == packet.originX() && chart.originZ == packet.originZ();
        if (!same && packet.update()) return null;
        if (!same) {
            byte[] cells = new byte[WhaleVoyageChart.SIZE * WhaleVoyageChart.SIZE];
            java.util.Arrays.fill(cells, WhaleVoyageChart.UNKNOWN);
            chart = new WhaleVoyageChart(packet.originX(), packet.originZ(), cells);
            whaleId = packet.whaleId();
            stamp = packet.stamp();
        }
        revision = packet.revision();
        return chart;
    }

    public static int[] accept(WhaleChartCellsPacket packet) {
        if (chart == null || whaleId != packet.whaleId() || stamp != packet.stamp()) return null;
        byte[] cells = packet.cells();
        if (cells == null) return null;
        chart.writeRegion(packet.x0(), packet.z0(), packet.width(), packet.height(), cells);
        revision = Math.max(revision, packet.revision());
        return new int[]{packet.x0(), packet.z0(), packet.width(), packet.height()};
    }
}
