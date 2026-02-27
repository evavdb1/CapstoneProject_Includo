package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.*;
import org.evavdb1.includo.exceptions.DataImportException;
import org.evavdb1.includo.repositories.ChildGoalRepository;
import org.evavdb1.includo.repositories.GoalRepository;
import org.evavdb1.includo.dto.response.ImportResultResponse;
import org.odftoolkit.simple.SpreadsheetDocument;
import org.odftoolkit.simple.table.Cell;
import org.odftoolkit.simple.table.Row;
import org.odftoolkit.simple.table.Table;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ODS Import Service
 * Handles importing government goals from LibreOffice Calc (.ods) file
 * Uses simple-odf library
 *
 * Expected sheets:
 * - "ontwikkelingsdoelen TB-T7-T2" (Ontwikkelingsdoelen)
 * - "leerdoelen GC & BuO" (Leerdoelen)
 *
 * Column structure (both sheets):
 * 0: doel_id (required)
 * 1: Doel (required)
 * 2: domein (required)
 * 3: subdomein
 * 4: type_doel (ignored - set from sheet name)
 * 5: onderwijsniveau
 * 6: type
 * 7: bron
 * 8: actief (ja/nee)
 */

@Service
public class OdsImportService {

    private static final Logger logger = LoggerFactory.getLogger(OdsImportService.class);

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private ChildGoalRepository childGoalRepository;

    private List<ChildGoalSnapshot> pendingRestore = new ArrayList<>();

    /**
     * Import goals from ODS file
     *
     * @param file ODS file (.ods)
     * @return Import result with statistics
     */
    @Transactional
    public ImportResultResponse importGoalsFromOds(MultipartFile file) {
        logger.info("Starting ODS import: {}", file.getOriginalFilename());

        validateFile(file);

        ImportResultResponse result = new ImportResultResponse();
        List<Goal> goalsToSave = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            SpreadsheetDocument document = SpreadsheetDocument.loadDocument(inputStream);

            Table ontwikkelingsdoelenTable = findTableByPartialName(document, "ontwikkelingsdoelen");
            if (ontwikkelingsdoelenTable != null) {
                logger.info("Processing sheet: {}", ontwikkelingsdoelenTable.getTableName());
                List<Goal> ontwikkelingsdoelen = processTable(ontwikkelingsdoelenTable, "Ontwikkelingsdoel");
                goalsToSave.addAll(ontwikkelingsdoelen);
                result.setOntwikkelingsdoelenCount(ontwikkelingsdoelen.size());
            } else {
                logger.warn("Sheet containing 'ontwikkelingsdoelen' not found");
            }

            Table leerdoelenTable = findTableByPartialName(document, "leerdoelen");
            if (leerdoelenTable != null) {
                logger.info("Processing sheet: {}", leerdoelenTable.getTableName());
                List<Goal> leerdoelen = processTable(leerdoelenTable, "Leerdoel");
                goalsToSave.addAll(leerdoelen);
                result.setLeerdoelenCount(leerdoelen.size());
            } else {
                logger.warn("Sheet containing 'leerdoelen' not found");
            }

            if (!goalsToSave.isEmpty()) {
                logger.info("Saving {} goals to database in batches", goalsToSave.size());

                int batchSize = 500;
                int totalSaved = 0;

                for (int i = 0; i < goalsToSave.size(); i += batchSize) {
                    int end = Math.min(i + batchSize, goalsToSave.size());
                    List<Goal> batch = goalsToSave.subList(i, end);

                    goalRepository.saveAll(batch);
                    goalRepository.flush();

                    totalSaved += batch.size();
                    logger.info("Saved batch: {}/{} goals", totalSaved, goalsToSave.size());
                }

                result.setTotalImported(totalSaved);
                result.setSuccess(true);
                logger.info("All {} goals saved successfully", totalSaved);
            } else {
                throw new DataImportException("No goals found in ODS file");
            }

            document.close();
            restoreChildGoals();

        } catch (DataImportException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error reading ODS file", e);
            throw new DataImportException("Failed to read ODS file: " + e.getMessage());
        }

