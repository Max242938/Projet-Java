package be.umons.projetjava.visitor;
import be.umons.projetjava.domain.*;
import java.nio.file.Path;
public interface DeviceVisitor {
    void open();
    void visit(CameraDevice camera);
    void visit(ThermometerDevice thermometer);
    void visit(DeviceEvent event);
    void close();
    default void setParameter(String key, String value) {}
    String getTitle();
    String getReportText();
    Path getLastPdfPath();
}
