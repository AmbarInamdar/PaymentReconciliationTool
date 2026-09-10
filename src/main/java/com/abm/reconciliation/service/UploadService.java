package com.abm.reconciliation.service;

import com.abm.reconciliation.config.FileStorageConfig;
import com.abm.reconciliation.dto.ApplicationRecord;
import com.abm.reconciliation.dto.IdbiRecord;
import com.abm.reconciliation.dto.QrRecord;
import com.abm.reconciliation.dto.TpslRecord;
import com.abm.reconciliation.parser.ApplicationExcelParser;
import com.abm.reconciliation.parser.gateway.IdbiGatewayParser;
import com.abm.reconciliation.parser.gateway.QrGatewayParser;
import com.abm.reconciliation.parser.gateway.TpslGatewayParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.abm.reconciliation.factory.ParserFactory;
import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.parser.gateway.GatewayParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class UploadService {

    @Autowired
    private ParserFactory parserFactory;


    private final FileStorageConfig storageConfig;
    private final ApplicationExcelParser applicationParser;
    private final TpslGatewayParser tpslParser;
    private final IdbiGatewayParser idbiParser;
    private final QrGatewayParser qrParser;

    public UploadService(
            FileStorageConfig storageConfig,
            ApplicationExcelParser applicationParser,
            TpslGatewayParser tpslParser,
            IdbiGatewayParser idbiParser,
            QrGatewayParser qrParser) {

        this.storageConfig = storageConfig;
        this.applicationParser = applicationParser;
        this.tpslParser = tpslParser;
        this.idbiParser = idbiParser;
        this.qrParser = qrParser;
    }

    /**
     * Saves the uploaded file to the uploads folder.
     */
    public Path saveFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            return null;
        }

        Path uploadPath = Paths.get(storageConfig.getUploadDir());

        if (Files.notExists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IOException("Invalid file name.");
        }

        String fileName = System.currentTimeMillis() + "_" + originalFileName;

        Path destination = uploadPath.resolve(fileName).normalize();

        file.transferTo(destination);

        return destination;
    }

    /**
     * Reads Application Excel.
     */
    public List<ApplicationRecord> readApplicationFile(Path filePath) throws Exception {

        System.out.println("Inside UploadService.readApplicationFile()");

        if (filePath == null) {
            return List.of();
        }

        return applicationParser.parse(filePath);
    }

    /**
     * Reads TPSL Excel.
     */
    public List<TpslRecord> readTpslFile(Path filePath) throws Exception {

        if (filePath == null) {
            return List.of();
        }

        return tpslParser.parse(filePath);
    }

    /**
     * Reads IDBI CSV.
     */
    public List<IdbiRecord> readIdbiFile(Path filePath) throws Exception {

        if (filePath == null) {
            return List.of();
        }

        return idbiParser.parse(filePath);
    }

    /**
     * Reads QR Excel/CSV.
     */
    public List<QrRecord> readQrFile(Path filePath) throws Exception {

        if (filePath == null) {
            return List.of();
        }

        return qrParser.parse(filePath);
    }

    public List<? extends Reconcilable> readGatewayFile(
            String gatewayCode,
            Path filePath) throws Exception {

        GatewayParser<? extends Reconcilable> parser =
                parserFactory.getParser(gatewayCode);

        return parser.parse(filePath);
    }

}