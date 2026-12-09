package be.umons.projetjava.http;
import be.umons.projetjava.domain.DeviceEvent;
import be.umons.projetjava.domain.DeviceMessage;
import be.umons.projetjava.service.DeviceEventService;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/messages")
public class DeviceMessageController {
    private final DeviceEventService eventService;
    public DeviceMessageController(DeviceEventService eventService) { this.eventService = eventService; }
    @PostMapping
    public Object receiveMessage(@RequestBody DeviceMessage message) {
        DeviceEvent event = eventService.process(message);
        return event != null ? event : "Mesure mise a jour (aucun evenement)";
    }
}
