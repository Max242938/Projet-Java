package be.umons.projetjava.visitor;
import be.umons.projetjava.domain.*;
import java.nio.file.Path;
import org.springframework.stereotype.Component;
@Component
public class DeviceStatusVisitor implements DeviceVisitor {
    private final PdfReportExporter pdfExporter;
    private String title = "Rapport d'etat des appareils";
    private boolean exportPdf = true;
    private Path lastPdfPath = null;
    private StringBuilder details = new StringBuilder();
    private int totalDevices = 0, activeCount = 0, inactiveCount = 0, maintenanceCount = 0;
    public DeviceStatusVisitor(PdfReportExporter pdfExporter) { this.pdfExporter = pdfExporter; }
    @Override public void open() {
        details = new StringBuilder();
        totalDevices = 0; activeCount = 0; inactiveCount = 0; maintenanceCount = 0;
        lastPdfPath = null;
    }
    private void countStatus(DeviceStatus status) {
        totalDevices++;
        if (status == DeviceStatus.ACTIVE) activeCount++;
        else if (status == DeviceStatus.INACTIVE) inactiveCount++;
        else if (status == DeviceStatus.MAINTENANCE) maintenanceCount++;
    }
    @Override public void visit(CameraDevice camera) {
        countStatus(camera.getStatus());
        details.append("- [CAMERA] ").append(camera.getName()).append(" (ID=").append(camera.getId()).append(")")
                .append(" | Etat=").append(camera.getStatus()).append(" | Install=").append(camera.getInstallationDate())
                .append(" | Sensibilite=").append(camera.getSensitivity()).append(" | Mouvement=").append(camera.getMotionLevel()).append("\n");
    }
    @Override public void visit(ThermometerDevice thermometer) {
        countStatus(thermometer.getStatus());
        details.append("- [THERMOMETRE] ").append(thermometer.getName()).append(" (ID=").append(thermometer.getId()).append(")")
                .append(" | Etat=").append(thermometer.getStatus()).append(" | Install=").append(thermometer.getInstallationDate())
                .append(" | Seuil=").append(thermometer.getTemperatureThreshold()).append(" C")
                .append(" | Temperature=").append(thermometer.getCurrentTemperature()).append(" C\n");
    }
    @Override public void visit(DeviceEvent event) {}
    @Override public void close() {
        if (exportPdf) lastPdfPath = pdfExporter.exportToPdf("deviceStatusVisitor", title, getReportText());
    }
    @Override public void setParameter(String key, String value) {
        if ("title".equalsIgnoreCase(key)) this.title = value;
        else if ("exportPdf".equalsIgnoreCase(key)) this.exportPdf = Boolean.parseBoolean(value);
    }
    @Override public String getTitle() { return title; }
    @Override public Path getLastPdfPath() { return lastPdfPath; }
    @Override public String getReportText() {
        StringBuilder report = new StringBuilder();
        report.append("Total appareils inspectes : ").append(totalDevices).append("\n")
                .append("  Actifs      : ").append(activeCount).append("\n")
                .append("  Inactifs    : ").append(inactiveCount).append("\n")
                .append("  Maintenance : ").append(maintenanceCount).append("\n\nDetail des appareils :\n");
        report.append(totalDevices == 0 ? "(Aucun appareil)\n" : details);
        return report.toString();
    }
}
