
package model;

import java.time.OffsetDateTime;
import java.time.Duration;
import java.math.BigDecimal;

public class TransaksiParkir {

    private int idTransaksi;
    private int idKendaraan;
    private int idSlot;
    private int idTarif;
    private OffsetDateTime waktuMasuk;
    private OffsetDateTime waktuKeluar;
    private BigDecimal totalBiaya;

    public TransaksiParkir() {
    }

    public TransaksiParkir(int idKendaraan,
                           int idSlot,
                           int idTarif,
                           OffsetDateTime waktuMasuk) {

        this.idKendaraan = idKendaraan;
        this.idSlot = idSlot;
        this.idTarif = idTarif;
        this.waktuMasuk = waktuMasuk;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public int getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(int idSlot) {
        this.idSlot = idSlot;
    }

    public int getIdTarif() {
        return idTarif;
    }

    public void setIdTarif(int idTarif) {
        this.idTarif = idTarif;
    }

    public OffsetDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public void setWaktuMasuk(OffsetDateTime waktuMasuk) {
        this.waktuMasuk = waktuMasuk;
    }

    public OffsetDateTime getWaktuKeluar() {
        return waktuKeluar;
    }

    public void setWaktuKeluar(OffsetDateTime waktuKeluar) {
        this.waktuKeluar = waktuKeluar;
    }

    public BigDecimal getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(BigDecimal totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public boolean isAktif() {
        return waktuKeluar == null;
    }

    public long getDurasiMenit() {

        OffsetDateTime akhir = isAktif()
                ? OffsetDateTime.now()
                : waktuKeluar;

        return Duration.between(waktuMasuk, akhir)
                .toMinutes();
    }
}
