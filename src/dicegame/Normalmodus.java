/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package dicegame;

/**
 *
 * @author 2205t
 */
public class Normalmodus extends javax.swing.JInternalFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Normalmodus.class.getName());
    private HauptHintergrundFenster hauptFenster;
    private javax.swing.Timer botTimer;
    private Wette aktuelleGUIWette;
    private boolean wetteGestartet = false;
    private Spieler aktuellerWettsteller;
 
    // Reihenfolge: Spieler, Bot 1, Bot 2, Bot 3
    private final Spieler[] spieler = {new Spieler(), new Bot(), new Bot(), new Bot()};
    private final javax.swing.JTextField[][] felder = new javax.swing.JTextField[4][5];
    private GameController gameController;
 
    public Normalmodus() {
        initComponents();
        starteSpiel();
    }
 
    public Normalmodus(HauptHintergrundFenster hauptFenster) {
        initComponents();
        this.hauptFenster = hauptFenster;
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        ((javax.swing.plaf.basic.BasicInternalFrameUI) this.getUI()).setNorthPane(null);
        this.setBorder(null);
        starteSpiel();
    }
    
    
private void starteSpiel() {
    if (botTimer != null && botTimer.isRunning()) {
        botTimer.stop();
    }
    javax.swing.JPanel[] panels = {
        panelSpieler,
        panelBot1,
        panelBot2,
        panelBot3
    };
    // Panels vorbereiten
    for (int i = 0; i < 4; i++) {
        panels[i].removeAll();
        panels[i].setLayout(
                new java.awt.FlowLayout(
                        java.awt.FlowLayout.CENTER, 5, 2
                )
        );
    }
    
    User aktiverUser = UserVerwaltung.getInstance().getAktiverUser();
    if (aktiverUser != null) {
        spieler[0] = aktiverUser;
    if (aktiverUser.getName() != null && !aktiverUser.getName().isBlank()) {
        jLabel4.setText(aktiverUser.getName());
    }
    } else {
        jLabel4.setText("Spieler");
    }
    
    // Controller erstellen und würfeln
    gameController = new GameController(
            java.util.Arrays.asList(spieler)
    );
    gameController.wuerfeln();
    // Würfel anzeigen
    aktualisiereWuerfelAnzeige();
    // Wettkreislauf starten: Bot 3 eröffnet
    gameController.starteWettKreislauf();
    markiereAktivenSpieler(0);
    markiereAktivenSpieler(gameController.getSpielerAmZugIndex());
    fuegeSpielverlaufHinzu("Du eröffnest die Runde! Stelle deine erste Wette.");
    btnWetteAbschicken.setEnabled(true);
    btnWetteErhoehen.setEnabled(false);
    btnWetteAnzweifeln.setEnabled(false);
    sliderAugenzahl.setEnabled(true);
    sliderAnzahl.setEnabled(true);
    // Aktuelle Wette in der GUI anzeigen
    aktuelleGUIWette = gameController.getAktuelleWette();
    if (aktuelleGUIWette != null) {
        lblAktuelleWette.setText(
                "Aktuelle Wette: "
                + aktuelleGUIWette.getAnzahl()
                + " x "
                + aktuelleGUIWette.getAugenzahl()
        );
    }
    
    // Spieler eröffnet die Runde
    btnWetteAbschicken.setEnabled(true);
    btnWetteErhoehen.setEnabled(false);
    btnWetteAnzweifeln.setEnabled(false);
    sliderAugenzahl.setEnabled(true);
    sliderAnzahl.setEnabled(true);
    // Falls die Bots bereits angezweifelt haben:
    if (gameController.isRundeBeendet()) {
        aktualisiereWuerfelAnzeige();
    }
    // Panels neu zeichnen
    for (int i = 0; i < 4; i++) {
        panels[i].revalidate();
        panels[i].repaint();
    }
}