        logger.info("Import complete: {} total goals", result.getTotalImported());
        return result;
    }

    /**
     * Find table by partial name (case-insensitive)
     */
    private Table findTableByPartialName(SpreadsheetDocument document, String partialName) {
        List<Table> tables = document.getTableList();
        for (Table table : tables) {
            if (table.getTableName().toLowerCase().contains(partialName.toLowerCase())) {
                return table;
            }
        }
        return null;
    }

    /**
     * Process a single table
     *
     * @param table    ODS table
     * @param typeDoel "Leerdoel" or "Ontwikkelingsdoel"
     * @return List of goals from table
     */
    private List<Goal> processTable(Table table, String typeDoel) {
        List<Goal> goals = new ArrayList<>();
        int rowCount = 0;
        int errorCount = 0;

        int numRows = table.getRowCount();

        for (int i = 1; i < numRows; i++) {
            try {
                Row row = table.getRowByIndex(i);
                Goal goal = parseRow(row, i, typeDoel);
                if (goal != null) {
                    goals.add(goal);
                    rowCount++;
                }
            } catch (Exception e) {
                errorCount++;
                logger.warn("Error parsing row {}: {}", i + 1, e.getMessage());
            }
        }

        logger.info("Processed {} rows from {} table ({} errors)", rowCount, typeDoel, errorCount);
        return goals;
    }

    /**
     * Parse a single row into a Goal entity
     * <p>
     * Column structure:
     * 0: doel_id
     * 1: Doel
     * 2: domein
     * 3: subdomein
     * 4: type_doel (ignored)
     * 5: onderwijsniveau
     * 6: type
     * 7: bron
     * 8: actief
     */
    private Goal parseRow(Row row, int rowIndex, String typeDoel) {
        if (isRowEmpty(row)) {
            return null;
        }

        Goal goal = new Goal();

        String doelId = getCellValue(row, 0);
        if (doelId == null || doelId.trim().isEmpty()) {
            throw new DataImportException("doel_id is required at row " + (rowIndex + 1));
        }
        goal.setDoelId(doelId.trim());

        String doel = getCellValue(row, 1);
        if (doel == null || doel.trim().isEmpty()) {
            throw new DataImportException("Doel is required at row " + (rowIndex + 1));
        }
        goal.setDoel(doel.trim());

        String domein = getCellValue(row, 2);
        if (domein == null || domein.trim().isEmpty()) {
            throw new DataImportException("domein is required at row " + (rowIndex + 1));
        }
        goal.setDomein(domein.trim());

        String subdomein = getCellValue(row, 3);
        goal.setSubdomein(subdomein != null && !subdomein.trim().isEmpty() ? subdomein.trim() : null);

        // type_doel (from sheet name, not from column 4)
        goal.setTypeDoel(typeDoel);

        String onderwijsniveau = getCellValue(row, 5);
        goal.setOnderwijsniveau(onderwijsniveau != null && !onderwijsniveau.trim().isEmpty() ? onderwijsniveau.trim() : null);

        String type = getCellValue(row, 6);
        goal.setType(type != null && !type.trim().isEmpty() ? type.trim() : null);

        String bron = getCellValue(row, 7);
        goal.setBron(bron != null && !bron.trim().isEmpty() ? bron.trim() : "Vlaanderen");

        String actiefStr = getCellValue(row, 8);
        boolean actief = actiefStr != null && actiefStr.trim().equalsIgnoreCase("ja");
        goal.setActief(actief);

        goal.setIsCustom(false);

        goal.setTitel(null);

        return goal;
    }

    /**
     * Get cell value as string
     */
    private String getCellValue(Row row, int columnIndex) {
        try {
            Cell cell = row.getCellByIndex(columnIndex);
            if (cell == null) {
                return null;
            }
            String value = cell.getStringValue();
            return value != null && !value.trim().isEmpty() ? value.trim() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Check if row is empty (first 3 columns)
     */
    private boolean isRowEmpty(Row row) {
        for (int col = 0; col < 3; col++) {
            String value = getCellValue(row, col);
            if (value != null && !value.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new DataImportException("File is empty");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".ods")) {
            throw new DataImportException("File must be .ods format (LibreOffice Calc)");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new DataImportException("File size exceeds 10MB limit");
        }
    }

    /**
     * Delete all government goals (for re-import)
     * Only deletes goals where isCustom = false
     */
    @Transactional
    public void deleteGovernmentGoals() {
        logger.info("Snapshotting child goals before delete");

        List<ChildGoal> affected = childGoalRepository.findByGoal_IsCustomFalse();
        pendingRestore = affected.stream()
                .map(ChildGoalSnapshot::new)
                .collect(Collectors.toList());

        childGoalRepository.deleteAll(affected);
        childGoalRepository.flush();

        logger.info("Deleted {} child goals, snapshot saved for {} records",
                affected.size(), pendingRestore.size());

        goalRepository.deleteByIsCustomFalse();
        goalRepository.flush();

        logger.info("Government goals deleted, ready for re-import");
    }

    @Transactional
    public void restoreChildGoals() {
        if (pendingRestore.isEmpty()) return;

        logger.info("Restoring {} child goal links after re-import", pendingRestore.size());
        int restored = 0;
        int skipped = 0;

        for (ChildGoalSnapshot snapshot : pendingRestore) {
            Optional<Goal> goal = goalRepository.findByDoelId(snapshot.doelId);
            if (goal.isPresent()) {
                ChildGoal cg = new ChildGoal();
                cg.setChild(snapshot.child);
                cg.setGoal(goal.get());
                cg.setStatus(snapshot.status);
                cg.setAssignedDate(snapshot.assignedDate);
                cg.setTargetDate(snapshot.targetDate);
                cg.setNotes(snapshot.notes);
                cg.setPriority(snapshot.priority);
                cg.setAssignedBy(snapshot.assignedBy);
                childGoalRepository.save(cg);
                restored++;
            } else {
                logger.warn("Goal {} not found after re-import, skipping", snapshot.doelId);
                skipped++;
            }
        }

        pendingRestore.clear();
        logger.info("Restored {} child goals, {} skipped (doelId not found in new import)",
                restored, skipped);
    }



    // inner class for snapshot
    private static class ChildGoalSnapshot {
        Child child;
        String doelId;
        GoalStatus status;
        LocalDate assignedDate;
        LocalDate targetDate;
        String notes;
        Integer priority;
        User assignedBy;

        ChildGoalSnapshot(ChildGoal cg) {
            this.child = cg.getChild();
            this.doelId = cg.getGoal().getDoelId();
            this.status = cg.getStatus();
            this.assignedDate = cg.getAssignedDate();
            this.targetDate = cg.getTargetDate();
            this.notes = cg.getNotes();
            this.priority = cg.getPriority();
            this.assignedBy = cg.getAssignedBy();
        }
    }
}