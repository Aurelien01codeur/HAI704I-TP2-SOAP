package fr.umontpellier.hai704i.agence.gui;

import fr.umontpellier.hai704i.agence.client.RefusPartenariatClientException;
import fr.umontpellier.hai704i.agence.client.RefusReservationClientException;
import fr.umontpellier.hai704i.agence.metier.ConfirmationAgence;
import fr.umontpellier.hai704i.agence.metier.OffreAgence;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FenetreAgenceSwing extends JFrame {

    private final ServiceRechercheAgence serviceRecherche;
    private final List<OffreAgence> offresCourantes = new ArrayList<>();

    private final JTextField champVille = new JTextField("Montpellier", 12);
    private final JTextField champArrivee = new JTextField("2027-07-01", 10);
    private final JTextField champDepart = new JTextField("2027-07-03", 10);
    private final JTextField champPersonnes = new JTextField("2", 4);
    private final JTextField champEtoilesMin = new JTextField("0", 4);
    private final JTextField champPrixMax = new JTextField("0", 7);

    private final DefaultTableModel modeleTable = new DefaultTableModel(
        new Object[]{"Hotel", "Ville", "Etoiles", "Categorie", "Cap.", "Prix total", "Reference offre", "Endpoint"},
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableOffres = new JTable(modeleTable);

    private final JTextField champOffreSelectionnee = new JTextField(20);
    private final JTextField champEndpointSelectionne = new JTextField(24);
    private final JTextField champNomClient = new JTextField("Dupont", 12);
    private final JTextField champPrenomClient = new JTextField("Claire", 12);
    private final JTextField champCarte = new JTextField("4111111111111111", 16);
    private final JTextField champMois = new JTextField("12", 3);
    private final JTextField champAnnee = new JTextField("2028", 5);
    private final JTextField champCvc = new JTextField("123", 4);
    private final JTextField champCleIdempotence = new JTextField(genererCle(), 18);

    private final JTextField champNumeroChambrePhoto = new JTextField("101", 6);
    private final JCheckBox caseMtom = new JCheckBox("MTOM / XOP", true);
    private final JLabel etiquetteApercuPhoto = new JLabel("Aucune photo chargee", JLabel.CENTER);
    private final JTextArea zoneJournal = new JTextArea(6, 60);

    public FenetreAgenceSwing(ServiceRechercheAgence serviceRecherche) {
        super("Agence de Voyage - " + serviceRecherche.getIdentifiantAgence());
        this.serviceRecherche = serviceRecherche;
        initialiserComposants();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private static String genererCle() {
        return "CLE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void initialiserComposants() {
        setLayout(new BorderLayout(8, 8));

        JPanel panneauRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panneauRecherche.setBorder(BorderFactory.createTitledBorder("Recherche d'offres"));
        panneauRecherche.add(new JLabel("Ville:"));
        panneauRecherche.add(champVille);
        panneauRecherche.add(new JLabel("Arrivee:"));
        panneauRecherche.add(champArrivee);
        panneauRecherche.add(new JLabel("Depart:"));
        panneauRecherche.add(champDepart);
        panneauRecherche.add(new JLabel("Pers.:"));
        panneauRecherche.add(champPersonnes);
        panneauRecherche.add(new JLabel("Etoiles min:"));
        panneauRecherche.add(champEtoilesMin);
        panneauRecherche.add(new JLabel("Prix max:"));
        panneauRecherche.add(champPrixMax);

        JButton boutonRechercher = new JButton("Rechercher");
        boutonRechercher.addActionListener(e -> lancerRecherche());
        panneauRecherche.add(boutonRechercher);
        add(panneauRecherche, BorderLayout.NORTH);

        tableOffres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableOffres.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                synchroniserSelection();
            }
        });
        JScrollPane scrollTable = new JScrollPane(tableOffres);
        scrollTable.setPreferredSize(new Dimension(780, 180));

        JPanel panneauReservation = new JPanel(new GridLayout(0, 4, 6, 4));
        panneauReservation.setBorder(BorderFactory.createTitledBorder("Reservation (idempotente)"));
        champOffreSelectionnee.setEditable(false);
        champEndpointSelectionne.setEditable(false);
        panneauReservation.add(new JLabel("Offre:"));
        panneauReservation.add(champOffreSelectionnee);
        panneauReservation.add(new JLabel("Endpoint:"));
        panneauReservation.add(champEndpointSelectionne);
        panneauReservation.add(new JLabel("Nom client:"));
        panneauReservation.add(champNomClient);
        panneauReservation.add(new JLabel("Prenom client:"));
        panneauReservation.add(champPrenomClient);
        panneauReservation.add(new JLabel("Carte fictive:"));
        panneauReservation.add(champCarte);
        panneauReservation.add(new JLabel("Exp. (MM/AAAA):"));
        JPanel expPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        expPanel.add(champMois);
        expPanel.add(champAnnee);
        panneauReservation.add(expPanel);
        panneauReservation.add(new JLabel("CVC:"));
        panneauReservation.add(champCvc);
        panneauReservation.add(new JLabel("Cle idempotence:"));
        panneauReservation.add(champCleIdempotence);

        JPanel panneauActionsResa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton boutonNouvelleCle = new JButton("Nouvelle cle");
        boutonNouvelleCle.addActionListener(e -> champCleIdempotence.setText(genererCle()));
        JButton boutonReserver = new JButton("Reserver");
        boutonReserver.addActionListener(e -> lancerReservation());
        panneauActionsResa.add(boutonNouvelleCle);
        panneauActionsResa.add(boutonReserver);

        JPanel blocBasGauche = new JPanel(new BorderLayout());
        blocBasGauche.add(panneauReservation, BorderLayout.CENTER);
        blocBasGauche.add(panneauActionsResa, BorderLayout.SOUTH);

        JSplitPane splitGauche = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTable, blocBasGauche);
        splitGauche.setResizeWeight(0.55);

        JPanel panneauPhoto = new JPanel(new BorderLayout(6, 6));
        panneauPhoto.setBorder(BorderFactory.createTitledBorder("Photo de chambre"));
        JPanel controlesPhoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        controlesPhoto.add(new JLabel("Chambre:"));
        controlesPhoto.add(champNumeroChambrePhoto);
        controlesPhoto.add(caseMtom);
        JButton boutonChargerPhoto = new JButton("Charger");
        boutonChargerPhoto.addActionListener(e -> lancerChargementPhoto());
        controlesPhoto.add(boutonChargerPhoto);
        panneauPhoto.add(controlesPhoto, BorderLayout.NORTH);

        etiquetteApercuPhoto.setPreferredSize(new Dimension(280, 190));
        panneauPhoto.add(etiquetteApercuPhoto, BorderLayout.CENTER);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitGauche, panneauPhoto);
        splitPrincipal.setResizeWeight(0.70);
        add(splitPrincipal, BorderLayout.CENTER);

        zoneJournal.setEditable(false);
        JScrollPane scrollJournal = new JScrollPane(zoneJournal);
        scrollJournal.setBorder(BorderFactory.createTitledBorder("Journal"));
        add(scrollJournal, BorderLayout.SOUTH);
    }

    private void synchroniserSelection() {
        int idx = tableOffres.getSelectedRow();
        if (idx >= 0 && idx < offresCourantes.size()) {
            OffreAgence offre = offresCourantes.get(idx);
            champOffreSelectionnee.setText(offre.getIdentifiantOffre());
            champEndpointSelectionne.setText(offre.getUrlHotel());
        }
    }

    private void journaliser(String message) {
        SwingUtilities.invokeLater(() -> {
            zoneJournal.append(message + "\n");
            zoneJournal.setCaretPosition(zoneJournal.getDocument().getLength());
        });
    }

    private void lancerRecherche() {
        String ville = champVille.getText().trim();
        String arrivee = champArrivee.getText().trim();
        String depart = champDepart.getText().trim();
        int pers = parseEntier(champPersonnes.getText(), 1);
        int etoiles = parseEntier(champEtoilesMin.getText(), 0);
        double prixMax = parseDouble(champPrixMax.getText(), 0.0);

        // Execution hors EDT pour garder la fenetre reactive.
        new SwingWorker<List<OffreAgence>, Void>() {
            @Override
            protected List<OffreAgence> doInBackground() {
                return serviceRecherche.rechercherOffres(ville, arrivee, depart, pers, etoiles, prixMax);
            }

            @Override
            protected void done() {
                try {
                    List<OffreAgence> resultats = get();
                    offresCourantes.clear();
                    offresCourantes.addAll(resultats);
                    modeleTable.setRowCount(0);
                    for (OffreAgence o : resultats) {
                        modeleTable.addRow(new Object[]{
                            o.getNomHotel(), o.getVille(), o.getEtoiles(), o.getCategorieChambre(),
                            o.getCapaciteMax(), String.format("%.2f EUR", o.getPrixTotal()),
                            o.getIdentifiantOffre(), o.getUrlHotel()
                        });
                    }
                    if (!resultats.isEmpty()) {
                        tableOffres.setRowSelectionInterval(0, 0);
                    }
                    journaliser("Recherche terminee : " + resultats.size() + " offre(s) trouvee(s).");
                } catch (Exception ex) {
                    journaliser("Erreur recherche : " + ex.getMessage());
                    JOptionPane.showMessageDialog(FenetreAgenceSwing.this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void lancerReservation() {
        String offreId = champOffreSelectionnee.getText().trim();
        if (offreId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selectionnez d'abord une offre dans le tableau.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String urlHotel = champEndpointSelectionne.getText().trim();
        String cle = champCleIdempotence.getText().trim();
        String nom = champNomClient.getText().trim();
        String prenom = champPrenomClient.getText().trim();
        int pers = parseEntier(champPersonnes.getText(), 1);
        String carte = champCarte.getText().trim();
        int mois = parseEntier(champMois.getText(), 12);
        int annee = parseEntier(champAnnee.getText(), 2028);
        String cvc = champCvc.getText().trim();
        String arrivee = champArrivee.getText().trim();
        String depart = champDepart.getText().trim();

        new SwingWorker<ConfirmationAgence, Void>() {
            @Override
            protected ConfirmationAgence doInBackground() throws RefusReservationClientException {
                return serviceRecherche.reserverOffre(
                    urlHotel, cle, offreId, arrivee, depart, nom, prenom, pers, carte, mois, annee, cvc
                );
            }

            @Override
            protected void done() {
                try {
                    ConfirmationAgence conf = get();
                    journaliser("Reservation [" + conf.getStatut() + "] ref=" + conf.getReferenceReservation()
                            + " cle=" + conf.getCleIdempotence() + " (" + conf.getPrixTotal() + " EUR)");
                    JOptionPane.showMessageDialog(
                        FenetreAgenceSwing.this,
                        "Statut : " + conf.getStatut() + "\nReference : " + conf.getReferenceReservation()
                            + "\nClient : " + conf.getNomClient() + "\nTotal : " + conf.getPrixTotal() + " EUR",
                        "Confirmation reservation",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    journaliser("Refus reservation : " + ex.getMessage());
                    JOptionPane.showMessageDialog(FenetreAgenceSwing.this, ex.getMessage(), "Reservation refusee", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void lancerChargementPhoto() {
        String urlHotel = champEndpointSelectionne.getText().trim();
        String numChambre = champNumeroChambrePhoto.getText().trim();
        boolean mtom = caseMtom.isSelected();

        new SwingWorker<byte[], Void>() {
            private long dureeMs;

            @Override
            protected byte[] doInBackground() throws RefusPartenariatClientException {
                long debut = System.nanoTime();
                byte[] img = serviceRecherche.recupererPhotoChambre(urlHotel, numChambre, mtom);
                dureeMs = (System.nanoTime() - debut) / 1_000_000L;
                return img;
            }

            @Override
            protected void done() {
                try {
                    byte[] octets = get();
                    ImageIcon brute = new ImageIcon(octets);
                    Image redim = brute.getImage().getScaledInstance(260, 175, Image.SCALE_SMOOTH);
                    etiquetteApercuPhoto.setText(null);
                    etiquetteApercuPhoto.setIcon(new ImageIcon(redim));
                    journaliser("Photo ch." + numChambre + " chargee (" + octets.length + " o, " + dureeMs + " ms, MTOM=" + mtom + ").");
                } catch (Exception ex) {
                    journaliser("Erreur chargement photo : " + ex.getMessage());
                }
            }
        }.execute();
    }

    private static int parseEntier(String texte, int defaut) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (Exception ex) {
            return defaut;
        }
    }

    private static double parseDouble(String texte, double defaut) {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (Exception ex) {
            return defaut;
        }
    }

    public void afficher() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
