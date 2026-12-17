package be.umons.projetjava.http;
import be.umons.projetjava.domain.*;
import be.umons.projetjava.observer.ObserverManager;
import be.umons.projetjava.service.*;
import be.umons.projetjava.visitor.*;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceService deviceService;
    private final DeviceEventService eventService;
    private final ObserverManager observerManager;
    private final VisitorManager visitorManager;
    public DeviceController(DeviceService deviceService, DeviceEventService eventService, ObserverManager observerManager, VisitorManager visitorManager) {
        this.deviceService = deviceService;
        this.eventService = eventService;
        this.observerManager = observerManager;
        this.visitorManager = visitorManager;
    }
    @GetMapping public List<Device> getAllDevices() { return deviceService.findAll(); }
    @GetMapping("/{id}") public Device getDeviceById(@PathVariable Long id) { return deviceService.findById(id); }
    @GetMapping("/events") public List<DeviceEvent> getAllEvents() { return eventService.findAllEvents(); }
    @GetMapping("/observers") public Map<String, List<String>> getObservers() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        result.put("available", observerManager.getAvailableObserverNames());
        result.put("active", observerManager.getActiveObserverNames());
        return result;
    }
    @PostMapping("/observers/{name}/attach") public List<String> attachObserver(@PathVariable String name) {
        observerManager.attach(name);
        return observerManager.getActiveObserverNames();
    }
    @PostMapping("/observers/{name}/detach") public List<String> detachObserver(@PathVariable String name) {
        observerManager.detach(name);
        return observerManager.getActiveObserverNames();
    }
    @PostMapping("/visitors/{name}") public Map<String, String> runVisitor(@PathVariable String name, @RequestParam(required = false) Long deviceId) {
        DeviceVisitor visitor = (deviceId == null) ? visitorManager.accept(name) : visitorManager.accept(name, deviceId);
        Map<String, String> response = new LinkedHashMap<>();
        response.put("pdfPath", visitor.getLastPdfPath() != null ? visitor.getLastPdfPath().toAbsolutePath().toString() : "");
        response.put("report", visitor.getReportText());
        return response;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) { return ResponseEntity.badRequest().body(ex.getMessage()); }
}
