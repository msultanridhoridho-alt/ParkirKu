
package model;

import java.math.BigDecimal;

public class TarifParkir {

    private int idTarif;
    private int idJenis;
    private BigDecimal tarifPerJam;

    public TarifParkir() {
    }

    public TarifParkir(int idTarif, int idJenis,
                       BigDecimal tarifPerJam) {
        this.idTarif = idTarif;
        this.idJenis = idJenis;
        this.tarifPerJam = tarifPerJam;
    }

    public int getIdTarif() {
        return idTarif;
    }

    public void setIdTarif(int idTarif) {
        this.idTarif = idTarif;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(int idJenis) {
        this.idJenis = idJenis;
    }

    public BigDecimal getTarifPerJam() {
        return tarifPerJam;
    }

    public void setTarifPerJam(BigDecimal tarifPerJam) {
        this.tarifPerJam = tarifPerJam;
    }
}

