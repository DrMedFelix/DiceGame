package dicegame;

import org.apache.commons.math3.distribution.BinomialDistribution;

public class Bot extends Spieler {

    private double letzteWahrscheinlichkeitZweifeln;
    private double letzteWahrscheinlichkeitErhoehen;

    /**
     * true  = Wette erhöhen
     * false = Wette anzweifeln
     */
    public boolean treffeEntscheidung(Wette wette, int gesamtWuerfel) {

        Wette naechsteWette = erhoeheWette(wette);

        if (naechsteWette == null) {
            letzteWahrscheinlichkeitZweifeln = wahrscheinlichkeitWetteGehtNicht(wette, gesamtWuerfel);
            letzteWahrscheinlichkeitErhoehen = 0.0;
            return false;
        }

        letzteWahrscheinlichkeitZweifeln = wahrscheinlichkeitWetteGehtNicht(wette, gesamtWuerfel);
        letzteWahrscheinlichkeitErhoehen = wahrscheinlichkeitWetteGeht(naechsteWette, gesamtWuerfel);
        return letzteWahrscheinlichkeitErhoehen > letzteWahrscheinlichkeitZweifeln;
    }
    
    public double wahrscheinlichkeitWetteGehtNicht(Wette wette, int gesamtWuerfel) {

        int eigeneTreffer = zaehleEigeneTreffer(wette.getAugenzahl());
        int unbekannteWuerfel = ermittleUnbekannteWuerfel(gesamtWuerfel);
        int maximalErlaubteTreffer = wette.getAnzahl() - eigeneTreffer - 1;
        return kumulierteWahrscheinlichkeit(unbekannteWuerfel, maximalErlaubteTreffer);
    }
    
    public double wahrscheinlichkeitWetteGeht(Wette wette, int gesamtWuerfel) {

        int eigeneTreffer = zaehleEigeneTreffer(wette.getAugenzahl());
        int unbekannteWuerfel = ermittleUnbekannteWuerfel(gesamtWuerfel);
        int benoetigteTreffer = wette.getAnzahl() - eigeneTreffer;
        return 1.0 - kumulierteWahrscheinlichkeit(unbekannteWuerfel, benoetigteTreffer - 1);
    }
    
    public double getLetzteWahrscheinlichkeitZweifeln() {
        return letzteWahrscheinlichkeitZweifeln;
    }

    public double getLetzteWahrscheinlichkeitErhoehen() {
        return letzteWahrscheinlichkeitErhoehen;
    }
    
    private double kumulierteWahrscheinlichkeit(int n, int k) {

        if (n < 0) {
            throw new IllegalArgumentException("Anzahl unbekannter Würfel darf nicht negativ sein.");
        }

        if (k < 0) {
            return 0.0;
        }

        if (k >= n) {
            return 1.0;
        }

        BinomialDistribution verteilung = new BinomialDistribution(n, 1.0 / 6.0);

        return verteilung.cumulativeProbability(k);
    }
    
    private int zaehleEigeneTreffer(int augenzahl) {

        int treffer = 0;

        for (int wurf : getGewuerfelteWuerfel()) {
            if (wurf == augenzahl) {
                treffer++;
            }
        }
        return treffer;
    }

    private int ermittleUnbekannteWuerfel(int gesamtWuerfel) {

        int eigeneWuerfel = getGewuerfelteWuerfel().size();

        if (gesamtWuerfel < eigeneWuerfel) {
            throw new IllegalArgumentException(
                    "Gesamtwuerfelzahl ist kleiner als eigene Wuerfelzahl."
            );
        }
        return gesamtWuerfel - eigeneWuerfel;
    }

    public Wette erhoeheWette(Wette bisherigeWette) {

        if (bisherigeWette == null) {
            return new Wette(1, 1);
        }

        int menge = bisherigeWette.getAnzahl();
        int augenzahl = bisherigeWette.getAugenzahl();

        if (menge < 20) {
            return new Wette(augenzahl, menge + 1);
        }

        if (augenzahl < 6) {
            return new Wette(augenzahl + 1, menge);
        }

        return null;
    }
}