package be.umons.projetjava.observer;
import be.umons.projetjava.domain.DeviceEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class LogObserver implements EventObserver {
    private static final Logger log = LoggerFactory.getLogger(LogObserver.class);
    private String prefix = "[JOURNAL]";
    public String getPrefix() { return prefix; }
    @Override public void setParameter(String key, String value) {
        if ("prefix".equalsIgnoreCase(key)) this.prefix = value;
    }
    @Override public void update(DeviceEvent event) {
        log.info("{} Evenement : id={}, deviceId={}, type={}, valeur={}, message={}",
                prefix, event.getId(), event.getDeviceId(), event.getEventType(), event.getValue(), event.getMessage());
    }
}