private void markiereAktivenSpieler(int aktiverIndex) {
    javax.swing.JLabel[] namensLabels = {
        jLabel4, // 0: Spieler / User
        jLabel2, // 1: Bot 1
        jLabel1, // 2: Bot 2
        jLabel3  // 3: Bot 3
    };

    javax.swing.border.Border aktiverRahmen =
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(46, 204, 113), 2);
    javax.swing.border.Border leererRahmen =
            javax.swing.BorderFactory.createEmptyBorder(2, 4, 2, 4);

    for (int i = 0; i < namensLabels.length; i++) {
        if (i == aktiverIndex) {
            namensLabels[i].setBorder(aktiverRahmen);
        } else {
            namensLabels[i].setBorder(leererRahmen);
        }
        namensLabels[i].revalidate();
        namensLabels[i].repaint();
    }
}

    private void zeigeBotZuegeMitRahmen(String ergebnis) {
    if (botTimer != null && botTimer.isRunning()) {
        botTimer.stop();
    }

    java.util.List<Integer> reihenfolge = new java.util.ArrayList<>();
    if (ergebnis != null) {
        for (String zeile : ergebnis.split("\\R")) {
            String z = zeile.trim();
            int idx = -1;
            if (z.startsWith("Bot 1")) idx = 1;
            else if (z.startsWith("Bot 2")) idx = 2;
            else if (z.startsWith("Bot 3")) idx = 3;
            else if (z.startsWith("Du") || z.startsWith("Neue Runde! Du")) idx = 0;

            if (idx != -1 && (reihenfolge.isEmpty() || reihenfolge.get(reihenfolge.size() - 1) != idx)) {
                reihenfolge.add(idx);
            }
        }
    }

    if (reihenfolge.size() <= 1) {
        markiereAktivenSpieler(gameController.getSpielerAmZugIndex());
        return;
    }

    markiereAktivenSpieler(reihenfolge.get(0));

    final int[] schritt = {1};
    botTimer = new javax.swing.Timer(800, e -> {
        if (schritt[0] < reihenfolge.size()) {
            markiereAktivenSpieler(reihenfolge.get(schritt[0]));
            schritt[0]++;
        } else {
            ((javax.swing.Timer) e.getSource()).stop();
            markiereAktivenSpieler(gameController.getSpielerAmZugIndex());
        }
    });
    botTimer.setInitialDelay(800);
    botTimer.start();
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        panelBot2 = new javax.swing.JPanel();
        panelBot1 = new javax.swing.JPanel();
        panelSpieler = new javax.swing.JPanel();
        panelBot3 = new javax.swing.JPanel();
        sliderAnzahl = new javax.swing.JSlider();
        btnWetteAbschicken = new javax.swing.JButton();
        btnWetteAnzweifeln = new javax.swing.JButton();
        btnWetteErhoehen = new javax.swing.JButton();
        lblAktuelleWette = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtSpielverlauf = new javax.swing.JTextArea();
        sliderAugenzahl = new javax.swing.JSlider();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(800, 600));

        jLabel1.setText("Bot 2");

        jLabel2.setText("Bot 1");

        jLabel3.setText("Bot 3");

        javax.swing.GroupLayout panelBot2Layout = new javax.swing.GroupLayout(panelBot2);
        panelBot2.setLayout(panelBot2Layout);
        panelBot2Layout.setHorizontalGroup(
            panelBot2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        panelBot2Layout.setVerticalGroup(
            panelBot2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 24, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelBot1Layout = new javax.swing.GroupLayout(panelBot1);
        panelBot1.setLayout(panelBot1Layout);
        panelBot1Layout.setHorizontalGroup(
            panelBot1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 96, Short.MAX_VALUE)
        );
        panelBot1Layout.setVerticalGroup(
            panelBot1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 33, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelSpielerLayout = new javax.swing.GroupLayout(panelSpieler);
        panelSpieler.setLayout(panelSpielerLayout);
        panelSpielerLayout.setHorizontalGroup(
            panelSpielerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 285, Short.MAX_VALUE)
        );
        panelSpielerLayout.setVerticalGroup(
            panelSpielerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 36, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelBot3Layout = new javax.swing.GroupLayout(panelBot3);
        panelBot3.setLayout(panelBot3Layout);
        panelBot3Layout.setHorizontalGroup(
            panelBot3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 133, Short.MAX_VALUE)
        );
        panelBot3Layout.setVerticalGroup(
            panelBot3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 23, Short.MAX_VALUE)
        );

        sliderAnzahl.setMajorTickSpacing(5);
        sliderAnzahl.setMaximum(20);
        sliderAnzahl.setMinimum(1);
        sliderAnzahl.setMinorTickSpacing(1);
        sliderAnzahl.setPaintLabels(true);
        sliderAnzahl.setPaintTicks(true);
        sliderAnzahl.setValue(1);

        btnWetteAbschicken.setText("Wette abschicken");
        btnWetteAbschicken.addActionListener(this::btnWetteAbschickenActionPerformed);

        btnWetteAnzweifeln.setText("Wette anzweifeln");
        btnWetteAnzweifeln.addActionListener(this::btnWetteAnzweifelnActionPerformed);

        btnWetteErhoehen.setText("Wette erhöhen");
        btnWetteErhoehen.addActionListener(this::btnWetteErhoehenActionPerformed);

        lblAktuelleWette.setText("Akutelle Wette:");

        lblStatus.setText("Status/Ergebnis");

        txtSpielverlauf.setEditable(false);
        txtSpielverlauf.setColumns(20);
        txtSpielverlauf.setLineWrap(true);
        txtSpielverlauf.setRows(5);
        txtSpielverlauf.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtSpielverlauf);

        sliderAugenzahl.setMajorTickSpacing(1);
        sliderAugenzahl.setMaximum(6);
        sliderAugenzahl.setMinimum(1);
        sliderAugenzahl.setPaintLabels(true);
        sliderAugenzahl.setPaintTicks(true);
        sliderAugenzahl.setValue(1);

        jLabel4.setText("Spieler");

        jLabel5.setText("Würfelanzahl");

        jLabel6.setText("Augenzahl");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnWetteAbschicken)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnWetteAnzweifeln)
                        .addGap(18, 18, 18)
                        .addComponent(btnWetteErhoehen))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(sliderAnzahl, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(panelBot1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(100, 100, 100)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblAktuelleWette)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(panelBot3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel3))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(panelSpieler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(lblStatus))
                                        .addGap(0, 166, Short.MAX_VALUE))))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(sliderAugenzahl, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(392, 392, 392)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(panelBot2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(275, 275, 275))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(364, 364, 364))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(250, 250, 250)
                            .addComponent(jLabel2))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(243, 243, 243)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(panelBot3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(panelBot1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panelBot2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(lblAktuelleWette)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(78, 78, 78)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(panelSpieler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(112, 112, 112)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(sliderAnzahl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(sliderAugenzahl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnWetteAbschicken)
                    .addComponent(btnWetteAnzweifeln)
                    .addComponent(btnWetteErhoehen))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnWetteAbschickenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWetteAbschickenActionPerformed
     verarbeiteMeineWette();
    }//GEN-LAST:event_btnWetteAbschickenActionPerformed
    private void botReagiertAufWette() {
    Bot bot = (Bot) spieler[1];
    boolean botGlaubt =
            gameController.botGlaubtUndErhoeht(bot);
    if (botGlaubt) {
        // Bot glaubt und hat erhöht
        aktuelleGUIWette = gameController.getAktuelleWette();
        aktuellerWettsteller = bot;
        lblAktuelleWette.setText("Bot erhöht: "+ aktuelleGUIWette.getAnzahl()+ " x "+ aktuelleGUIWette.getAugenzahl());
        fuegeSpielverlaufHinzu("Bot 1 glaubt. Du kannst erhöhen oder anzweifeln.");
    } else {
        // Bot zweifelt die Spielerwette an
        boolean wetteRichtig =
                gameController.wettBewertungsCheck(aktuelleGUIWette,spieler[0],bot);
        aktualisiereWuerfelAnzeige();
        int treffer = gameController.zaehleAugenzahl(aktuelleGUIWette.getAugenzahl());
        if (wetteRichtig) {
            fuegeSpielverlaufHinzu("Wette stimmt! Bot 1 verliert einen Würfel. Treffer: "+ treffer);
        } else {
            fuegeSpielverlaufHinzu(
                    "Wette falsch! Du verlierst einen Würfel. Treffer: "
                    + treffer
            );
        }
    }
}
    
    private void aktualisiereWuerfelAnzeige() {

    javax.swing.JPanel[] panels = {
        panelSpieler,
        panelBot1,
        panelBot2,
        panelBot3
    };

    for (int i = 0; i < 4; i++) {
        panels[i].removeAll();
        panels[i].setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 2));

        java.util.List<Integer> wuerfe =
                spieler[i].getGewuerfelteWuerfel();
        int anzahl = Math.min(spieler[i].getWuerfelAnzahl(),wuerfe.size());

        for (int j = 0; j < anzahl; j++) {
            felder[i][j] = new javax.swing.JTextField(2);
            felder[i][j].setEditable(false);
            felder[i][j].setHorizontalAlignment(javax.swing.JTextField.CENTER);
            if(i == 0) {
                felder[i][j].setText(String.valueOf(wuerfe.get(j)));
                felder[i][j].setBackground(java.awt.Color.WHITE); //0 = Spieler!!!
            } else {
                felder[i][j].setText("?");
            }
            panels[i].add(felder[i][j]);
        }
        panels[i].revalidate();
        panels[i].repaint();
    }
}
    
    private void verarbeiteMeineWette() {
        int augenzahl = sliderAugenzahl.getValue();
        int anzahl = sliderAnzahl.getValue();
        Wette neueWette = new Wette(augenzahl, anzahl);
        boolean warEroeffnung = gameController.getAktuelleWette() == null;
        boolean erfolgreich = gameController.spielerErhoehtWette(neueWette);
        if (!erfolgreich) {
            fuegeSpielverlaufHinzu("Die Wette ist ungültig oder nicht hoch genug!");
            return;
        }
        btnWetteAbschicken.setEnabled(false);
        btnWetteErhoehen.setEnabled(false);
        btnWetteAnzweifeln.setEnabled(false);
        sliderAugenzahl.setEnabled(false);
        sliderAnzahl.setEnabled(false);
        // Eigene Wette als erste Zeile in die Meldungen schreiben
        String eigeneWette = (warEroeffnung ? "Du eröffnest mit " : "Du erhöhst auf ")
                + anzahl + "x die " + augenzahl + "\n";
        String ergebnis = eigeneWette + gameController.verarbeiteBotZuegeBisSpieler();
        aktuelleGUIWette = gameController.getAktuelleWette();
        if (aktuelleGUIWette != null) {
            lblAktuelleWette.setText(aktuelleGUIWette.getAnzahl() + "x die " + aktuelleGUIWette.getAugenzahl());
        }
    
    fuegeSpielverlaufHinzu(ergebnis);
    aktualisiereWuerfelAnzeige();

    if (gameController.isRundeBeendet()) {
        btnWetteAbschicken.setEnabled(false);
        btnWetteErhoehen.setEnabled(false);
        btnWetteAnzweifeln.setEnabled(false);
        sliderAugenzahl.setEnabled(false);
        sliderAnzahl.setEnabled(false);
        zeigeSpielEndePopup();
        zeigeNachSpielOptionen();
        return;
    } else if (gameController.istSpielerAmZug()) {
        sliderAugenzahl.setEnabled(true);
        sliderAnzahl.setEnabled(true);
        if (gameController.getAktuelleWette() == null) {
            btnWetteAbschicken.setEnabled(true);
            btnWetteErhoehen.setEnabled(false);
            btnWetteAnzweifeln.setEnabled(false);
        } else {
            btnWetteAbschicken.setEnabled(false);
            btnWetteErhoehen.setEnabled(true);
            btnWetteAnzweifeln.setEnabled(true);
        }
    } else {
        btnWetteAbschicken.setEnabled(false);
        btnWetteErhoehen.setEnabled(false);
        btnWetteAnzweifeln.setEnabled(false);
        sliderAugenzahl.setEnabled(false);
        sliderAnzahl.setEnabled(false);
    }
    System.out.println(ergebnis);
    markiereAktivenSpieler(gameController.getSpielerAmZugIndex());
    zeigeBotZuegeMitRahmen(ergebnis);
}

    
    private void btnWetteAnzweifelnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWetteAnzweifelnActionPerformed
    String ergebnis = gameController.spielerZweifeltAn();
    fuegeSpielverlaufHinzu(ergebnis);
    aktuelleGUIWette = gameController.getAktuelleWette();
    
    if (aktuelleGUIWette != null) {
        lblAktuelleWette.setText(aktuelleGUIWette.getAnzahl() + "x die " + aktuelleGUIWette.getAugenzahl());
    }
    aktualisiereWuerfelAnzeige();

    if (gameController.isRundeBeendet()) {
        btnWetteAbschicken.setEnabled(false);
        btnWetteErhoehen.setEnabled(false);
        btnWetteAnzweifeln.setEnabled(false);
        sliderAugenzahl.setEnabled(false);
        sliderAnzahl.setEnabled(false);
        zeigeSpielEndePopup();
        zeigeNachSpielOptionen();
        return;
    } else if (gameController.istSpielerAmZug()) {
        sliderAugenzahl.setEnabled(true);
        sliderAnzahl.setEnabled(true);
        if (gameController.getAktuelleWette() == null) {
            btnWetteAbschicken.setEnabled(true);
            btnWetteErhoehen.setEnabled(false);
            btnWetteAnzweifeln.setEnabled(false);
        } else {
            btnWetteAbschicken.setEnabled(false);
            btnWetteErhoehen.setEnabled(true);
            btnWetteAnzweifeln.setEnabled(true);
        }
    } else {
        btnWetteAbschicken.setEnabled(false);
        btnWetteErhoehen.setEnabled(false);
        btnWetteAnzweifeln.setEnabled(false);
    }

    System.out.println(ergebnis);
    markiereAktivenSpieler(gameController.getSpielerAmZugIndex());
    }//GEN-LAST:event_btnWetteAnzweifelnActionPerformed

    private void btnWetteErhoehenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWetteErhoehenActionPerformed
       verarbeiteMeineWette();
    }//GEN-LAST:event_btnWetteErhoehenActionPerformed

    private void fuegeSpielverlaufHinzu(String text) {

    if (text == null || text.isBlank()) {
        return;
    }

    txtSpielverlauf.append(text);

    // Falls der Text nicht mit Zeilenumbruch endet
    if (!text.endsWith("\n")) {
        txtSpielverlauf.append("\n");
    }

    txtSpielverlauf.append("\n");

    // Automatisch nach unten scrollen
    txtSpielverlauf.setCaretPosition(
            txtSpielverlauf.getDocument().getLength()
    );
}
    
    private void zeigeSpielEndePopup() {
    if (botTimer != null && botTimer.isRunning()) {
        botTimer.stop();
    }
    markiereAktivenSpieler(-1);

    boolean spielerHatGewonnen = spieler[0].getWuerfelAnzahl() > 0;

    String nachricht = spielerHatGewonnen
            ? "Du hast das Spiel gewonnen!"
            : "Du hast alle Würfel verloren und das Spiel verloren.";
    String titel = spielerHatGewonnen ? "Gewonnen!" : "Verloren!";
    int typ = spielerHatGewonnen
            ? javax.swing.JOptionPane.INFORMATION_MESSAGE
            : javax.swing.JOptionPane.WARNING_MESSAGE;

    javax.swing.JOptionPane.showMessageDialog(this, nachricht, titel, typ);
}

