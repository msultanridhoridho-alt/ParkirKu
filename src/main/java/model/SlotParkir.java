
package model;

public class SlotParkir {

    private int idSlot;
    private String nomorSlot;
    private int idJenis;
    private String keterangan;

    public SlotParkir() {
    }

    public SlotParkir(int idSlot, String nomorSlot,
                      int idJenis) {

        this(idSlot, nomorSlot, idJenis, "");
    }

    public SlotParkir(int idSlot, String nomorSlot,
                      int idJenis, String keterangan) {

        this.idSlot = idSlot;
        this.nomorSlot = nomorSlot;
        this.idJenis = idJenis;
        this.keterangan = keterangan;
    }

    public int getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(int idSlot) {
        this.idSlot = idSlot;
    }

    public String getNomorSlot() {
        return nomorSlot;
    }

    public void setNomorSlot(String nomorSlot) {
        this.nomorSlot = nomorSlot;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(int idJenis) {
        this.idJenis = idJenis;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
