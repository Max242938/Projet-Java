package be.umons.projetjava;
import static org.junit.jupiter.api.Assertions.*;
import be.umons.projetjava.domain.*;
import be.umons.projetjava.observer.*;
import be.umons.projetjava.repository.*;
import be.umons.projetjava.service.*;
import be.umons.projetjava.visitor.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
@SpringBootTest
@ActiveProfiles("test")
class SmartHomeServiceTests {
    @Autowired private DeviceService deviceService;
    @Autowired private DeviceEventService eventService;
    @Autowired private ObserverManager observerManager;
    @Autowired private EmailObserver emailObserver;
    @Autowired private VisitorManager visitorManager;
    @Autowired private DeviceRepository deviceRepository;
    @Autowired private DeviceEventRepository eventRepository;
    static class CountingObserver implements EventObserver {
        int count = 0;
        @Override public void update(DeviceEvent event) { count++; }
    }
    @BeforeEach void setUp() {
        eventRepository.deleteAll();
        deviceRepository.deleteAll();
        observerManager.attach("emailObserver");
        observerManager.attach("alarmObserver");
        observerManager.attach("logObserver");
        observerManager.configureObserver("emailObserver", "recipient", "admin@smarthome.local");
        visitorManager.configureVisitor("eventReportVisitor", "title", "Rapport statistique des evenements");
    }
    @Test void testCreateAndFindDevices() {
        deviceService.save(new CameraDevice("Camera Test", DeviceStatus.ACTIVE, LocalDate.now(), 50.0, 0.0));
        deviceService.save(new ThermometerDevice("Thermometre Test", DeviceStatus.ACTIVE, LocalDate.now(), 26.0, 20.0));
        assertEquals(2, deviceService.findAll().size());
        assertEquals("Camera Test", deviceService.findByType(DeviceType.CAMERA).get(0).getName());
        assertEquals("Thermometre Test", deviceService.findByType(DeviceType.THERMOMETER).get(0).getName());
    }
    @Test void testCameraAndThermometerEvents() {
        Device camera = deviceService.save(new CameraDevice("Camera Jardin", DeviceStatus.ACTIVE, LocalDate.now(), 50.0, 0.0));
        Device thermo = deviceService.save(new ThermometerDevice("Thermometre Cuisine", DeviceStatus.ACTIVE, LocalDate.now(), 25.0, 20.0));
        Device inactiveCam = deviceService.save(new CameraDevice("Camera Eteinte", DeviceStatus.INACTIVE, LocalDate.now(), 50.0, 0.0));
        assertNull(eventService.process(new DeviceMessage(camera.getId(), 15.0, null)));
        assertEquals(EventType.MOTION_DETECTED, eventService.process(new DeviceMessage(camera.getId(), 60.0, null)).getEventType());
        assertEquals(EventType.INTRUSION_DETECTED, eventService.process(new DeviceMessage(camera.getId(), 90.0, null)).getEventType());
        assertEquals(EventType.TEMPERATURE_CHANGED, eventService.process(new DeviceMessage(thermo.getId(), 23.0, null)).getEventType());
        assertEquals(EventType.TEMPERATURE_ABNORMAL, eventService.process(new DeviceMessage(thermo.getId(), 30.0, null)).getEventType());
        DeviceEvent coldEvent = eventService.process(new DeviceMessage(thermo.getId(), 3.0, null));
        assertEquals(EventType.TEMPERATURE_ABNORMAL, coldEvent.getEventType());
        assertTrue(coldEvent.getMessage().contains("seuil min=5.0 C"));
        assertNull(eventService.process(new DeviceMessage(inactiveCam.getId(), 80.0, null)));
        assertThrows(IllegalArgumentException.class, () -> eventService.process(new DeviceMessage(camera.getId(), null, null)));
    }
    @Test void testObserverAttachAndDetach() {
        observerManager.detach("emailObserver");
        assertFalse(observerManager.isAttached("email"));
        observerManager.attach("email");
        assertTrue(observerManager.isAttached("emailObserver"));
        observerManager.configureObserver("emailObserver", "recipient", "prof@umons.ac.be");
        assertEquals("prof@umons.ac.be", emailObserver.getRecipient());
        CountingObserver fakeObserver = new CountingObserver();
        ObserverManager localManager = new ObserverManager(Map.of("testObserver", fakeObserver));
        DeviceEvent sampleEvent = new DeviceEvent(EventType.INTRUSION_DETECTED, null, 1L, 90.0, "Test");
        localManager.notifyAll(sampleEvent); assertEquals(1, fakeObserver.count);
        localManager.detach("testObserver"); localManager.notifyAll(sampleEvent); assertEquals(1, fakeObserver.count);
        localManager.attach("testObserver"); localManager.notifyAll(sampleEvent); assertEquals(2, fakeObserver.count);
    }
    @Test void testVisitorsAndPdfExport() throws IOException {
        Device camera = deviceService.save(new CameraDevice("Camera Salon", DeviceStatus.ACTIVE, LocalDate.now(), 50.0, 0.0));
        Device thermo = deviceService.save(new ThermometerDevice("Thermometre Chambre", DeviceStatus.ACTIVE, LocalDate.now(), 25.0, 20.0));
        eventService.process(new DeviceMessage(camera.getId(), 65.0, "Mouvement"));
        eventService.process(new DeviceMessage(thermo.getId(), 23.0, "Hausse"));
        eventService.process(new DeviceMessage(thermo.getId(), 29.0, "Surchauffe"));
        DeviceVisitor singleStatus = visitorManager.accept("deviceStatusVisitor", camera.getId());
        assertTrue(singleStatus.getReportText().contains("Camera Salon") && !singleStatus.getReportText().contains("Thermometre Chambre"));
        if (singleStatus.getLastPdfPath() != null) Files.deleteIfExists(singleStatus.getLastPdfPath());
        visitorManager.configureVisitor("eventReportVisitor", "title", "Rapport Personnalise");
        DeviceVisitor reportVisitor = visitorManager.accept("eventReportVisitor");
        assertEquals("Rapport Personnalise", reportVisitor.getTitle());
        String statsReport = reportVisitor.getReportText();
        assertTrue(statsReport.contains("Nombre total d'evenements : 3") && statsReport.contains("MOTION_DETECTED : 1")
                && statsReport.contains("TEMPERATURE_CHANGED : 1") && statsReport.contains("TEMPERATURE_ABNORMAL : 1"));
        Path pdfPath = reportVisitor.getLastPdfPath();
        assertNotNull(pdfPath);
        assertTrue(Files.exists(pdfPath) && Files.size(pdfPath) > 0);
        Files.deleteIfExists(pdfPath);
    }
}
