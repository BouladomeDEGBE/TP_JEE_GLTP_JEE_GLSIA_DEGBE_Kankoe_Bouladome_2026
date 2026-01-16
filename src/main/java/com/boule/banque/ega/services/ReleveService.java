
        package com.boule.banque.ega.services;

import com.boule.banque.ega.enums.TypeTransaction;
import com.boule.banque.ega.exceptions.compte.CompteNotFoundException;
import com.boule.banque.ega.repositories.CompteRepository;
import com.boule.banque.ega.repositories.TransactionRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReleveService {

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_SIMPLE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Transactional(readOnly = true)
    public byte[] genererReleve(String numeroCompte, LocalDateTime dateDebut, LocalDateTime dateFin) {
        log.info("Génération du relevé pour le compte {} du {} au {}", numeroCompte, dateDebut, dateFin);

        com.boule.banque.ega.entities.Compte compte = compteRepository.findByNumeroCompte(numeroCompte)
                .orElseThrow(() -> new CompteNotFoundException(numeroCompte));

        List<com.boule.banque.ega.entities.Transaction> transactions = transactionRepository
                .findByNumeroCompteAndDateBetween(numeroCompte, dateDebut, dateFin);

        BigDecimal soldeActuel = tryInvokeBigDecimal(compte, "getSolde", "getBalance", "getSoldeCompte");
        if (soldeActuel == null) soldeActuel = BigDecimal.ZERO;
        BigDecimal soldeFinal = soldeActuel;
        BigDecimal soldeInitial = calculerSoldeInitial(compte, dateDebut);

        return genererPDF(compte, transactions, dateDebut, dateFin, soldeInitial, soldeFinal);
    }

    private BigDecimal calculerSoldeInitial(com.boule.banque.ega.entities.Compte compte, LocalDateTime dateDebut) {
        BigDecimal soldeActuel = tryInvokeBigDecimal(compte, "getSolde", "getBalance", "getSoldeCompte");
        if (soldeActuel == null) soldeActuel = BigDecimal.ZERO;

        List<com.boule.banque.ega.entities.Transaction> transactionsApres = transactionRepository
                .findByNumeroCompteAndDateBetween(tryInvokeString(compte, "getNumeroCompte", "getNumero", "getNumeroCompteString"),
                        dateDebut, LocalDateTime.now());

        String numero = tryInvokeString(compte, "getNumeroCompte", "getNumero", "getNumeroCompteString");

        for (com.boule.banque.ega.entities.Transaction transaction : transactionsApres) {
            String srcNum = tryGetCompteNumeroFromTransaction(transaction, "getCompteSource", "getSource", "getSourceCompte", "getCompte");
            String destNum = tryGetCompteNumeroFromTransaction(transaction, "getCompteDestination", "getDestination", "getDestinationCompte");

            TypeTransaction type = tryInvokeEnum(transaction, TypeTransaction.class, "getType", "getTypeTransaction");
            BigDecimal montant = tryInvokeBigDecimal(transaction, "getMontant", "getAmount");

            if (srcNum != null && srcNum.equals(numero)) {
                if (type == TypeTransaction.RETRAIT || type == TypeTransaction.VIREMENT) {
                    soldeActuel = soldeActuel.add(montant != null ? montant : BigDecimal.ZERO);
                } else if (type == TypeTransaction.DEPOT) {
                    soldeActuel = soldeActuel.subtract(montant != null ? montant : BigDecimal.ZERO);
                }
            }

            if (destNum != null && destNum.equals(numero)) {
                soldeActuel = soldeActuel.subtract(montant != null ? montant : BigDecimal.ZERO);
            }
        }

        return soldeActuel;
    }

    private byte[] genererPDF(com.boule.banque.ega.entities.Compte compte, List<com.boule.banque.ega.entities.Transaction> transactions,
                              LocalDateTime dateDebut, LocalDateTime dateFin,
                              BigDecimal soldeInitial, BigDecimal soldeFinal) {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            ajouterEntete(document, compte, dateDebut, dateFin);
            ajouterInfosCompte(document, compte, soldeInitial, soldeFinal);
            ajouterTableauTransactions(document, transactions, tryInvokeString(compte, "getNumeroCompte", "getNumero"));
            ajouterPiedDePage(document);

            document.close();

            log.info("Relevé généré avec succès pour le compte {}", tryInvokeString(compte, "getNumeroCompte", "getNumero"));
        } catch (Exception e) {
            log.error("Erreur lors de la génération du relevé PDF", e);
            throw new RuntimeException("Erreur lors de la génération du relevé", e);
        }

        return baos.toByteArray();
    }

    private void ajouterEntete(Document document, com.boule.banque.ega.entities.Compte compte,
                               LocalDateTime dateDebut, LocalDateTime dateFin) {

        Paragraph titre = new Paragraph("RELEVÉ BANCAIRE")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(titre);

        Paragraph banque = new Paragraph("BANQUE EGA")
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(banque);

        Paragraph periode = new Paragraph(
                String.format("Période du %s au %s",
                        dateDebut.format(DATE_SIMPLE),
                        dateFin.format(DATE_SIMPLE)))
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(periode);
    }

    private void ajouterInfosCompte(Document document, com.boule.banque.ega.entities.Compte compte,
                                    BigDecimal soldeInitial, BigDecimal soldeFinal) {

        document.add(new Paragraph("INFORMATIONS DU COMPTE")
                .setFontSize(14)
                .setBold()
                .setMarginTop(10)
                .setMarginBottom(10));

        Table table = new Table(2);
        table.setWidth(UnitValue.createPercentValue(100));

        table.addCell(new Cell().add(new Paragraph("Titulaire :").setBold()));
        String titulaire = tryGetProprietaireNom(compte);
        table.addCell(new Cell().add(new Paragraph(titulaire != null ? titulaire : "-")));

        table.addCell(new Cell().add(new Paragraph("Numéro de compte :").setBold()));
        table.addCell(new Cell().add(new Paragraph(tryInvokeString(compte, "getNumeroCompte", "getNumero"))));

        table.addCell(new Cell().add(new Paragraph("Type de compte :").setBold()));
        String type = tryInvokeString(compte, "getTypeCompte", "getType");
        table.addCell(new Cell().add(new Paragraph(type != null ? type : "-")));

        table.addCell(new Cell().add(new Paragraph("Solde initial :").setBold()));
        table.addCell(new Cell().add(new Paragraph(String.format("%.2f FCFA", soldeInitial != null ? soldeInitial : BigDecimal.ZERO))));

        table.addCell(new Cell().add(new Paragraph("Solde final :").setBold()));
        table.addCell(new Cell().add(new Paragraph(String.format("%.2f FCFA", soldeFinal != null ? soldeFinal : BigDecimal.ZERO)).setBold()));

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    private void ajouterTableauTransactions(Document document, List<com.boule.banque.ega.entities.Transaction> transactions,
                                            String numeroCompte) {

        document.add(new Paragraph("LISTE DES OPÉRATIONS")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10));

        if (transactions == null || transactions.isEmpty()) {
            document.add(new Paragraph("Aucune opération sur cette période.")
                    .setItalic()
                    .setTextAlignment(TextAlignment.CENTER));
            return;
        }

        float[] columnWidths = {15f, 20f, 35f, 15f, 15f};
        Table table = new Table(columnWidths);
        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell(new Cell().add(new Paragraph("Date").setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Type").setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Description").setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Débit").setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Crédit").setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER));

        for (com.boule.banque.ega.entities.Transaction transaction : transactions) {
            LocalDateTime date = tryInvokeDateTime(transaction, "getDate", "getCreatedAt", "getTimestamp");
            String dateStr = date != null ? date.format(DATE_FORMATTER) : "-";
            table.addCell(new Cell().add(new Paragraph(dateStr)).setFontSize(10));

            TypeTransaction type = tryInvokeEnum(transaction, TypeTransaction.class, "getType", "getTypeTransaction");
            table.addCell(new Cell().add(new Paragraph(type != null ? type.toString() : "-")).setFontSize(10));

            String desc = tryInvokeString(transaction, "getDescription", "getLibelle", "getLabel");
            table.addCell(new Cell().add(new Paragraph(desc != null ? desc : "-")).setFontSize(10));

            String srcNum = tryGetCompteNumeroFromTransaction(transaction, "getCompteSource", "getSource", "getSourceCompte", "getCompte");
            BigDecimal montant = tryInvokeBigDecimal(transaction, "getMontant", "getAmount");

            boolean estDebit = srcNum != null && srcNum.equals(numeroCompte)
                    && (type == TypeTransaction.RETRAIT || type == TypeTransaction.VIREMENT);

            if (estDebit) {
                table.addCell(new Cell().add(new Paragraph(String.format("%.2f", montant != null ? montant : BigDecimal.ZERO)))
                        .setFontSize(10)
                        .setTextAlignment(TextAlignment.RIGHT)
                        .setFontColor(ColorConstants.RED));
                table.addCell(new Cell().add(new Paragraph("-"))
                        .setFontSize(10)
                        .setTextAlignment(TextAlignment.RIGHT));
            } else {
                table.addCell(new Cell().add(new Paragraph("-"))
                        .setFontSize(10)
                        .setTextAlignment(TextAlignment.RIGHT));
                table.addCell(new Cell().add(new Paragraph(String.format("%.2f", montant != null ? montant : BigDecimal.ZERO)))
                        .setFontSize(10)
                        .setTextAlignment(TextAlignment.RIGHT)
                        .setFontColor(ColorConstants.GREEN));
            }
        }

        document.add(table);
    }

    private void ajouterPiedDePage(Document document) {
        document.add(new Paragraph("\n"));
        document.add(new Paragraph("Banque EGA - Tous droits réservés")
                .setFontSize(10)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(20));

        document.add(new Paragraph("Date d'édition : " + LocalDateTime.now().format(DATE_FORMATTER))
                .setFontSize(10)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER));
    }

    /* Helpers réflexifs */

    private Object tryInvokeObject(Object target, String... methodNames) {
        if (target == null) return null;
        for (String name : methodNames) {
            try {
                Method method = target.getClass().getMethod(name);
                return method.invoke(target);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <T> T tryInvoke(Object target, Class<T> clazz, String... methodNames) {
        Object o = tryInvokeObject(target, methodNames);
        return o != null ? (T) o : null;
    }

    private String tryInvokeString(Object target, String... methodNames) {
        Object o = tryInvokeObject(target, methodNames);
        return o != null ? o.toString() : null;
    }

    private LocalDateTime tryInvokeDateTime(Object target, String... methodNames) {
        Object o = tryInvokeObject(target, methodNames);
        if (o instanceof LocalDateTime) return (LocalDateTime) o;
        return null;
    }

    private BigDecimal tryInvokeBigDecimal(Object target, String... methodNames) {
        Object o = tryInvokeObject(target, methodNames);
        if (o instanceof BigDecimal) return (BigDecimal) o;
        if (o instanceof Number) return BigDecimal.valueOf(((Number) o).doubleValue());
        return null;
    }

    private <E extends Enum<E>> E tryInvokeEnum(Object target, Class<E> enumClass, String... methodNames) {
        Object o = tryInvokeObject(target, methodNames);
        if (o == null) return null;
        if (enumClass.isInstance(o)) return enumClass.cast(o);
        try {
            return Enum.valueOf(enumClass, o.toString());
        } catch (Exception ex) {
            return null;
        }
    }

    private String tryGetProprietaireNom(Object compte) {
        Object proprietaire = tryInvokeObject(compte, "getProprietaire", "getTitulaire", "getOwner", "getClient");
        if (proprietaire == null) return tryInvokeString(compte, "getProprietaireNom", "getTitulaireNom");
        String[] nameGetters = {"getNomComplet", "getFullName", "getName", "getNom"};
        return tryInvokeString(proprietaire, nameGetters);
    }

    private String tryGetCompteNumeroFromTransaction(Object transaction, String... methodNamesForCompte) {
        Object compteObj = tryInvokeObject(transaction, methodNamesForCompte);
        if (compteObj == null) return null;
        return tryInvokeString(compteObj, "getNumeroCompte", "getNumero", "getNumeroCompteString");
    }
}
