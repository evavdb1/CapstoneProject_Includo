package org.evavdb1.includo.services;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.layout.element.Image;
import org.springframework.core.io.ClassPathResource;
import java.io.InputStream;
import org.evavdb1.includo.entities.*;
import org.evavdb1.includo.repositories.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Report Service
 * Generates PDF reports for children's progress
 */
@Service
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

    private static final Color PURPLE = new DeviceRgb(122, 106, 146);
    private static final Color LIGHT_PURPLE = new DeviceRgb(155, 139, 179);
    private static final Color GREY = new DeviceRgb(74, 74, 74);
    private static final Color LIGHT_GREY = new DeviceRgb(232, 232, 232);

    @Autowired
    private ChildRepository childRepository;

    @Autowired
    private ChildGoalRepository childGoalRepository;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    /**
     * Generate progress report for a single child
     *
     * @param childId Child ID
     * @param includeFullGoalText Include full goal descriptions
     * @param evaluationIds Selected evaluation IDs to include
     * @param startDate Optional start date filter
     * @param endDate Optional end date filter
     * @return PDF as byte array
     */
    public byte[] generateProgressReport(
            Long childId,
            boolean includeFullGoalText,
            List<Long> evaluationIds,
            LocalDate startDate,
            LocalDate endDate) {

        try {
            Child child = childRepository.findById(childId)
                    .orElseThrow(() -> new RuntimeException("Leerling niet gevonden"));

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            addHeader(document, "Opvolging curriculum " + child.getFirstName());
            addChildInfo(document, child);
            addGoalsSummary(document, child, includeFullGoalText);
            addSelectedEvaluations(document, child, evaluationIds);
            addFooter(document);

            document.close();

            logger.info("pdf successfully generated for {}", child.getChildId());
            return baos.toByteArray();

        } catch (Exception e) {
            logger.error("Error generating progress report", e);
            throw new RuntimeException("Fout bij genereren groeiverslag: " + e.getMessage());
        }
    }

    /**
     * Generate year-end batch report for a school (ZIP file)
     *
     * @param schoolId School ID
     * @return ZIP file as byte array
     */
    public byte[] generateYearEndBatchReport(Long schoolId) {
        try {
            School school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new RuntimeException("School niet gevonden"));

            List<Child> children = childRepository.findBySchoolAndActiveTrue(school);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ZipOutputStream zipOut = new ZipOutputStream(baos);

            for (Child child : children) {
                byte[] pdfBytes = generateYearEndReport(child);

                String filename = String.format("GroeiRapport_%s_%s_%s.pdf",
                        child.getChildId(),
                        child.getFirstName(),
                        child.getLastName());

                ZipEntry zipEntry = new ZipEntry(filename);
                zipOut.putNextEntry(zipEntry);
                zipOut.write(pdfBytes);
                zipOut.closeEntry();
            }

            zipOut.close();

            logger.info("Year-end batch report generated for school {} ({} children)",
                    school.getName(), children.size());

            return baos.toByteArray();

        } catch (Exception e) {
            logger.error("Error generating year-end batch report", e);
            throw new RuntimeException("Fout bij genereren groeirapporten: " + e.getMessage());
        }
    }

    /**
     * Generate year-end report for single child
     */
    private byte[] generateYearEndReport(Child child) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            addHeader(document, "GroeiRapport " + child.getFirstName());
            addChildInfo(document, child);
            addYearEndGoalsSummary(document, child);
            addYearEndEvaluations(document, child);
            addFooter(document);

            document.close();

            return baos.toByteArray();

        } catch (Exception e) {
            logger.error("Error generating year-end report for child {}", child.getChildId(), e);
            throw new RuntimeException("Fout bij genereren groeirapport");
        }
    }

    /**
     * Add header with logo and title
     */
    private void addHeader(Document document, String title) {
        Table headerTable = new Table(2);
        headerTable.setWidth(UnitValue.createPercentValue(100));

        try {
            ClassPathResource logoResource = new ClassPathResource("static/includo-logo.png");
            if (logoResource.exists()) {
                try (InputStream is = logoResource.getInputStream()) {
                    byte[] imageBytes = is.readAllBytes();
                    Image logo = new Image(ImageDataFactory.create(imageBytes));
                    logo.setWidth(120);
                    logo.setHeight(40);
                    headerTable.addCell(new Cell().add(logo).setBorder(Border.NO_BORDER));
                }
            } else {
                Paragraph logo = new Paragraph("🖇 INCLUDO")
                        .setFontSize(14)
                        .setBold()
                        .setFontColor(PURPLE);
                headerTable.addCell(new Cell().add(logo).setBorder(Border.NO_BORDER));
            }
        } catch (Exception e) {
            logger.warn("Could not load logo, using text: {}", e.getMessage());
            Paragraph logo = new Paragraph("🖇 INCLUDO")
                    .setFontSize(14)
                    .setBold()
                    .setFontColor(PURPLE);
            headerTable.addCell(new Cell().add(logo).setBorder(Border.NO_BORDER));
        }

        Paragraph titlePara = new Paragraph(title)
                .setFontSize(18)
                .setBold()
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontColor(GREY);
        headerTable.addCell(new Cell().add(titlePara).setBorder(Border.NO_BORDER));

        document.add(headerTable);
        document.add(new Paragraph("\n"));
    }

    /**
     * Add child information block
     */
    private void addChildInfo(Document document, Child child) {
        Paragraph sectionTitle = new Paragraph("Leerling")
                .setFontSize(14)
                .setBold()
                .setFontColor(PURPLE);
        document.add(sectionTitle);

        Table table = new Table(2);
        table.setWidth(UnitValue.createPercentValue(100));
        table.setBackgroundColor(LIGHT_GREY);
        table.setPadding(10);

        addInfoRow(table, "Naam:", child.getFirstName() + " " + child.getLastName());
        addInfoRow(table, "Leerling Id:", child.getChildId());
        addInfoRow(table, "School:", child.getSchool().getName());
        addInfoRow(table, "Leerjaar:", child.getLeerjaar() > 0 ? String.valueOf(child.getLeerjaar()) : "-");        addInfoRow(table, "Schooljaar:", child.getSchoolYear() != null ? child.getSchoolYear() : "-");
        addInfoRow(table, "Geboortedatum:", child.getDateOfBirth() != null ?
                child.getDateOfBirth().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-");

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    /**
     * Add goals summary (1 per subdomain, highest ID)
     */
    private void addGoalsSummary(Document document, Child child, boolean includeFullText) {
        Paragraph sectionTitle = new Paragraph("Doelen")
                .setFontSize(14)
                .setBold()
                .setFontColor(PURPLE);
        document.add(sectionTitle);

        List<ChildGoal> childGoals = childGoalRepository.findByChildAndStatusNot(child, GoalStatus.DISCONTINUED);

        Map<String, ChildGoal> goalsBySubdomain = new HashMap<>();
        for (ChildGoal cg : childGoals) {
            String key = cg.getGoal().getDomein() + " - " +
                    (cg.getGoal().getSubdomein() != null ? cg.getGoal().getSubdomein() : "Algemeen");

            if (!goalsBySubdomain.containsKey(key) ||
                    cg.getGoal().getDoelId().compareTo(goalsBySubdomain.get(key).getGoal().getDoelId()) > 0) {
                goalsBySubdomain.put(key, cg);
            }
        }

        Table table = new Table(includeFullText ? 4 : 3);
        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell(createHeaderCell("Doel"));
        table.addHeaderCell(createHeaderCell("Domein"));
        table.addHeaderCell(createHeaderCell("Subdomein"));
        if (includeFullText) {
            table.addHeaderCell(createHeaderCell("Beschrijving"));
        }

        for (Map.Entry<String, ChildGoal> entry : goalsBySubdomain.entrySet()) {
            Goal goal = entry.getValue().getGoal();
            table.addCell(createDataCell(goal.getDoelId()));
            table.addCell(createDataCell(goal.getDomein()));
            table.addCell(createDataCell(goal.getSubdomein() != null ? goal.getSubdomein() : "-"));
            if (includeFullText) {
                table.addCell(createDataCell(goal.getDoel()));
            }
        }

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    /**
     * Add selected evaluations
     */
    private void addSelectedEvaluations(Document document, Child child, List<Long> evaluationIds) {
        if (evaluationIds == null || evaluationIds.isEmpty()) {
            return;
        }

        Paragraph sectionTitle = new Paragraph("Evaluaties")
                .setFontSize(14)
                .setBold()
                .setFontColor(PURPLE);
        document.add(sectionTitle);

        List<Evaluation> evaluations = evaluationRepository.findAllById(evaluationIds);

        Table table = new Table(4);
        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell(createHeaderCell("Datum"));
        table.addHeaderCell(createHeaderCell("Doel"));
        table.addHeaderCell(createHeaderCell("Niveau"));
        table.addHeaderCell(createHeaderCell("Opmerkingen"));

        for (Evaluation eval : evaluations) {
            table.addCell(createDataCell(eval.getEvaluationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            table.addCell(createDataCell(eval.getChildGoal().getGoal().getDoelId()));
            table.addCell(createDataCell(String.valueOf(eval.getProgressLevel())));
            table.addCell(createDataCell(eval.getComment() != null ? eval.getComment() : "-"));
        }

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    /**
     * Add year-end goals summary (only IDs)
     */
    private void addYearEndGoalsSummary(Document document, Child child) {
        Paragraph sectionTitle = new Paragraph("Doelen (Overzicht)")
                .setFontSize(14)
                .setBold()
                .setFontColor(PURPLE);
        document.add(sectionTitle);

        List<ChildGoal> childGoals = childGoalRepository.findByChildAndStatusNot(child, GoalStatus.DISCONTINUED);

        Map<String, List<String>> goalsByDomain = childGoals.stream()
                .collect(Collectors.groupingBy(
                        cg -> cg.getGoal().getDomein(),
                        Collectors.mapping(cg -> cg.getGoal().getDoelId(), Collectors.toList())
                ));

        for (Map.Entry<String, List<String>> entry : goalsByDomain.entrySet()) {
            Paragraph domainPara = new Paragraph(entry.getKey() + ": " + String.join(", ", entry.getValue()))
                    .setFontSize(10);
            document.add(domainPara);
        }

        document.add(new Paragraph("\n"));
    }

    /**
     * Add year-end evaluations (Formeel & Test only)
     */
    private void addYearEndEvaluations(Document document, Child child) {
        Paragraph sectionTitle = new Paragraph("Evaluaties (formeel of test)")
                .setFontSize(14)
                .setBold()
                .setFontColor(PURPLE);
        document.add(sectionTitle);

        List<ChildGoal> childGoals = childGoalRepository.findByChildAndStatusNot(child, GoalStatus.DISCONTINUED);
        List<Evaluation> allEvaluations = new ArrayList<>();

        for (ChildGoal cg : childGoals) {
            List<Evaluation> evals = evaluationRepository.findByChildGoalOrderByEvaluationDateDesc(cg);
            allEvaluations.addAll(evals.stream()
                    .filter(e -> "Formeel".equals(e.getEvaluationType()) || "Test".equals(e.getEvaluationType()))
                    .collect(Collectors.toList()));
        }

        if (allEvaluations.isEmpty()) {
            document.add(new Paragraph("Geen formele evaluaties beschikbaar.").setFontSize(10).setItalic());
            return;
        }

        Table table = new Table(3);
        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell(createHeaderCell("Datum"));
        table.addHeaderCell(createHeaderCell("Doel"));
        table.addHeaderCell(createHeaderCell("Niveau"));

        for (Evaluation eval : allEvaluations) {
            table.addCell(createDataCell(eval.getEvaluationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            table.addCell(createDataCell(eval.getChildGoal().getGoal().getDoelId()));
            table.addCell(createDataCell(String.valueOf(eval.getProgressLevel())));
        }

        document.add(table);
    }

    /**
     * Add footer with generation date
     */
    private void addFooter(Document document) {
        Paragraph footer = new Paragraph("Gegenereerd met Includo op: " +
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .setFontSize(8)
                .setFontColor(GREY)
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic();
        document.add(footer);
    }

    /**
     * Helper: Create header cell
     */
    private Cell createHeaderCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold().setFontSize(10))
                .setBackgroundColor(LIGHT_PURPLE)
                .setFontColor(DeviceRgb.WHITE)
                .setPadding(5);
    }

    /**
     * Helper: Create data cell
     */
    private Cell createDataCell(String text) {
        return new Cell()
                .add(new Paragraph(text != null ? text : "-").setFontSize(9))
                .setPadding(5)
                .setBorder(new SolidBorder(LIGHT_GREY, 1));
    }

    /**
     * Helper: Add info row to table
     */
    private void addInfoRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold().setFontSize(10))
                .setBorder(Border.NO_BORDER));
        table.addCell(new Cell().add(new Paragraph(value != null ? value : "-").setFontSize(10))
                .setBorder(Border.NO_BORDER));
    }
}