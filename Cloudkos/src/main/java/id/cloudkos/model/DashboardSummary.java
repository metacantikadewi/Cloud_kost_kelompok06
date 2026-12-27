package id.cloudkos.model;

import java.math.BigDecimal;

/** Ringkasan angka utama untuk beranda pengelola kos. */
public record DashboardSummary(
        long emptyRooms,
        long occupiedRooms,
        long repairRooms,
        BigDecimal unpaidThisMonth,
        long newComplaints) {
}