private void zeigeNachSpielOptionen() {
    String[] optionen = {"Neues Spiel starten", "Ins Hauptmenü gehen"};

    int auswahl = javax.swing.JOptionPane.showOptionDialog(
            this,
            "Auswahl?",
            "Auswahl?",
            javax.swing.JOptionPane.DEFAULT_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null,
            optionen,
            optionen[0]
    );

    if (auswahl == 0) {
        neuesSpielStarten();
    } else {
        zurueckInsHauptmenue();
    }
}

private void neuesSpielStarten() {
    for (int i = 0; i < spieler.length; i++) {
        if (i == 0 && spieler[0] != null) {
            spieler[0].setWuerfelAnzahl(GameController.WUERFEL_PRO_SPIELER);
        } else {
            spieler[i] = new Bot();
        }
    }
    starteSpiel();
}

private void zurueckInsHauptmenue() {
    if (botTimer != null && botTimer.isRunning()) {
        botTimer.stop();
    }
    if (spieler[0] != null) {
        spieler[0].setWuerfelAnzahl(GameController.WUERFEL_PRO_SPIELER);
    }
    HauptMenue menue = new HauptMenue();
    menue.setVisible(true);

    HauptMenue naechstesFenster = new HauptMenue(hauptFenster); 
    if (hauptFenster != null) {
        hauptFenster.zeigeNaechstesFenster(this, naechstesFenster);
    }       
}

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Normalmodus().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnWetteAbschicken;
    private javax.swing.JButton btnWetteAnzweifeln;
    private javax.swing.JButton btnWetteErhoehen;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAktuelleWette;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel panelBot1;
    private javax.swing.JPanel panelBot2;
    private javax.swing.JPanel panelBot3;
    private javax.swing.JPanel panelSpieler;
    private javax.swing.JSlider sliderAnzahl;
    private javax.swing.JSlider sliderAugenzahl;
    private javax.swing.JTextArea txtSpielverlauf;
    // End of variables declaration//GEN-END:variables
}
