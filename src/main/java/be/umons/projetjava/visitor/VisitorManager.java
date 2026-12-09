package be.umons.projetjava.visitor;
import be.umons.projetjava.domain.Device;
import be.umons.projetjava.domain.DeviceEvent;
import be.umons.projetjava.repository.DeviceEventRepository;
import be.umons.projetjava.repository.DeviceRepository;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class VisitorManager {
    private final Map<String, DeviceVisitor> visitors; // injecte automatiquement par Spring (cle = nom du Bean)
    private final DeviceRepository deviceRepository;
    private final DeviceEventRepository eventRepository;
    public VisitorManager(Map<String, DeviceVisitor> visitors, DeviceRepository deviceRepository, DeviceEventRepository eventRepository) {
        this.visitors = visitors;
        this.deviceRepository = deviceRepository;
        this.eventRepository = eventRepository;
    }
    private DeviceVisitor getVisitorOrThrow(String visitorName) {
        if (visitorName == null) throw new IllegalArgumentException("Visiteur inconnu : null");
        String trimmed = visitorName.trim();
        if (visitors.containsKey(trimmed)) return visitors.get(trimmed);
        for (String key : visitors.keySet()) {
            if (key.equalsIgnoreCase(trimmed) || key.toLowerCase().endsWith(trimmed.toLowerCase() + "visitor")) return visitors.get(key);
        }
        throw new IllegalArgumentException("Visiteur inconnu : " + visitorName);
    }
    public DeviceVisitor accept(String visitorName) {
        DeviceVisitor visitor = getVisitorOrThrow(visitorName);
        List<Device> devices = deviceRepository.findAll();
        List<DeviceEvent> events = eventRepository.findAll();
        visitor.open();
        try {
            for (Device device : devices) device.accept(visitor);
            for (DeviceEvent event : events) event.accept(visitor);
        } finally {
            visitor.close();
        }
        return visitor;
    }
    public DeviceVisitor accept(String visitorName, Long deviceId) {
        DeviceVisitor visitor = getVisitorOrThrow(visitorName);
        Device device = deviceRepository.findById(deviceId).orElseThrow(() -> new IllegalArgumentException("Appareil inconnu : " + deviceId));
        List<DeviceEvent> events = eventRepository.findByDeviceId(deviceId);
        visitor.open();
        try {
            device.accept(visitor);
            for (DeviceEvent event : events) event.accept(visitor);
        } finally {
            visitor.close();
        }
        return visitor;
    }
    public void configureVisitor(String visitorName, String key, String value) {
        getVisitorOrThrow(visitorName).setParameter(key, value);
    }
    public Map<String, DeviceVisitor> getVisitors() { return visitors; }
    public List<String> getAvailableVisitorNames() { return new ArrayList<>(visitors.keySet()); }
}
